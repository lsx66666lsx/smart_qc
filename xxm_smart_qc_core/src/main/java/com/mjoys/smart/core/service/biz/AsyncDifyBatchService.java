package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.config.ContextAwareRunnable;
import com.mjoys.smart.core.dto.request.DialBatchQualityCheckRequest;
import com.mjoys.smart.entity.QualityCheckResponse;
import com.mjoys.smart.entity.RuleCheckResultVo;
import com.mjoys.smart.utils.DifyUtil;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AsyncDifyBatchService {

    @Autowired
    private DifyUtil difyUtil;

    @Value("${dify.addr}")
    private String addr;


    @Resource(name = "longResttemplate")
    private RestTemplate longResttemplate;

    @Resource
    private TaskDetailResultManageService taskDetailResultManageService;

    @Resource
    private TaskManageService taskManageService;

    @Resource(name = "qcTaskThreadPool")
    private ExecutorService executor1;
    @Resource(name = "difyThreadPool")
    private ExecutorService executor2;
    @Resource(name = "schedulerThreadPool")
    private ScheduledExecutorService scheduler;

    /**
     * 将大Map拆分为多个子Map（每批≤n条），用于分批处理
     *
     * @param dialBatchQualityCheckRequests 原始任务Map（1万条）
     * @param batchSize                     每批大小（n）
     * @return 子Map列表（每批≤n条）
     */
    private List<List<DialBatchQualityCheckRequest>> partitionMap(List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests, int batchSize) {
        List<List<DialBatchQualityCheckRequest>> taskPartitions = new ArrayList<>();
        List<DialBatchQualityCheckRequest> currentBatch = new ArrayList<>();
        int count = 0;

        for (DialBatchQualityCheckRequest dialBatchQualityCheckRequest:dialBatchQualityCheckRequests) {
            currentBatch.add(dialBatchQualityCheckRequest);
            count++;

            // 条件1：当前批满n条 → 加入批次列表；条件2：遍历到最后一条 → 加入批次列表（避免遗漏）
            if (count == batchSize || dialBatchQualityCheckRequest.equals(dialBatchQualityCheckRequests.stream().reduce((first, last) -> last).orElse(null))) {
                taskPartitions.add(currentBatch);
                currentBatch = new ArrayList<>(); // 重置为新批
                count = 0;
            }
        }
        log.info("任务拆分完成：总任务数={}，拆分批次={}，每批≤{}条",
                dialBatchQualityCheckRequests.size(), taskPartitions.size(), batchSize);
        return taskPartitions;
    }


    /**
     * 分批批量质检（1万条→n条/批）
     * @param dialBatchQualityCheckRequests 总任务（1万条）
     * @param userInfo 用户信息
     * @param maxRetries 单个任务最大重试次数
     * @return 总结果Map的异步Future
     */
    public CompletableFuture<List<QualityCheckResponse>> batchQualityCheckWithPartition(
            List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests, String userInfo, int maxRetries) {

        // 1. 第一步：拆分任务为n条/批
        List<List<DialBatchQualityCheckRequest>> lists = partitionMap(dialBatchQualityCheckRequests, BusinessConstants.ThreadPoolConstants.BATCH_SIZE);

        // 2. 第二步：初始化全局总结果Map（并发安全，避免批次合并时线程安全问题）
        List<QualityCheckResponse> concurrentList = new CopyOnWriteArrayList<>();

        // 3. 第三步：构建批次链式Future（前一批完成→下一批执行）
        // 初始用"已完成的空Future"启动链式调用
        CompletableFuture<Void> batchChain = CompletableFuture.completedFuture(null);
        List<Integer> idList = dialBatchQualityCheckRequests.stream().map(request -> request.getTaskId()).distinct().collect(Collectors.toList());
        for (int i = 0; i < lists.size(); i++) {
            int batchIndex = i;
            List<DialBatchQualityCheckRequest> currentBatch = lists.get(i);
            batchChain = batchChain.thenComposeAsync(v -> {
                // 定义当前批的处理逻辑，必须包含对异步操作的等待
                Runnable task = () -> {
                    log.info("链式调用的执行线程：{}", Thread.currentThread().getName());
                    try {
                        // 执行异步方法，并通过join()等待其完成（包括thenAccept的处理）
                        batchQualityCheck(currentBatch, userInfo, maxRetries)
                                .thenAccept(batchResult -> {
                                    if (batchResult == null || batchResult.isEmpty()) {
                                        return;
                                    }
                                    taskDetailResultManageService.saveBatchTaskDetailResult(batchResult);
                                    concurrentList.addAll(batchResult);
                                    log.info("任务{}已完成第{}批/共{}批，累计处理任务{}条",
                                            dialBatchQualityCheckRequests.get(0).getTaskId(), batchIndex + 1, lists.size(), batchResult.size());
                                })
                                .join(); // 等待整个异步链（batchQualityCheck + thenAccept）完成
                    } catch (Exception e) {
                        log.error("当前批处理失败", e);
                        // 可以在这里处理异常，避免异常被吞没
                        throw new CompletionException(e); // 包装异常，让runAsync的Future感知到
                    }
                };
                // 包装任务并提交
                ContextAwareRunnable contextTask = new ContextAwareRunnable(task, idList, null);
                return CompletableFuture.runAsync(contextTask, executor1);
            });
        }
        // 4. 四：所有批次完成后，返回总结果Map
        return batchChain.thenApply(v -> concurrentList);
    }
    /**
     * 批量调用Dify工作流接口
     * @param taskRecordings 质检任务信息
     * @param userInfo 用户信息
     * @param maxRetries 最大重试次数
     * @return 质检结果Map<质检任务详情ID, 质检结果>
     */
    public CompletableFuture<List<QualityCheckResponse>> batchQualityCheck(
            List<DialBatchQualityCheckRequest> taskRecordings, String userInfo, int maxRetries) {
        //判断质检任务是否暂停
        Boolean isStart = taskManageService.taskStartStop(taskRecordings.get(0).getTaskId());
        if (!isStart){
            log.info("任务已暂停，任务ID为{}", taskRecordings.get(0).getTaskId());
            return CompletableFuture.completedFuture(new ArrayList<>());
        }

        // 为每个任务创建异步调用
        List<CompletableFuture<QualityCheckResponse>> futures = taskRecordings.stream()
                .map(entry -> callWithRetry(
                        entry,
                        userInfo,
                        maxRetries,
                        0  // 初始重试次数
                ))
                .collect(Collectors.toList());

        // 等待所有调用完成
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> {
                    List<QualityCheckResponse> list = new ArrayList<>();
                    futures.forEach(future -> {
                        try {
                            QualityCheckResponse QualityCheckResponse = future.get();
                            list.add(QualityCheckResponse);
                        } catch (Exception e) {
                            log.error("获取任务结果失败", e);
                        }
                    });
                    return list;
                });
    }

    /**
     * 带重试机制的单个质检调用
     */
    private CompletableFuture<QualityCheckResponse> callWithRetry(DialBatchQualityCheckRequest request, String userInfo, int maxRetries, int retryCount) {
        Integer taskId = request.getTaskId();
        Long taskDetailId = request.getTaskDetailId();
        String recording = request.getDialContentVo().getContent();
        return makeDifyRequest(request, userInfo)
                .handle((result, ex) -> {
                    if (result != null && result.isSuccess()) {
                        return CompletableFuture.completedFuture(result);
                    } else {
                        if (retryCount < maxRetries) {
                            // 计算延迟时间（指数退避）
                            long delayMs = (long) (1000 * Math.pow(2, retryCount));
                            log.warn("任务id{}任务详情{} 第 {} 次调用失败，{}ms后重试: {}",
                                    taskId,request.getTaskDetailId(), retryCount + 1, delayMs,
                                    ex != null ? ex.getMessage() : result.getError());

                            // 创建延迟重试的Future
                            CompletableFuture<QualityCheckResponse> retryFuture = new CompletableFuture<>();
                            scheduler.schedule(() -> {
                                callWithRetry(request, userInfo, maxRetries, retryCount + 1)
                                        .whenComplete((retryResult, retryEx) -> {
                                            if (retryEx != null) {
                                                retryFuture.completeExceptionally(retryEx);
                                            } else {
                                                retryFuture.complete(retryResult);
                                            }
                                        });
                            }, delayMs, TimeUnit.MILLISECONDS);

                            return retryFuture;
                        } else {
                            // 达到最大重试次数
                            String errorMsg = ex != null ?
                                    "Exception: " + ex.getMessage() :
                                    "Remote error after " + retryCount + " retries: " + result.getError();
                            return CompletableFuture.completedFuture(
                                    new QualityCheckResponse(taskId,taskDetailId, recording, null,null, errorMsg, retryCount));
                        }
                    }
                })
                .thenCompose(future -> future); // 扁平化处理嵌套的Future
    }

    /**
     * 执行单个Dify请求
     */
    private CompletableFuture<QualityCheckResponse> makeDifyRequest(
            DialBatchQualityCheckRequest request, String userInfo) {
        Integer taskId = request.getTaskId();
        Long taskDetailId = request.getTaskDetailId();
        String recording = request.getDialContentVo().getContent();
        String apiKey = request.getApiKey();

        // 1. 原子引用：保存业务逻辑的返回结果
        AtomicReference<QualityCheckResponse> resultRef = new AtomicReference<>();
        // 2. 用 ContextAwareRunnable 包装业务逻辑（Runnable 类型）
        ContextAwareRunnable contextRunnable = new ContextAwareRunnable(
                () -> {
                    try {
                        Map<String, Object> inputs = new HashMap<>();
                        inputs.put("dialog", recording);
                        inputs.put("user_info", userInfo);
                        log.info("任务{}中的任务详情{}的开始调用dify接口进行AI质检", taskId, taskDetailId);
                        // 调用Dify工作流接口
                        RuleCheckResultVo mjoys = difyUtil.workflow(inputs, "mjoys", apiKey);
                        log.info("任务{}中的任务详情{}的质检完成", taskId, taskDetailId);
                        resultRef.set(new QualityCheckResponse(
                                taskId, taskDetailId, recording,
                                mjoys.getRuleCheckResults(), mjoys.getQcComment(),
                                null, 0
                        ));
                    } catch (Exception e) {
                        resultRef.set(new QualityCheckResponse(
                                taskId, taskDetailId, recording,
                                null, null,
                                "Exception: " + e.getMessage(), 0
                        ));
                    }
                },
                null, // 若有 taskIds 则传入，否则为 null
                taskDetailId // 传入当前任务详情ID
        );
        // 3. 用 runAsync 提交 ContextAwareRunnable，再通过 thenApply 补全返回值
        return CompletableFuture.runAsync(contextRunnable, executor2)
                .thenApply(v -> resultRef.get());
    }
    private void monitorThreadPool(ExecutorService executor) {
        ThreadPoolExecutor threadPoolExecutor = (ThreadPoolExecutor) executor;
        log.info("线程池状态: 活跃线程数={}, 队列长度={}, 完成任务数={}",
                threadPoolExecutor.getActiveCount(),
                threadPoolExecutor.getQueue().size(),
                threadPoolExecutor.getCompletedTaskCount()
        );
    }

    
    /**
     * 关闭线程池
     */
    @PreDestroy
    public void shutdown() {
        executor1.shutdown();
        executor2.shutdown();
        scheduler.shutdown();

        try {
            if (!executor1.awaitTermination(60, TimeUnit.SECONDS)) {
                executor1.shutdownNow();
            }
            if (!executor2.awaitTermination(60, TimeUnit.SECONDS)) {
                executor2.shutdownNow();
            }
            if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor1.shutdownNow();
            executor2.shutdownNow();
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}