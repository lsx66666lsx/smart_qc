package com.mjoys.smart.core.mq.consumer;

import com.alibaba.fastjson2.JSON;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.RocketmqConstant;

import com.mjoys.smart.core.dto.request.DialBatchQualityCheckRequest;
import com.mjoys.smart.core.entity.ModelEntity;
import com.mjoys.smart.core.entity.RecordAnalyEntity;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.biz.AsyncAsrBatchService;
import com.mjoys.smart.core.service.biz.ModelManageService;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.entity.AsrRecordAnalyResponse;
import com.mjoys.smart.entity.DialContentVo;
import com.mjoys.smart.utils.StringCompressUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketmqConstant.RECORD_BATCH_ANALY_TOPIC,
        consumerGroup = "record-batch-analy-consumer-group",
        consumeThreadMax = 1,
        consumeThreadNumber = 1
)
public class RecordBatchAnalyListener implements RocketMQListener<String> {
    @Resource
    private AsyncAsrBatchService asyncAsrBatchService;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Resource
    private TaskManageService taskManageService;
    @Autowired
    private ModelManageService modelManageService;

    @Override
    public void onMessage(String message) {
        log.info("RecordBatchAnalyListener收到ASR的数据信息msg:{}", message);
        List<RecordAnalyEntity> recordAnalyEntities = JSON.parseArray(message, RecordAnalyEntity.class);
        if (recordAnalyEntities.size() == 0){
            return;
        }
        Integer taskId = recordAnalyEntities.get(0).getTaskId();
        TaskEntity task = taskManageService.getTaskById(taskId);
        CompletableFuture<List<AsrRecordAnalyResponse>> batchFutureChain = asyncAsrBatchService.
                batchQualityCheckWithPartition(recordAnalyEntities, "user", 5000, BusinessConstants.TaskDetailConstants.TASK_DETAIL_MAX_RETRIES);
        // 添加结果处理链
        batchFutureChain
                .thenApply(list -> {
                    // 处理结果并返回
                    log.info("批量调用完成，共处理 {} 个任务", list.size());
                    // 统计成功和合格数量
                    long successCount = list.stream()
                            .filter(AsrRecordAnalyResponse::isSuccess).count();
                    System.out.printf("ASR录音分析成功率: %.1f%%%n", successCount * 100.0 / list.size());
                    return list;
                })
                .thenAccept(resultList -> {
                    if (!task.getQcType().equals(BusinessConstants.TaskDetailConstants.AI_QC_TYPE)){
                        return;
                    }
                    //筛选ASR录音分析成功的数据
                    List<DialBatchQualityCheckRequest> checkRequests = resultList.stream().filter(AsrRecordAnalyResponse::isSuccess).map(entity -> {
                        DialBatchQualityCheckRequest dialBatchQualityCheckRequest = new DialBatchQualityCheckRequest();
                        DialContentVo dialContentVo = new DialContentVo();
                        dialContentVo.setContent(entity.getRecording());
                        TaskEntity taskById = taskManageService.getTaskById(taskId);
                        ModelEntity modelInfo = modelManageService.getModelInfo(new ModelEntity().setId(taskById.getModelId()));
                        dialBatchQualityCheckRequest.setTaskId(entity.getTaskId())
                                .setTaskDetailId(entity.getTaskDetailId())
                                .setDialContentVo(dialContentVo)
                                .setApiKey(modelInfo.getApiKey());
                        return dialBatchQualityCheckRequest;
                    }).collect(Collectors.toList());
                    if (checkRequests.size() == 0){
                        return;
                    }
                    //将ASR录音分析成功的数据发送进行AI质检
                    try {
                        rocketMQTemplate.send(RocketmqConstant.DIAL_BATCH_QUALITY_CHECK_TOPIC,
                                MessageBuilder
                                        .withPayload(StringCompressUtils.compress(JSON.toJSONString(checkRequests)))
                                        .build()
                        );
                    } catch (Exception e) {
                        log.error("发送任务{}手动上传数据录音文本到MQ失败，任务id: {}, 错误: {}", recordAnalyEntities.get(0).getTaskId(), e.getMessage(), e);
                    }
                })
                .exceptionally(ex -> {
                    // 处理整个链中的异常
                    log.error("批量处理过程中发生错误: {}", ex.getMessage());
                    return null;
                });
        log.info("RecordBatchAnalyListener处理完成");
    }
}
