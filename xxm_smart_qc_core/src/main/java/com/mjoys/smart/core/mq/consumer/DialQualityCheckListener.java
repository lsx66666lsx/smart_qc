package com.mjoys.smart.core.mq.consumer;

import com.alibaba.fastjson.JSON;
import com.mjoys.smart.common.constants.RocketmqConstant;
import com.mjoys.smart.core.dto.AiSmartQcMsg;
import com.mjoys.smart.core.service.biz.TaskDetailResultManageService;
import com.mjoys.smart.core.service.db.TaskDetailResultService;
import com.mjoys.smart.entity.RuleCheckResult;
import com.mjoys.smart.utils.DifyUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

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

    @Resource
    private DifyUtil difyUtil;

    @Resource
    private TaskDetailResultManageService taskDetailResultManageService;

    @Override
    public void onMessage(String message) {
        log.info("DialQualityCheckListener收到AI质检的数据信息msg:{}", message);
        AiSmartQcMsg aiSmartQcMsg = JSON.parseObject(message, AiSmartQcMsg.class);
        Map<Integer, Long> map = aiSmartQcMsg.getMap();
        Integer dialId = aiSmartQcMsg.getDialId();
        List<RuleCheckResult> ruleCheckResults = difyUtil.dialogAgent(aiSmartQcMsg.getContent());
        log.info("话单：{}进行AI质检完成",dialId);
        taskDetailResultManageService.updateQcResult(map, ruleCheckResults);
        log.info("话单：{}更新质检详情以及保存该话单质检结果{}操作执行成功",dialId,ruleCheckResults);
    }
}
