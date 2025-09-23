//package com.mjoys.smart.core.mq.consumer;
//
//import com.alibaba.fastjson.JSON;
//import com.mjoys.smart.common.constants.BusinessConstants;
//import com.mjoys.smart.common.constants.RocketmqConstant;
//import com.mjoys.smart.core.dto.Msg.AiSmartDialQcMsg;
//import com.mjoys.smart.core.dto.Msg.DialResultMsg;
//import com.mjoys.smart.core.entity.TaskDetailEntity;
//import com.mjoys.smart.core.entity.TaskEntity;
//import com.mjoys.smart.core.service.biz.FieldMetadataManageService;
//import com.mjoys.smart.core.service.biz.TaskConditionGroupManageService;
//import com.mjoys.smart.core.service.biz.TaskDetailManageService;
//import com.mjoys.smart.core.service.biz.TaskManageService;
//import com.mjoys.smart.feign.FieldMetadataFeignClient;
//import com.mjoys.smart.entity.ConditionGroup;
//import com.mjoys.smart.entity.DialResultVo;
//import jakarta.annotation.Resource;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
//import org.apache.rocketmq.spring.core.RocketMQListener;
//import org.apache.rocketmq.spring.core.RocketMQTemplate;
//import org.springframework.messaging.support.MessageBuilder;
//import org.springframework.stereotype.Component;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
///**
// * AI外呼数据追加
// */
//@Slf4j
//@Component
//@RocketMQMessageListener(
//        topic = RocketmqConstant.AI_DIAL_DATA_ADDITIONAL_TOPIC,
//        consumerGroup = "ai-dial-result-data-additional-consumer-group",
//        consumeThreadMax = 1,
//        consumeThreadNumber = 1
//)
//public class QcAiDialDataAdditionalListener implements RocketMQListener<String> {
//
//    @Resource
//    private TaskManageService taskManageService;
//
//    @Resource
//    private TaskConditionGroupManageService ruleConditionGroupManageService;
//
//    @Resource
//    private FieldMetadataManageService fieldMetadataManageService;
//
//    @Resource
//    private FieldMetadataFeignClient fieldMetadataFeignClient;
//
//    @Resource
//    private TaskDetailManageService taskDetailManageService;
//
//    @Resource
//    private RocketMQTemplate rocketMQTemplate;
//    @Override
//    public void onMessage(String message) {
//        //TODO 待人工外呼数据追加实现后，和这边整合，封装一个方法进行AI外呼和人工外呼一样的逻辑执行
//        log.info("QcAiDialDataAdditionalListener收到ai相关外呼msg:{}", message);
//        //获取新产生的话单信息
//        DialResultMsg dialResultMsg = JSON.parseObject(message, DialResultMsg.class);
//        Integer dialId = dialResultMsg.getData().get(0).getDialId();
//        //获取质检对象是AI外呼并且追加数据的质检任务集合
//        List<TaskEntity> taskList =taskManageService.getAdditionalTask(BusinessConstants.TaskConstants.AI_QC_Object);
//        if (taskList.size()==0){
//            log.info("没有AI质检任务");
//        }
//        //存储组装后的任务详情
//        List<TaskDetailEntity> taskDetailList = new ArrayList<>();
//        //符合条件并且是AI质检
//        List<Integer> aiQcTaskIdList = new ArrayList<>();
//        //符合条件、AI之间、并且已有数据全部质检完成（修改状态）
//        List<Integer> aiQcTaskIdAndQCStatus = new ArrayList<>();
//        for (TaskEntity task : taskList) {
//            //判断该任务中的任务详情数据量是否达到最大值
//            Integer count =taskDetailManageService.countByTaskId(task.getId());
//            if (count>=BusinessConstants.TaskDetailConstants.TASK_DETAIL_Max_DATA_COUNT){
//                log.info("任务{}中的质检任务详情数已满",task.getTaskName());
//            }
//            //获取质检任务条件组
//            List<ConditionGroup> conditionGroupByTaskId=ruleConditionGroupManageService.getConditionGroupByTaskId(task.getId());
//            //根据任务条件组进行拼接SQL语句
//            String result = fieldMetadataManageService.generateWhereSql(conditionGroupByTaskId, BusinessConstants.TaskConstants.AI_QC_Object);
//            String whereSql = result+"and t1.id="+dialId;
//            //增加话单
//            DialResultVo dialResultVo = fieldMetadataFeignClient.queryNewAiDialResult(whereSql, BusinessConstants.SecurityConstants.FROM_IN);
//
//            if (dialResultVo== null|| dialResultVo.getCustReceiver()== null){
//                log.info("该话单{}不符合质检任务{}的条件要求",dialId,task.getTaskName());
//                continue;
//            }
//            TaskDetailEntity taskDetailEntity = new TaskDetailEntity().setTaskId(task.getId())
//                    .setResId(dialId)
//                    .setCustReceiver(dialResultVo.getCustReceiver())
//                    .setQcAiStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_RUNNING)
//                    .setQcCrmStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_RUNNING)
//                    .setIsManualModified(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_NOT_MODIFY)
//                    .setQcType(task.getQcType())
//                    .setQcObject(BusinessConstants.TaskConstants.AI_QC_Object);
//            //如果任务是AI质检任务，则将任务id添加质检任务集合中
//            if (task.getQcType()== BusinessConstants.TaskConstants.AI_QC_Object){
//                aiQcTaskIdList.add(task.getId());
//            }
//            if (task.getQcStatus()==BusinessConstants.TaskConstants.TASK_STATUS_FINISH){
//                aiQcTaskIdAndQCStatus.add(task.getId());
//            }
//            //将符合条件的任务添加进集合
//            taskDetailList.add(taskDetailEntity);
//        }
//        if (taskDetailList.size()==0){
//            log.info("没有符合条件的质检任务");
//            return;
//        }
//        //将符合条件的任务生成对应的任务详情并存储到数据库中
//        Boolean saveBatch =taskDetailManageService.saveBatch(taskDetailList);
//        //批量更新任务状态
//        taskManageService.updateBatchTask(aiQcTaskIdAndQCStatus,BusinessConstants.TaskConstants.TASK_STATUS_RUNNING);
//        //需要AI质检的任务id和任务详情id
//        Map<Integer, Long> map = new HashMap<>();
//        taskDetailList.stream().forEach(taskDetailEntity -> {
//            if (aiQcTaskIdList.contains(taskDetailEntity.getTaskId())) {
//                // 该任务ID在aiQcTaskIdList集合中，将任务ID和任务详情ID添加进map中
//                map.put(taskDetailEntity.getTaskId(), taskDetailEntity.getId());
//            }
//        });
//        String content = fieldMetadataFeignClient.queryAiDialContent(dialId, BusinessConstants.SecurityConstants.FROM_IN).getContent();
//        log.info("话单{}数据追加完成",dialId);
//        try {
//            rocketMQTemplate.send(RocketmqConstant.DIAL_QUALITY_CHECK_TOPIC,
//                    MessageBuilder
//                            .withPayload(new AiSmartDialQcMsg(dialId,map, content,aiQcTaskIdAndQCStatus))
//                            .build()
//            );
//        } catch (Exception e) {
//            log.error("发送话单数据录音文本到MQ失败，话单id: {}, 错误: {}", dialId, e.getMessage(), e);
//        }
//    }
//}
