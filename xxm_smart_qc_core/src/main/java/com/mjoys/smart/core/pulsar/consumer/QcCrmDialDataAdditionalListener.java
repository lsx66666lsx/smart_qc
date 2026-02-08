package com.mjoys.smart.core.pulsar.consumer;

import com.alibaba.fastjson2.JSON;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.PulsarTopicConstant;
import com.mjoys.smart.core.dto.Msg.DialResultMsg;
import com.mjoys.smart.core.dto.request.DialBatchQualityCheckRequest;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.biz.DataAdditionalManageService;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.utils.StringHandleUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.pulsar.client.api.SubscriptionType;
import org.apache.pulsar.common.schema.SchemaType;
import org.springframework.pulsar.annotation.PulsarListener;
import org.springframework.pulsar.core.PulsarTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 人工外呼数据追加
 */
@Slf4j
@Component
public class QcCrmDialDataAdditionalListener{
    @Resource
    private TaskManageService taskManageService;

    @Resource
    private DataAdditionalManageService dataAdditionalManageService;

    @Resource
    private PulsarTemplate<String> pulsarTemplate;
    @PulsarListener(
            topics = PulsarTopicConstant.CRM_DIAL_DATA_ADDITIONAL_TOPIC,
            subscriptionName = "ai-dial-result-data-additional-subscription",
            subscriptionType = SubscriptionType.Shared,
            concurrency = "1",
            schemaType = SchemaType.STRING
    )
    public void onMessage(String message) {
        log.info("QcAiDialDataAdditionalListener收到ai相关外呼msg:{}", message);
        DialResultMsg dialResultMsg = JSON.parseObject(message, DialResultMsg.class);
        Integer dialId = dialResultMsg.getData().get(0).getDialId();
        //获取质检对象是人工外呼并且追加数据的质检任务集合
        List<TaskEntity> taskList =taskManageService.getAdditionalTask(BusinessConstants.TaskConstants.MANUAL_QC_Object);
        if (taskList.size()==0){
            log.info("没有人工外呼质检任务");
            return ;
        }
        List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests = dataAdditionalManageService.dialDataAdditional(dialId, taskList, BusinessConstants.TaskConstants.MANUAL_QC_Object);
        if (dialBatchQualityCheckRequests==null||dialBatchQualityCheckRequests.size()==0||dialBatchQualityCheckRequests.get(0).getAiQcTaskIdAndQCStatus()==null){
            return;
        }
        log.info("人工外呼话单{}数据追加完成",dialId);
        try {
            pulsarTemplate.send(PulsarTopicConstant.DIAL_BATCH_QUALITY_CHECK_TOPIC,
                    StringHandleUtils.compress(JSON.toJSONString(dialBatchQualityCheckRequests))
            );
        } catch (Exception e) {
            log.error("发送人工外呼话单数据录音文本到MQ失败，话单id: {}, 错误: {}", dialId, e.getMessage(), e);
        }
    }
}
