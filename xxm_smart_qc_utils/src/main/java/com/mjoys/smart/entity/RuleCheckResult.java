package com.mjoys.smart.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;


/**
 * AI质检结果的映射
 */
@Data
public class RuleCheckResult {
    @JSONField(name = "规则编号")
    @JsonProperty("规则编号")
    private String ruleCode;

    /**
     * 0-机器人、1-客户
     */
    @JSONField(name = "说话方")
    @JsonProperty("说话方")
    private String speaker;

    @JSONField(name = "对话内容")
    @JsonProperty("对话内容")
    private String abnormalDialog;

    @JSONField(name = "原因")
    @JsonProperty("原因")
    private String reason;
}