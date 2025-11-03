package com.mjoys.smart.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * AI质检结果的映射
 */
@Data
@Getter
@Setter
public class RuleCheckResult {
    @JSONField(name = "规则编号")
    @JsonProperty("规则编号")
    private String ruleId;

    /**
     * 0-机器人、1-客户
     */
    @JSONField(name = "说话方")
    @JsonProperty("说话方")
    private Integer Speaker;

    @JSONField(name = "对话内容")
    @JsonProperty("对话内容")
    private String abnormalDialog;

    @JSONField(name = "原因")
    @JsonProperty("原因")
    private String reason;
}