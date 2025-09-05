package com.mjoys.smart.core.vo;

import lombok.Data;

@Data
public class RuleVO {
    /**
     * 主键
     */
    private Integer id;
    /**
     * 模型id
     */
    private Integer modelId;
    /**
     * 规则编号
     */
    private String ruleCode;
    /**
     * 规则名称
     */
    private String ruleName;
    /**
     * 规则描述
     */
    private String ruleDesc;
    /**
     * 规则标签
     */
    private String ruleTags;

}
