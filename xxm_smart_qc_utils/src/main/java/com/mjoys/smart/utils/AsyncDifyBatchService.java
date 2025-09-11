package com.mjoys.smart.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mjoys.smart.entity.QualityCheckResult;
import com.mjoys.smart.entity.RuleCheckResult;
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

    @Value("${dify.dialog_agent_api_key}")
    private String dialogAgentApiKey;

    @Resource(name = "longResttemplate")
    private RestTemplate longResttemplate;

    @Autowired
    private ObjectMapper objectMapper;

    // 线程池配置
    private static final int BATCH_SIZE = 20; // 每批处理数量（核心参数）
    private final ExecutorService executor = Executors.newFixedThreadPool(Math.min(BATCH_SIZE, Runtime.getRuntime().availableProcessors() * 2));
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(5);


    /**
     * 将大Map拆分为多个子Map（每批≤20条），用于分批处理
     * @param sourceMap 原始任务Map（8万条）
     * @param batchSize 每批大小（20）
     * @return 子Map列表（每批≤20条）
     */
    private List<Map<Long, String>> partitionMap(Map<Long, String> sourceMap, int batchSize) {
        List<Map<Long, String>> taskPartitions = new ArrayList<>();
        Map<Long, String> currentBatch = new HashMap<>();
        int count = 0;

        for (Map.Entry<Long, String> entry : sourceMap.entrySet()) {
            currentBatch.put(entry.getKey(), entry.getValue());
            count++;

            // 条件1：当前批满20条 → 加入批次列表；条件2：遍历到最后一条 → 加入批次列表（避免遗漏）
            if (count == batchSize || entry.equals(sourceMap.entrySet().stream().reduce((first, last) -> last).orElse(null))) {
                taskPartitions.add(currentBatch);
                currentBatch = new HashMap<>(); // 重置为新批
                count = 0;
            }
        }
        log.info("任务拆分完成：总任务数={}，拆分批次={}，每批≤{}条",
                sourceMap.size(), taskPartitions.size(), batchSize);
        return taskPartitions;
    }


    /**
     * 分批批量质检（8万条→20条/批）
     * @param taskRecordings 总任务（8万条）
     * @param userInfo 用户信息
     * @param timeoutMillis 单个请求超时
     * @param maxRetries 单个任务最大重试次数
     * @return 总结果Map的异步Future
     */
    public CompletableFuture<Map<Long, QualityCheckResult>> batchQualityCheckWithPartition(
            Map<Long, String> taskRecordings, String userInfo, long timeoutMillis, int maxRetries) {

        // 1. 第一步：拆分任务为20条/批
        List<Map<Long, String>> taskPartitions = partitionMap(taskRecordings, BATCH_SIZE);

        // 2. 第二步：初始化全局总结果Map（并发安全，避免批次合并时线程安全问题）
        Map<Long, QualityCheckResult> totalResultMap = new ConcurrentHashMap<>();

        // 3. 第三步：构建批次链式Future（前一批完成→下一批执行）
        // 初始用"已完成的空Future"启动链式调用
        CompletableFuture<Void> batchChain = CompletableFuture.completedFuture(null);

        for (int i = 0; i < taskPartitions.size(); i++) {
            int batchIndex = i; // 捕获循环变量（lambda需final）
            Map<Long, String> currentBatch = taskPartitions.get(i); // 当前批任务（20条）

            // 链式调用：前一批完成后，执行当前批
            batchChain = batchChain.thenCompose(v -> {
                // 处理当前批（调用原有单批处理逻辑）
                return batchQualityCheck(currentBatch, userInfo, timeoutMillis, maxRetries)
                        // 当前批完成后，合并子结果到总结果Map
                        .thenAccept(batchResult -> {
                            //判断每个质检任务详情数据是否执行成功，将执行成功的质检结果进行存储，失败的就更新质检详情任务状态字段

                            log.info("已完成第{}批/共{}批，累计处理任务{}条",
                                    batchIndex + 1, taskPartitions.size(), totalResultMap.size());
                        });
            });
        }

        // 4. 四：所有批次完成后，返回总结果Map
        return batchChain.thenApply(v -> null);
    }
    /**
     * 批量调用Dify工作流接口
     * @param taskRecordings Map<质检任务详情ID, 录音内容>
     * @param userInfo 用户信息
     * @param timeoutMillis 单个请求超时时间(毫秒)
     * @param maxRetries 最大重试次数
     * @return 质检结果Map<质检任务详情ID, 质检结果>
     */
    public CompletableFuture<Map<Long, QualityCheckResult>> batchQualityCheck(
            Map<Long, String> taskRecordings, String userInfo, long timeoutMillis, int maxRetries) {

        // 为每个任务创建异步调用
        List<CompletableFuture<QualityCheckResult>> futures = taskRecordings.entrySet().stream()
                .map(entry -> callWithRetry(
                        entry.getKey(),
                        entry.getValue(),
                        userInfo,
                        timeoutMillis,
                        maxRetries,
                        0  // 初始重试次数
                ))
                .collect(Collectors.toList());

        // 等待所有调用完成
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> {
                    Map<Long, QualityCheckResult> resultMap = new HashMap<>();
                    futures.forEach(future -> {
                        try {
                            QualityCheckResult result = future.get();
                            resultMap.put(result.getTaskDetailId(), result);
                        } catch (Exception e) {
                            log.error("获取任务结果失败", e);
                        }
                    });
                    return resultMap;
                });
    }

    /**
     * 带重试机制的单个质检调用
     */
    private CompletableFuture<QualityCheckResult> callWithRetry(
            Long taskDetailId, String recording, String userInfo, long timeoutMillis, int maxRetries, int retryCount) {

        return makeDifyRequest(taskDetailId, recording, userInfo, timeoutMillis)
                .handle((result, ex) -> {
                    if (result != null && result.isSuccess()) {
                        return CompletableFuture.completedFuture(result);
                    } else {
                        if (retryCount < maxRetries) {
                            // 计算延迟时间（指数退避）
                            long delayMs = (long) (1000 * Math.pow(2, retryCount));
                            log.warn("任务 {} 第 {} 次调用失败，{}ms后重试: {}",
                                    taskDetailId, retryCount + 1, delayMs,
                                    ex != null ? ex.getMessage() : result.getError());

                            // 创建延迟重试的Future
                            CompletableFuture<QualityCheckResult> retryFuture = new CompletableFuture<>();
                            scheduler.schedule(() -> {
                                callWithRetry(taskDetailId, recording, userInfo, timeoutMillis, maxRetries, retryCount + 1)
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
                                    new QualityCheckResult(taskDetailId, recording, null, errorMsg, retryCount));
                        }
                    }
                })
                .thenCompose(future -> future); // 扁平化处理嵌套的Future
    }

    /**
     * 执行单个Dify请求
     */
    private CompletableFuture<QualityCheckResult> makeDifyRequest(
            Long taskDetailId, String recording, String userInfo, long timeoutMillis) {

        return CompletableFuture.supplyAsync(() -> {
            try {
                Map<String, Object> inputs = new HashMap<>();
                inputs.put("dialog", recording);
                inputs.put("user_info", userInfo);

                // 调用Dify工作流接口
                List<RuleCheckResult> results = difyUtil.workflow(inputs, "mjoys", dialogAgentApiKey);
                System.out.println("results:"+results);
                return new QualityCheckResult(taskDetailId, recording, results, null, 0);
            } catch (Exception e) {
                return new QualityCheckResult(taskDetailId, recording, null, "Exception: " + e.getMessage(), 0);
            }
        }, executor);
    }



    /**
     * 使用示例
     */
    public void processBatchQualityCheck(Map<Long, String> taskRecordings, String userInfo) {
        // 创建批量调用Future链
        CompletableFuture<Map<Long, QualityCheckResult>> batchFutureChain =
                batchQualityCheckWithPartition(taskRecordings, userInfo, 5000, 3);

        // 添加结果处理链
        batchFutureChain
            .thenApply(resultMap -> {
                // 处理结果并返回
                log.info("批量调用完成，共处理 {} 个任务", resultMap.size());

                // 统计成功和合格数量
                long successCount = resultMap.values().stream()
                        .filter(QualityCheckResult::isSuccess).count();

                System.out.printf("成功率: %.1f%%%n", successCount * 100.0 / resultMap.size());

                return resultMap;
            })
            .thenAccept(resultMap -> {
                saveResultsToDatabase(resultMap);
//                shutdown();
            })
            .exceptionally(ex -> {
                // 处理整个链中的异常
                log.error("批量处理过程中发生错误: {}", ex.getMessage());
//                this.shutdown();
                return null;
            });
    }

    /**
     * 保存结果到数据库（示例）
     */
    private void saveResultsToDatabase(Map<Long, QualityCheckResult> resultMap) {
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
    public void shutdown() {
        executor.shutdown();
        scheduler.shutdown();
    }
}