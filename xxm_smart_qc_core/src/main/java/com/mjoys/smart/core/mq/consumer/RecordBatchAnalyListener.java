package com.mjoys.smart.core.mq.consumer;

import com.mjoys.smart.common.constants.RocketmqConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketmqConstant.RECORD_BATCH_ANALY_TOPIC,
        consumerGroup = "record-batch-analy-consumer-group"
)
public class RecordBatchAnalyListener implements RocketMQListener<String> {
    @Override
    public void onMessage(String s) {

    }
}
