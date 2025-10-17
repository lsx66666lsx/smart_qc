package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.core.dto.request.DialBatchQualityCheckRequest;
import com.mjoys.smart.entity.QualityCheckResponse;
import com.mjoys.smart.entity.RuleCheckResult;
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

    // 线程池配置
    private static final int BATCH_SIZE = 20; // 每批处理数量（核心参数）

    //对mq消息进行消费使用的线程池
    private final ExecutorService executor1 = new ThreadPoolExecutor(
            Runtime.getRuntime().availableProcessors()-1, // 核心线程数
            Runtime.getRuntime().availableProcessors()-1, // 最大线程数
            60L, TimeUnit.SECONDS, // 空闲线程存活时间
            new LinkedBlockingQueue<>(100), // 阻塞队列大小
            new ThreadPoolExecutor.CallerRunsPolicy() // 拒绝策略
    );
    // 根据可用处理器核心数计算线程池大小，最多不超过BATCH_SIZE个线程
    // 通常设置为CPU核心数的2倍，以充分利用CPU资源并减少线程上下文切换开销
    private final ExecutorService executor2 = new ThreadPoolExecutor(
            Math.min(BATCH_SIZE, Runtime.getRuntime().availableProcessors() * 2), // 核心线程数
            Math.min(BATCH_SIZE, Runtime.getRuntime().availableProcessors() * 2), // 最大线程数
            60L, TimeUnit.SECONDS, // 空闲线程存活时间
            new LinkedBlockingQueue<>(100), // 阻塞队列大小
            new ThreadPoolExecutor.CallerRunsPolicy() // 拒绝策略
    );
    //定时线程池
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(
            Math.max(5, Runtime.getRuntime().availableProcessors())
    );


    /**
     * 将大Map拆分为多个子Map（每批≤20条），用于分批处理
     *
     * @param dialBatchQualityCheckRequests 原始任务Map（8万条）
     * @param batchSize                     每批大小（20）
     * @return 子Map列表（每批≤20条）
     */
    private List<List<DialBatchQualityCheckRequest>> partitionMap(List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests, int batchSize) {
        List<List<DialBatchQualityCheckRequest>> taskPartitions = new ArrayList<>();
        List<DialBatchQualityCheckRequest> currentBatch = new ArrayList<>();
        int count = 0;

        for (DialBatchQualityCheckRequest dialBatchQualityCheckRequest:dialBatchQualityCheckRequests) {
            currentBatch.add(dialBatchQualityCheckRequest);
            count++;

            // 条件1：当前批满20条 → 加入批次列表；条件2：遍历到最后一条 → 加入批次列表（避免遗漏）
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
     * 分批批量质检（8万条→20条/批）
     * @param dialBatchQualityCheckRequests 总任务（8万条）
     * @param userInfo 用户信息
     * @param timeoutMillis 单个请求超时
     * @param maxRetries 单个任务最大重试次数
     * @return 总结果Map的异步Future
     */
    public CompletableFuture<List<QualityCheckResponse>> batchQualityCheckWithPartition(
            List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests, String userInfo, long timeoutMillis, int maxRetries) {

        // 1. 第一步：拆分任务为20条/批
        List<List<DialBatchQualityCheckRequest>> lists = partitionMap(dialBatchQualityCheckRequests, BATCH_SIZE);

        // 2. 第二步：初始化全局总结果Map（并发安全，避免批次合并时线程安全问题）
        List<QualityCheckResponse> concurrentList = new CopyOnWriteArrayList<>();

        // 3. 第三步：构建批次链式Future（前一批完成→下一批执行）
        // 初始用"已完成的空Future"启动链式调用
        CompletableFuture<Void> batchChain = CompletableFuture.completedFuture(null);

        for (int i = 0; i < lists.size(); i++) {
            int batchIndex = i; // 捕获循环变量（lambda需final）
            List<DialBatchQualityCheckRequest> currentBatch = lists.get( i); // 当前批任务（20条）
            monitorThreadPool(executor1);
            // 链式调用：前一批完成后，执行当前批
            batchChain = batchChain.thenComposeAsync(v -> {
                // 处理当前批（调用原有单批处理逻辑）
                return batchQualityCheck(currentBatch, userInfo, timeoutMillis, maxRetries)
                        // 当前批完成后，合并子结果到总结果Map
                        .thenAccept(batchResult -> {
                            if (batchResult == null|| batchResult.size() == 0){
                                return;
                            }
                            //判断每个质检任务详情数据是否执行成功，将执行成功的质检结果进行存储，失败的就更新质检详情任务状态字段（更新任务详情的状态，保存AI质检结果）
                            taskDetailResultManageService.saveBatchTaskDetailResult(batchResult);
                            concurrentList.addAll(batchResult);
                            log.info("任务{}已完成第{}批/共{}批，累计处理任务{}条",
                                    dialBatchQualityCheckRequests.get(0).getTaskId(),batchIndex + 1, lists.size(), batchResult.size());
                        });
            },executor1);
        }
        // 4. 四：所有批次完成后，返回总结果Map
        return batchChain.thenApply(v -> concurrentList);
    }
    /**
     * 批量调用Dify工作流接口
     * @param taskRecordings Map<质检任务详情ID, 录音内容>
     * @param userInfo 用户信息
     * @param timeoutMillis 单个请求超时时间(毫秒)
     * @param maxRetries 最大重试次数
     * @return 质检结果Map<质检任务详情ID, 质检结果>
     */
    public CompletableFuture<List<QualityCheckResponse>> batchQualityCheck(
            List<DialBatchQualityCheckRequest> taskRecordings, String userInfo, long timeoutMillis, int maxRetries) {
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
                        timeoutMillis,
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
    private CompletableFuture<QualityCheckResponse> callWithRetry(DialBatchQualityCheckRequest request, String userInfo, long timeoutMillis, int maxRetries, int retryCount) {
        Integer taskId = request.getTaskId();
        Long taskDetailId = request.getTaskDetailId();
        String recording = request.getDialContentVo().getContent();
        return makeDifyRequest(request, userInfo, timeoutMillis)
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
                                callWithRetry(request, userInfo, timeoutMillis, maxRetries, retryCount + 1)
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
            DialBatchQualityCheckRequest request, String userInfo, long timeoutMillis) {
        //日志记录线程池的信息
        log.info("获取负责AI质检的线程池信息");
        monitorThreadPool(executor2);
        Integer taskId = request.getTaskId();
        Long taskDetailId = request.getTaskDetailId();
        String recording = request.getDialContentVo().getContent();
        String apiKey = request.getApiKey();
        return CompletableFuture.supplyAsync(() -> {
            try {
                Map<String, Object> inputs = new HashMap<>();
                inputs.put("dialog", recording);
                inputs.put("user_info", userInfo);
                log.info("任务{}中的任务详情{}的开始调用dify接口进行AI质检",taskId,taskDetailId);
                // 调用Dify工作流接口
                RuleCheckResultVo mjoys = difyUtil.workflow(inputs, "mjoys", apiKey);
                log.info("任务{}中的任务详情{}的质检完成",taskId,taskDetailId);
                return new QualityCheckResponse(taskId,taskDetailId, recording, mjoys.getRuleCheckResults(), mjoys.getQcComment(), null, 0);
            } catch (Exception e) {
                return new QualityCheckResponse(taskId,taskDetailId, recording, null,null, "Exception: " + e.getMessage(), 0);
            }
        }, executor2);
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
     * 保存结果到数据库（示例）
     */
    private void saveResultsToDatabase(Map<Long, QualityCheckResponse> resultMap) {
        log.info("开始保存结果到数据库...");
        // 这里实现数据库保存逻辑
        resultMap.forEach((taskId, result) -> {
            if (result.isSuccess()) {
                // 保存成功结果
                log.info("保存任务 {} 的成功结果", taskId);
            } else {
                // 保存失败结果
                log.warn("保存任务 {} 的失败结果: {}", taskId, result.getError());
            }
        });
        log.info("结果保存完成");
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