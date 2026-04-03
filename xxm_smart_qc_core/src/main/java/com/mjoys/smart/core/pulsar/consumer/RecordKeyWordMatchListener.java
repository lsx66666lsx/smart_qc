package com.mjoys.smart.core.pulsar.consumer;

import com.alibaba.fastjson2.JSON;
import com.mjoys.smart.common.constants.PulsarTopicConstant;
import com.mjoys.smart.core.dto.request.RecordKeywordRequest;
import com.mjoys.smart.core.service.biz.TaskContentKeywordManageService;
import com.mjoys.smart.utils.StringHandleUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.pulsar.client.api.SubscriptionType;
import org.apache.pulsar.common.schema.SchemaType;
import org.springframework.pulsar.annotation.PulsarListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 关键词匹配监听器。
 *
 * <p>当前监听的消息只在“创建外呼任务”后发送，用于把对话文本中的
 * 关键词命中结果提前算好并落库，方便前端后续直接高亮展示。</p>
 *
 * <p>监听器本身只负责三件事：</p>
 * <p>1. 解压消息体</p>
 * <p>2. 反序列化为请求对象</p>
 * <p>3. 调用业务服务执行匹配和落库</p>
 *
 * <p>真正的规则加载、文本标准化、位置计算、结果聚合都放在
 * {@link TaskContentKeywordManageService} 中，避免监听器和业务逻辑混在一起。</p>
 */
@Slf4j
@Component
public class RecordKeyWordMatchListener {
    @Resource
    private TaskContentKeywordManageService taskContentKeywordManageService;

    @PulsarListener(
            topics = PulsarTopicConstant.RECORD_KEYWORD_MATCH_TOPIC,
            subscriptionName = PulsarTopicConstant.RECORD_KEYWORD_MATCH_SUBSCRIPTION,
            subscriptionType = SubscriptionType.Exclusive,
            concurrency = "1",
            schemaType = SchemaType.STRING
    )
    /**
     * 消息体格式：压缩后的 List<RecordKeywordRequest> JSON 字符串。
     */
    public void onMessage(String message) {
        String unCompress = StringHandleUtils.uncompress(message);
        List<RecordKeywordRequest> recordKeywordRequests = JSON.parseArray(unCompress, RecordKeywordRequest.class);
        if (recordKeywordRequests == null || recordKeywordRequests.isEmpty()) {
            log.info("Keyword match message is empty, skip processing");
            return;
        }
        log.info("Received keyword match message, size={}", recordKeywordRequests.size());
        taskContentKeywordManageService.batchMatchAndSave(recordKeywordRequests);
        log.info("Finished keyword match message, size={}", recordKeywordRequests.size());
    }
}
