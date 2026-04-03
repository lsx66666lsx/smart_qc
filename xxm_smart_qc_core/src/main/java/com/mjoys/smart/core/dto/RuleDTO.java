package com.mjoys.smart.core.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RuleDTO {
    /**
     * 主键id
     */
    private Integer id;

    /**
     * 模型id
     */
    @NotNull(message = "modelId不能为空")
    private Integer modelId;

    /**
     * 规则名称
     */
    @NotBlank(message = "质检规则名称不能为空")
    @Size(max = 10, message = "质检规则名称不能超过10个字符")
    private String ruleName;

    /**
     * 规则编号
     */
    @NotBlank(message = "质检规则编号不能为空")
    @Size(max = 10, message = "质检规则编号不能超过10个字符")
    private String ruleCode;

    /**
     * 规则说明
     */
    @NotBlank(message = "质检规则说明不能为空")
    @Size(max = 500, message = "质检规则说明不能超过500个字符")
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
