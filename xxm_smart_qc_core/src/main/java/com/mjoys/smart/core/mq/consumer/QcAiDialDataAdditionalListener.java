package com.mjoys.smart.core.mq.consumer;

import com.alibaba.fastjson.JSON;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.RocketmqConstant;
import com.mjoys.smart.core.dto.DialResultMsg;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.biz.FieldMetadataManageService;
import com.mjoys.smart.core.service.biz.TaskConditionGroupManageService;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import com.mjoys.smart.feign.entity.ConditionGroup;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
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
    private TaskManageService taskManageService;

    @Resource
    private TaskConditionGroupManageService ruleConditionGroupManageService;

    @Resource
    private FieldMetadataManageService fieldMetadataManageService;

    @Resource
    private FieldMetadataFeignClient fieldMetadataFeignClient;
    @Override
    public void onMessage(String message) {
        log.info("qcAiDialDataAdditionalListener收到ai相关外呼msg:{}", message);
        //获取新产生的话单信息
        DialResultMsg dialResultMsg = JSON.parseObject(message, DialResultMsg.class);
        Integer dialId = dialResultMsg.getData().get(0).getDialId();
        //获取质检对象是AI外呼并且追加数据的质检任务集合
        List<TaskEntity> taskList =taskManageService.getAdditionalTask(BusinessConstants.TaskConstants.AI_QC_Object);
        if (taskList.size()==0){
            log.info("没有AI质检任务");
        }
        for (TaskEntity task : taskList) {
            //获取质检任务条件组
            List<ConditionGroup> conditionGroupByTaskId=ruleConditionGroupManageService.getConditionGroupByTaskId(task.getId());
            //根据任务条件组进行拼接SQL语句
            String result = fieldMetadataManageService.generateWhereSql(conditionGroupByTaskId, BusinessConstants.TaskConstants.AI_QC_Object);
            String whereSql = result+"and t1.id="+dialId;
            //增加话单
            Integer count = fieldMetadataFeignClient.queryAiDialCount(whereSql, BusinessConstants.SecurityConstants.FROM_IN).getCount();
            if (count>0){
                log.info("该话单{}不符合质检任务{}的条件要求",dialId,task.getTaskName());
                continue;
            }

        }
    }
}
