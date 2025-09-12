package com.mjoys.smart.core.mq.consumer;

import com.mjoys.smart.common.constants.RocketmqConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

/**
 * 单个手动上传录音进行录音分析（重试）
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketmqConstant.RECORD_ANALY_TOPIC,
        consumerGroup = "record-analy-consumer-group"
)
public class RecordAnalyListener implements RocketMQListener<String> {
    @Override
    public void onMessage(String s) {

    }
}
