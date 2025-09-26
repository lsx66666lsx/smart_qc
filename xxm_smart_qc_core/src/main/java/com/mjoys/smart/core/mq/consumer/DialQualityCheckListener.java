//package com.mjoys.smart.core.mq.consumer;
//
//import com.alibaba.fastjson.JSON;
//import com.mjoys.smart.common.constants.BusinessConstants;
//import com.mjoys.smart.common.constants.RocketmqConstant;
//import com.mjoys.smart.core.dto.Msg.AiSmartDialQcMsg;
//import com.mjoys.smart.core.dto.TaskDTO;
//import com.mjoys.smart.core.service.biz.TaskDetailManageService;
//import com.mjoys.smart.core.service.biz.TaskDetailResultManageService;
//import com.mjoys.smart.core.service.biz.TaskManageService;
//import com.mjoys.smart.entity.RuleCheckResult;
//import com.mjoys.smart.utils.DifyUtil;
//import jakarta.annotation.Resource;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
//import org.apache.rocketmq.spring.core.RocketMQListener;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Map;
//
///**
// * 对AI外呼或人工外呼数据进行  AI质检(处理数据追加)
// * 重试按钮(单个任务详情智能质检)
// */
//@Slf4j
//@Component
//@RocketMQMessageListener(
//        topic = RocketmqConstant.DIAL_QUALITY_CHECK_TOPIC,
//        consumerGroup = "dial-quality-check-consumer-group",
//        consumeThreadMax = 1,
//        consumeThreadNumber = 1
//)
//public class DialQualityCheckListener implements RocketMQListener<String> {
//
//    @Resource
//    private DifyUtil difyUtil;
//
//    @Resource
//    private TaskDetailResultManageService taskDetailResultManageService;
//
//    @Resource
//    private TaskDetailManageService taskDetailManageService;
//
//    @Resource
//    private TaskManageService taskManageService;
//    @Override
//    public void onMessage(String message) {
//        log.info("DialQualityCheckListener收到AI质检的数据信息msg:{}", message);
//        log.info("DialQualityCheckListener开始处理接受到的AI质检数据:{}", System.currentTimeMillis());
//        //获取追加或重试数据的信息
//        AiSmartDialQcMsg aiSmartQcMsg = JSON.parseObject(message, AiSmartDialQcMsg.class);
//        Map<Integer, Long> map = aiSmartQcMsg.getMap();
//        Integer taskId = map.keySet().iterator().next();
//        Long taskDetailId = map.values().iterator().next();
//
//        List<RuleCheckResult> ruleCheckResults = null;
//        int maxRetries = 3;
//        int retryCount = 0;
//
//        // 重试机制
//        while (retryCount < maxRetries) {
//            try {
//                ruleCheckResults = difyUtil.dialogAgent(aiSmartQcMsg.getContent());
//                if (ruleCheckResults != null) {
//                    break; // 成功获取结果，跳出循环
//                }
//            } catch (Exception e) {
//                log.warn("任务详情{}第{}次调用difyUtil.dialogAgent失败，错误信息：{}",taskDetailId ,retryCount + 1, e.getMessage());
//                retryCount++;
//                if (retryCount < maxRetries) {
//                    try {
//                        Thread.sleep(1000 * retryCount);
//                    } catch (InterruptedException ie) {
//                        Thread.currentThread().interrupt();
//                        break;
//                    }
//                }
//            }
//        }
//
//        if (ruleCheckResults == null) {
//            log.error("调用difyUtil.dialogAgent失败，已重试{}次，任务详情ID：{}", maxRetries, taskDetailId);
//            taskDetailManageService.updateBatchFailTaskDetail(map);
//            return;
//        }
//
//        log.info("任务详情：{}进行AI质检完成",taskDetailId);
//        taskDetailResultManageService.updateQcResult(map, ruleCheckResults);
//        //将原先任务完成因数据追加后改为进行中的数据，重新改为已完成
//        if (aiSmartQcMsg.getAiQcTaskIdAndQCStatus() != null&& aiSmartQcMsg.getAiQcTaskIdAndQCStatus().size() > 0){
//            taskManageService.updateBatchTask(aiSmartQcMsg.getAiQcTaskIdAndQCStatus(), BusinessConstants.TaskConstants.TASK_STATUS_FINISH);
//        }else if(taskDetailManageService.getTaskDetailByQCStatus(taskId,BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FINISH)){
//            //单个数据质检完成后，判断任务是否需要修改状态
//            //针对重试的任务详情质检后，判断任务是否全部完成质检，并修改状态
//            taskManageService.updateTaskById(new TaskDTO().setId(taskId)
//                    .setQcStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FINISH)
//                    .setFinishTime(LocalDateTime.now()));
//        }
//        log.info("DialQualityCheckListener处理完成接收到的AI质检数据:{}", System.currentTimeMillis());
//        log.info("任务详情：{}更新质检详情以及保存该话单质检结果{}操作执行成功",taskDetailId,ruleCheckResults);
//    }
//}
