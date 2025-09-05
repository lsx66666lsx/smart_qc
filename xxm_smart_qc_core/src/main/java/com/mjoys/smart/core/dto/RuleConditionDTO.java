package com.mjoys.smart.core.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 质检任务规则组表
 * @TableName t_qc_rule_condition
 */
@Data
@Accessors(chain = true)
public class RuleConditionDTO {
    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 关联质检任务规则组表的主键ID
     */
    private Integer conditionGroupId;

    /**
     * 组优先级（用于排序）
     */
    private Integer priority;

    /**
     * 字段ID (关联元数据表)
     */
    private Integer fieldId;

    /**
     * 操作符 (如 equals,not_equals,contains,not_contains)
     */
    private String operator;

    /**
     * 匹配值
     */
    private String value;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}