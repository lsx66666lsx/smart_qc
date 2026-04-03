package com.mjoys.smart.core.vo;

import com.baomidou.mybatisplus.annotation.TableField;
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

    /**
     * 质检规则关键字，多个关键字可用换行符分隔
     */
    private String ruleKeywords;

}
