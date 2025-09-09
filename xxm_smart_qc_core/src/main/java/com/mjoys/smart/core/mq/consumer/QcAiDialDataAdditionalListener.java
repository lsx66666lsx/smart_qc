package com.mjoys.smart.core.mq.consumer;

import com.alibaba.fastjson.JSON;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.RocketmqConstant;
import com.mjoys.smart.core.dto.DialResultMsg;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.core.service.db.TaskService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;


@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketmqConstant.AI_DIAL_DATA_ADDITIONAL_TOPIC,
        consumerGroup = "ai-dial-result-data-additional-consumer-group",
        consumeThreadMax = 1)
public class QcAiDialDataAdditionalListener implements RocketMQListener<String> {

    @Resource
    private TaskService taskService;
    @Autowired
    private TaskManageService taskManageService;

    @Override
    public void onMessage(String message) {
        log.info("qcAiDialDataAdditionalListener收到ai相关外呼msg:{}", message);
        DialResultMsg dialResultMsg = JSON.parseObject(message, DialResultMsg.class);
        List<TaskEntity> taskList =taskManageService.getAdditionalTask(BusinessConstants.TaskConstants.AI_QC_Object);
        for (TaskEntity task : taskList) {

        }
    }
}
