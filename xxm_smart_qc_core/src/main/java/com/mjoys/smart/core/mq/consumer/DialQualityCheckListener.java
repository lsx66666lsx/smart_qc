package com.mjoys.smart.core.mq.consumer;

import com.alibaba.fastjson.JSON;
import com.mjoys.smart.common.constants.RocketmqConstant;
import com.mjoys.smart.core.dto.AiSmartQcMsg;
import com.mjoys.smart.core.dto.DialResultMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;
/**
 * 对AI外呼或人工外呼数据进行AI质检(处理数据追加)
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketmqConstant.DIAL_QUALITY_CHECK_TOPIC,
        consumerGroup = "qc-smart-consumer-group"
)
public class DialQualityCheckListener implements RocketMQListener<String> {

    @Override
    public void onMessage(String message) {
        log.info("DialQualityCheckListener收到AI质检的数据信息msg:{}", message);
        AiSmartQcMsg aiSmartQcMsg = JSON.parseObject(message, AiSmartQcMsg.class);

    }
}
