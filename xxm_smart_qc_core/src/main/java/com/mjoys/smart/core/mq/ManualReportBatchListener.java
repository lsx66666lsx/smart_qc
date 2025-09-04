package com.mjoys.smart.core.mq;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
//@Component
@RocketMQMessageListener(
        topic = "testSmart",
        consumerGroup = "test-smart"
)
public class ManualReportBatchListener implements RocketMQListener<String> {


    @Override
    public void onMessage(String message) {
        log.info("ManualReportBatchListener收到ai相关外呼msg:{}", message);
    }
}