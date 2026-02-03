package com.mjoys.smart.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * AI质检结果和总结
 */
@Data
@Getter
@Setter
public class RuleCheckResultVo {
    @JSONField(name = "质检小结")
    @JsonProperty("质检小结")
    private String qcComment;
    @JSONField(name = "触发质检项")
    @JsonProperty("触发质检项")
    private List<RuleCheckResult> ruleCheckResults;

}