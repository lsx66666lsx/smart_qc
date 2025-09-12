package com.mjoys.smart.core.mq.consumer;

import com.alibaba.fastjson2.JSON;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.RocketmqConstant;
import com.mjoys.smart.core.dto.request.DialBatchQualityCheckRequest;
import com.mjoys.smart.entity.QualityCheckResult;
import com.mjoys.smart.core.service.biz.AsyncDifyBatchService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketmqConstant.DIAL_BATCH_QUALITY_CHECK_TOPIC,
        consumerGroup = "dial-batch-quality-check-consumer-group"
)
public class DialBatchQualityCheckListener implements RocketMQListener<String> {
    @Resource
    private AsyncDifyBatchService asyncDifyBatchService;
    public void onMessage(String message) {
        //TODO任务中的所有任务详情
        log.info("DialBatchQualityCheckListener接收到质检数据 {}", message);
        List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests = JSON.parseArray(message, DialBatchQualityCheckRequest.class);
        CompletableFuture<List<QualityCheckResult>> batchFutureChain = asyncDifyBatchService.
                batchQualityCheckWithPartition(dialBatchQualityCheckRequests, "user", 5000, BusinessConstants.TaskDetailConstants.TASK_DETAIL_MAX_RETRIES);

        // 添加结果处理链
        batchFutureChain
                .thenApply(list -> {
                    // 处理结果并返回
                    log.info("批量调用完成，共处理 {} 个任务", list.size());

                    // 统计成功和合格数量
                    long successCount = list.stream()
                            .filter(QualityCheckResult::isSuccess).count();

                    System.out.printf("成功率: %.1f%%%n", successCount * 100.0 / list.size());

                    return list;
                })
                .thenAccept(resultList -> {
                    //判断每个质检任务详情数据是否执行成功，将执行成功的质检结果进行存储，失败的就更新质检详情任务状态字段
                    log.info("累计处理任务{}条", resultList.size());
                })
                .exceptionally(ex -> {
                    // 处理整个链中的异常
                    log.error("批量处理过程中发生错误: {}", ex.getMessage());
                    return null;
                });
        log.info("DialBatchQualityCheckListener处理完成");
    }
}
