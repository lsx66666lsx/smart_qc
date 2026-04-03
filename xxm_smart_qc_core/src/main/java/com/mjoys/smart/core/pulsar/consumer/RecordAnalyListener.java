package com.mjoys.smart.core.pulsar.consumer;

import com.alibaba.fastjson2.JSON;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.PulsarTopicConstant;
import com.mjoys.smart.core.dto.Msg.AiSmartDialQcMsg;
import com.mjoys.smart.core.entity.RecordAnalyEntity;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.db.RecordAnalyService;
import com.mjoys.smart.core.service.db.TaskService;
import com.mjoys.smart.utils.AsrUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.pulsar.client.api.SubscriptionType;
import org.apache.pulsar.common.schema.SchemaType;
import org.springframework.pulsar.annotation.PulsarListener;
import org.springframework.pulsar.core.PulsarTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;

/**
 * 单个手动上传录音进行录音分析（重试）
 */
@Slf4j
@Component
public class RecordAnalyListener{
    @Resource
    private AsrUtil asrUtil;

    @Resource
    private RecordAnalyService recordAnalyService;

    @Resource
    private PulsarTemplate<String> pulsarTemplate;

    @Resource
    private TaskService taskService;
    @PulsarListener(
            topics = PulsarTopicConstant.RECORD_ANALY_TOPIC,
            subscriptionName = "record-analy-subscription",
            subscriptionType = SubscriptionType.Exclusive,
            concurrency = "1",
            schemaType = SchemaType.STRING
    )
    public void onMessage(String message) {
        log.info("recordAnalyTopic收到ASR的数据信息msg:{}", message);
        RecordAnalyEntity recordAnalyEntity = JSON.parseObject(message, RecordAnalyEntity.class);
        int maxRetries = 3;
        int retryCount = 0;
        String result="";
        // 重试机制
        while (retryCount < maxRetries) {
            try {
                result = asrUtil.callAnalysisService(recordAnalyEntity.getFilePath());
                if (!StringUtils.isBlank( result)) {
                    break; // 成功获取结果，跳出循环
                }
            } catch (Exception e) {
                log.warn("任务{}任务详情{}第{}次调用ASR接口失败，错误信息：{}",
                        recordAnalyEntity.getTaskId(),
                        recordAnalyEntity.getTaskDetailId() ,
                        retryCount + 1,
                        e.getMessage());
                retryCount++;
                if (retryCount < maxRetries) {
                    try {
                        Thread.sleep(1000 * retryCount);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        if (StringUtils.isBlank(result)){
            log.warn("任务{}任务详情{}获取录音分析结果失败",recordAnalyEntity.getTaskId(), recordAnalyEntity.getTaskDetailId());
            return;
        }
        //对录音分析结果进行处理
        recordAnalyEntity.setContent(result);
        //并保存到数据库
        Boolean success = recordAnalyService.saveOrUpdate(recordAnalyEntity);
        //判断是否是AI质检，组装并发送到dialQualityCheckTopic中进行AI质检
        TaskEntity task = taskService.getById(recordAnalyEntity.getTaskId());
        if (success&& task.getQcType().equals(BusinessConstants.TaskConstants.AI_QC_TYPE)){
            AiSmartDialQcMsg aiSmartDialQcMsg = new AiSmartDialQcMsg();
            HashMap<Integer, Long> map = new HashMap<>();
            map.put(recordAnalyEntity.getTaskId(), recordAnalyEntity.getTaskDetailId());
            aiSmartDialQcMsg.setContent( result);
            aiSmartDialQcMsg.setMap(map);
            pulsarTemplate.sendAsync(PulsarTopicConstant.DIAL_QUALITY_CHECK_TOPIC, JSON.toJSONString(aiSmartDialQcMsg))
                    .thenAccept(messageId -> {
                        // 发送成功后证明该任务进行AI质检
                        task.setAiQcStatus(BusinessConstants.TaskConstants.AI_TASK_STATUS_RUNNING);
                        taskService.saveOrUpdate(task);
                        log.info("发送质检任务{}任务详情{}消息成功", recordAnalyEntity.getTaskId(), recordAnalyEntity.getTaskDetailId());
                    })
                    .exceptionally(throwable -> {
                        log.error("发送质检任务{}任务详情{}消息失败", recordAnalyEntity.getTaskId(), recordAnalyEntity.getTaskDetailId());
                        return null;
                    });
        }
    }
}
