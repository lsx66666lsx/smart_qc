package com.mjoys.smart.core.pulsar.send;

import com.alibaba.fastjson2.JSON;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.PulsarTopicConstant;
import com.mjoys.smart.core.dto.request.DialBatchQualityCheckRequest;
import com.mjoys.smart.core.dto.request.RecordKeywordRequest;
import com.mjoys.smart.core.entity.RecordAnalyEntity;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.db.TaskService;
import com.mjoys.smart.utils.StringHandleUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.pulsar.core.PulsarTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
public class TaskMessagePublisher {

    @Resource
    private PulsarTemplate<String> pulsarTemplate;

    @Resource
    private TaskService taskService;

    @Resource
    private RedissonClient redissonClient;

    /**
     * 发送消息进行批量关键词匹配。
     *
     * <p>关键词匹配链路只在任务创建时触发，因此这里不需要考虑旧数据覆盖问题。
     * 为了降低单条消息体积、解压耗时和重试成本，这里按固定大小分片发送。</p>
     *
     * @param task 任务
     * @param dialBatchQualityCheckRequests 关键词匹配请求
     */
    public void recordKeyWordAsyncSend(TaskEntity task, List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests) {
        List<RecordKeywordRequest> recordKeywordRequests = dialBatchQualityCheckRequests.stream()
                .map(dialBatchQualityCheckRequest -> new RecordKeywordRequest()
                        .setTaskId(dialBatchQualityCheckRequest.getTaskId())
                        .setTaskDetailId(dialBatchQualityCheckRequest.getTaskDetailId())
                        .setDialId(dialBatchQualityCheckRequest.getDialContentVo().getDialId())
                        .setContent(dialBatchQualityCheckRequest.getDialContentVo().getContent())
                        .setQcObject(task.getQcObject()))
                .collect(Collectors.toList());

        List<List<RecordKeywordRequest>> shards = partitionRecordKeywordRequests(recordKeywordRequests);
        int shardTotal = shards.size();
        for (int index = 0; index < shardTotal; index++) {
            List<RecordKeywordRequest> shard = shards.get(index);
            int shardIndex = index + 1;
            String compress = StringHandleUtils.compress(JSON.toJSONString(shard));
            pulsarTemplate.sendAsync(PulsarTopicConstant.RECORD_KEYWORD_MATCH_TOPIC, compress)
                    .thenAccept(messageId -> log.info(
                            "任务{}({})向{}发送关键词匹配消息成功, shard={}/{}, size={}, messageId={}",
                            task.getId(), task.getTaskName(),
                            PulsarTopicConstant.RECORD_KEYWORD_MATCH_TOPIC,
                            shardIndex, shardTotal, shard.size(), messageId))
                    .exceptionally(throwable -> {
                        log.error(
                                "任务{}({})向{}发送关键词匹配消息失败, shard={}/{}, size={}",
                                task.getId(), task.getTaskName(),
                                PulsarTopicConstant.RECORD_KEYWORD_MATCH_TOPIC,
                                shardIndex, shardTotal, shard.size(), throwable);
                        return null;
                    });
        }
    }

    /**
     * 发送消息进行批量质检。
     *
     * @param task 任务
     * @param dialBatchQualityCheckRequests 质检请求
     */
    public void dialBatchQualityAsyncSend(TaskEntity task, List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests) {
        int requestSize = dialBatchQualityCheckRequests.size();
        String compress = StringHandleUtils.compress(JSON.toJSONString(dialBatchQualityCheckRequests));

        pulsarTemplate.sendAsync(PulsarTopicConstant.DIAL_BATCH_QUALITY_CHECK_TOPIC, compress)
                .thenAccept(messageId -> {
                    task.setAiQcStatus(BusinessConstants.TaskConstants.AI_TASK_STATUS_RUNNING);
                    task.setCrmQcStatus(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_RUNNING);
                    taskService.saveOrUpdate(task);
                    redissonClient.getBucket(BusinessConstants.TaskConstants.TASK_START_STOP + task.getId())
                            .set(BusinessConstants.TaskConstants.AI_TASK_STATUS_RUNNING,
                                    BusinessConstants.TaskConstants.TASK_START_STOP_HOUR_TIME,
                                    TimeUnit.HOURS);
                    log.info(
                            "任务{}({})向{}发送批量质检消息成功, size={}, messageId={}",
                            task.getId(), task.getTaskName(),
                            PulsarTopicConstant.DIAL_BATCH_QUALITY_CHECK_TOPIC,
                            requestSize, messageId);
                })
                .exceptionally(throwable -> {
                    log.error(
                            "任务{}({})向{}发送批量质检消息失败, size={}",
                            task.getId(), task.getTaskName(),
                            PulsarTopicConstant.DIAL_BATCH_QUALITY_CHECK_TOPIC,
                            requestSize, throwable);
                    return null;
                });
    }

    /**
     * 发送消息对录音进行批量分析。
     *
     * @param task 任务
     * @param recordAnalyEntities 录音分析请求
     */
    public void recordBatchAnalyAsyncSend(TaskEntity task, List<RecordAnalyEntity> recordAnalyEntities) {
        int requestSize = recordAnalyEntities.size();
        pulsarTemplate.sendAsync(PulsarTopicConstant.RECORD_BATCH_ANALY_TOPIC, JSON.toJSONString(recordAnalyEntities))
                .thenAccept(messageId -> {
                    if (task.getQcType().equals(BusinessConstants.TaskConstants.AI_QC_TYPE)) {
                        task.setAiQcStatus(BusinessConstants.TaskConstants.AI_TASK_STATUS_RUNNING);
                    }
                    task.setCrmQcStatus(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_RUNNING);
                    taskService.saveOrUpdate(task);
                    log.info(
                            "任务{}({})向{}发送批量录音分析消息成功, size={}, messageId={}",
                            task.getId(), task.getTaskName(),
                            PulsarTopicConstant.RECORD_BATCH_ANALY_TOPIC,
                            requestSize, messageId);
                })
                .exceptionally(throwable -> {
                    log.error(
                            "任务{}({})向{}发送批量录音分析消息失败, size={}",
                            task.getId(), task.getTaskName(),
                            PulsarTopicConstant.RECORD_BATCH_ANALY_TOPIC,
                            requestSize, throwable);
                    return null;
                });
    }

    private List<List<RecordKeywordRequest>> partitionRecordKeywordRequests(List<RecordKeywordRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return List.of();
        }
        List<List<RecordKeywordRequest>> result = new ArrayList<>();
        for (int index = 0; index < requests.size(); index += BusinessConstants.KeyWordMatchConstants.KEYWORD_MATCH_MESSAGE_SHARD_SIZE) {
            int end = Math.min(index + BusinessConstants.KeyWordMatchConstants.KEYWORD_MATCH_MESSAGE_SHARD_SIZE, requests.size());
            result.add(new ArrayList<>(requests.subList(index, end)));
        }
        return result;
    }
}
