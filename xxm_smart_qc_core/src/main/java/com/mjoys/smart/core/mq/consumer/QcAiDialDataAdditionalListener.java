
package com.mjoys.smart.core.mq.consumer;

import com.alibaba.fastjson2.JSON;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.RocketmqConstant;
import com.mjoys.smart.core.dto.Msg.DialResultMsg;
import com.mjoys.smart.core.dto.request.DialBatchQualityCheckRequest;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.biz.*;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import com.mjoys.smart.utils.StringHandleUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.pulsar.common.schema.SchemaType;
import org.springframework.pulsar.annotation.PulsarListener;
import org.springframework.pulsar.core.PulsarTemplate;
import org.springframework.stereotype.Component;

import java.util.List;


/**
 * AI外呼数据追加
 */
@Slf4j
@Component
public class QcAiDialDataAdditionalListener{

    @Resource
    private TaskManageService taskManageService;

    @Resource
    private FieldMetadataFeignClient fieldMetadataFeignClient;

    @Resource
    private PulsarTemplate<String> pulsarTemplate;

    @Resource
    private DataAdditionalManageService dataAdditionalManageService;
    @PulsarListener(
            topics = RocketmqConstant.AI_DIAL_DATA_ADDITIONAL_TOPIC,
            subscriptionName = "ai-dial-result-data-additional-subscription",
            subscriptionType = org.apache.pulsar.client.api.SubscriptionType.Shared,
            concurrency = "1",
            schemaType = SchemaType.STRING
    )
    public void onMessage(String message) {
        //人工外呼数据追加实现后，和这边整合，封装一个方法进行AI外呼和人工外呼一样的逻辑执行
        log.info("QcAiDialDataAdditionalListener收到ai相关外呼msg:{}", message);
        //获取新产生的话单信息
        DialResultMsg dialResultMsg = JSON.parseObject(message, DialResultMsg.class);
        Integer dialId = dialResultMsg.getData().get(0).getDialId();
        //获取质检对象是AI外呼并且追加数据的质检任务集合
        List<TaskEntity> taskList =taskManageService.getAdditionalTask(BusinessConstants.TaskConstants.AI_QC_Object);
        if (taskList.size()==0){
            log.info("没有AI外呼质检任务");
            return;
        }
        List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests = dataAdditionalManageService.dialDataAdditional(dialId, taskList,BusinessConstants.TaskConstants.AI_QC_Object);
        if (dialBatchQualityCheckRequests==null||dialBatchQualityCheckRequests.size()==0||dialBatchQualityCheckRequests.get(0).getAiQcTaskIdAndQCStatus()==null){
            return;
        }
        log.info("AI外呼话单{}数据追加完成",dialId);
        try {
            pulsarTemplate.send(RocketmqConstant.DIAL_BATCH_QUALITY_CHECK_TOPIC,
                    StringHandleUtils.compress(JSON.toJSONString(dialBatchQualityCheckRequests))
            );
        } catch (Exception e) {
            log.error("发送AI外呼话单数据录音文本到MQ失败，话单id: {}, 错误: {}", dialId, e.getMessage(), e);
        }
    }
}