package com.mjoys.smart.core.mq.consumer;

import com.mjoys.smart.common.constants.RocketmqConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketmqConstant.DIAL_BATCH_QUALITY_CHECK_TOPIC,
        consumerGroup = "dial-batch-quality-check-consumer-group"
)
public class DialBatchQualityCheckListener implements RocketMQListener<String> {
    public void onMessage(String message) {
        log.info("DialBatchQualityCheckListener接收到一批质检数据 {}", message);


        log.info("DialBatchQualityCheckListener处理完成");
    }
}
