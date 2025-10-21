package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.core.config.ContextAwareRunnable;
import com.mjoys.smart.core.config.CustomRejectedHandler;
import com.mjoys.smart.core.dto.request.DialBatchQualityCheckRequest;
import com.mjoys.smart.core.entity.RecordAnalyEntity;
import com.mjoys.smart.entity.AsrRecordAnalyResponse;
import com.mjoys.smart.entity.QualityCheckResponse;
import com.mjoys.smart.entity.RuleCheckResult;
import com.mjoys.smart.utils.AsrUtil;
import com.mjoys.smart.utils.DifyUtil;
import io.netty.util.concurrent.DefaultThreadFactory;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AsyncAsrBatchService {

    @Autowired
    private AsrUtil asrUtil;

    @Resource
    private RecordAnalyManageService recordAnalyManageService;
    @Resource
    private TaskDetailResultManageService taskDetailResultManageService;

    @Resource
    private TaskManageService taskManageService;

    private static final int ASR_BATCH_SIZE = 10; // ASR每批处理数量（核心参数）
    @Resource(name = "recordAnalyThreadPool")
    private ExecutorService executor1;
    @Resource(name = "asrThreadPool")
    private ExecutorService executor2;
    @Resource(name = "schedulerThreadPool")
    private ScheduledExecutorService scheduler;


    /**
     * 将大Map拆分为多个子Map（每批≤20条），用于分批处理
     *
     * @param recordAnalyEntities 原始任务Map（1万条）
     * @param batchSize           每批大小（20）
     * @return （每批≤20条）
     */
    private List<List<RecordAnalyEntity>> partitionMap(List<RecordAnalyEntity> recordAnalyEntities, int batchSize) {
        List<List<RecordAnalyEntity>> taskPartitions = new ArrayList<>();
        List<RecordAnalyEntity> currentBatch = new ArrayList<>();
        int count = 0;

        for (RecordAnalyEntity recordAnalyEntity:recordAnalyEntities) {
            currentBatch.add(recordAnalyEntity);
            count++;

            // 条件1：当前批满10条 → 加入批次列表；条件2：遍历到最后一条 → 加入批次列表（避免遗漏）
            if (count == batchSize || recordAnalyEntity.equals(recordAnalyEntities.stream().reduce((first, last) -> last).orElse(null))) {
                taskPartitions.add(currentBatch);
                currentBatch = new ArrayList<>(); // 重置为新批
                count = 0;
            }
        }
        log.info("任务拆分完成：总任务数={}，拆分批次={}，每批≤{}条",
                recordAnalyEntities.size(), taskPartitions.size(), batchSize);
        return taskPartitions;
    }


    /**
     * 分批批量质检（1万条→20条/批）
     * @param recordAnalyEntities 总任务（1万条）
     * @param userInfo 用户信息
     * @param maxRetries 单个任务最大重试次数
     * @return 总结果Map的异步Future
     */
    public CompletableFuture<List<AsrRecordAnalyResponse>> batchQualityCheckWithPartition(
            List<RecordAnalyEntity> recordAnalyEntities, String userInfo, int maxRetries) {

        // 1. 第一步：拆分任务为20条/批
        List<List<RecordAnalyEntity>> lists = partitionMap(recordAnalyEntities, ASR_BATCH_SIZE);

        // 2. 第二步：初始化全局总结果Map（并发安全，避免批次合并时线程安全问题）
        List<AsrRecordAnalyResponse> concurrentList = new CopyOnWriteArrayList<>();

        // 3. 第三步：构建批次链式Future（前一批完成→下一批执行）
        // 初始用"已完成的空Future"启动链式调用
        CompletableFuture<Void> batchChain = CompletableFuture.completedFuture(null);

        for (int i = 0; i < lists.size(); i++) {
            int batchIndex = i; // 捕获循环变量（lambda需final）
            List<RecordAnalyEntity> currentBatch = lists.get( i); // 当前批任务（10条）
            List<Integer> idList = recordAnalyEntities.stream().map(request -> request.getTaskId()).distinct().collect(Collectors.toList());
            // 链式调用：前一批完成后，执行当前批
            batchChain = batchChain.thenComposeAsync(v -> {
                Runnable task = () -> {
                    // 处理当前批（调用原有单批处理逻辑）
                    try {
                        // 当前批完成后，合并子结果到总结果List
                        batchQualityCheck(currentBatch, userInfo, maxRetries)
                                .thenAccept(batchResult -> {
                                    if (batchResult == null || batchResult.size() == 0) {
                                        return;
                                    }
                                    //判断每个质检任务详情数据是否执行成功，将执行成功的质检结果进行存储，失败的就更新质检详情任务状态字段
                                    recordAnalyManageService.updateBatchRecordAnaly(batchResult);
                                    concurrentList.addAll(batchResult);
                                    log.info("已完成第{}批/共{}批，累计处理任务{}条",
                                            batchIndex + 1, lists.size(), batchResult.size());
                                }).join();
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
     * 批量调用ASR工作流接口
     * @param taskRecordings 录音分析任务
     * @param userInfo 用户信息
     * @param maxRetries 最大重试次数
     * @return ASR结果List<AsrRecordAnalyResponse>
     */
    public CompletableFuture<List<AsrRecordAnalyResponse>> batchQualityCheck(
            List<RecordAnalyEntity> taskRecordings, String userInfo, int maxRetries) {
        //判断质检任务是否暂停
        Boolean isStart = taskManageService.taskStartStop(taskRecordings.get(0).getTaskId());
        if (!isStart){
            log.info("任务已暂停，任务ID为{}", taskRecordings.get(0).getTaskId());
            return CompletableFuture.completedFuture(new ArrayList<>());
        }

        // 为每个任务创建异步调用
        List<CompletableFuture<AsrRecordAnalyResponse>> futures = taskRecordings.stream()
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
                    List<AsrRecordAnalyResponse> list = new ArrayList<>();
                    futures.forEach(future -> {
                        try {
                            AsrRecordAnalyResponse AsrRecordAnalyResponse = future.get();
                            list.add(AsrRecordAnalyResponse);
                        } catch (Exception e) {
                            log.error("获取任务的录音分析文本失败", e);
                        }
                    });
                    return list;
                });
    }

    /**
     * 带重试机制的单个质检调用
     */
    private CompletableFuture<AsrRecordAnalyResponse> callWithRetry(RecordAnalyEntity recordAnaly, String userInfo, int maxRetries, int retryCount) {

        return makeAsrRequest(recordAnaly, userInfo)
                .handle((result, ex) -> {
                    if (result != null && result.isSuccess()) {
                        return CompletableFuture.completedFuture(result);
                    } else {
                        if (retryCount < maxRetries) {
                            // 计算延迟时间（指数退避）
                            long delayMs = (long) (1000 * Math.pow(2, retryCount));
                            log.warn("任务详情{} 第 {} 次调用ASR接口失败，{}ms后重试: {}",
                                    recordAnaly.getTaskDetailId(), retryCount + 1, delayMs,
                                    ex != null ? ex.getMessage() : result.getError());

                            // 创建延迟重试的Future
                            CompletableFuture<AsrRecordAnalyResponse> retryFuture = new CompletableFuture<>();
                            scheduler.schedule(() -> {
                                callWithRetry(recordAnaly, userInfo, maxRetries, retryCount + 1)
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
                                    new AsrRecordAnalyResponse(recordAnaly.getId(),recordAnaly.getTaskId(), recordAnaly.getTaskDetailId(),recordAnaly.getFilePath(), null, errorMsg, retryCount));
                        }
                    }
                })
                .thenCompose(future -> future); // 扁平化处理嵌套的Future
    }

    /**
     * 执行单个ASR请求
     */
    private CompletableFuture<AsrRecordAnalyResponse> makeAsrRequest(
            RecordAnalyEntity recordAnaly, String userInfo) {

        Integer id = recordAnaly.getId();
        Integer taskId = recordAnaly.getTaskId();
        Long taskDetailId = recordAnaly.getTaskDetailId();
        String filePath = recordAnaly.getFilePath();

        // 1. 原子引用：保存业务逻辑的返回结果
        AtomicReference<AsrRecordAnalyResponse> resultRef = new AtomicReference<>();
        // 2. 用 ContextAwareRunnable 包装业务逻辑（Runnable 类型）
        ContextAwareRunnable contextRunnable = new ContextAwareRunnable(
                () -> {
                    try {
                        log.info("任务{}中的任务详情{}的开始调用ASR接口进行录音分析",taskId,taskDetailId);

                        String result = asrUtil.callAnalysisService(filePath);

                        log.info("任务{}中的任务详情{}的ASR结果results:{}",taskId,taskDetailId,result);
                        resultRef.set(new AsrRecordAnalyResponse(id,taskId,taskDetailId, filePath, result,  null,0));
                    } catch (Exception e) {
                        resultRef.set(new AsrRecordAnalyResponse(id,taskId,taskDetailId, filePath,  "","Exception: " + e.getMessage(), 0));
                    }
                },
                null, // 若有 taskIds 则传入，否则为 null
                taskDetailId
        );
        // 3. 用 runAsync 提交 ContextAwareRunnable，再通过 thenApply 补全返回值
        return CompletableFuture.runAsync(contextRunnable, executor2)
                .thenApply(v -> resultRef.get());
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
