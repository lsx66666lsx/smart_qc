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

    @JSONField(name = "风险级别")
    @JsonProperty("风险级别")
    private String riskLevel;

    @JSONField(name = "异常对话")
    @JsonProperty("异常对话")
    private String abnormalDialog;

    @JSONField(name = "原因")
    @JsonProperty("原因")
    private String reason;
}