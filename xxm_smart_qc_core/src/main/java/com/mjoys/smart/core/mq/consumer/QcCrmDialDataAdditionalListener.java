package com.mjoys.smart.core.mq.consumer;

import com.mjoys.smart.common.constants.RocketmqConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.springframework.stereotype.Component;

/**
 * 人工外呼数据追加
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketmqConstant.CRM_DIAL_DATA_ADDITIONAL_TOPIC,
        consumerGroup = "crm-dial-result-data-additional-consumer-group"
)
public class QcCrmDialDataAdditionalListener {
}
