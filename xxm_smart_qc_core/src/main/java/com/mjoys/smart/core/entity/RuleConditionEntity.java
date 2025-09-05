package com.mjoys.smart.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 质检任务规则组表
 * @TableName t_qc_rule_condition
 */
@Data
@Accessors(chain = true)
@TableName(value ="t_qc_rule_condition")
public class RuleConditionEntity {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 关联质检任务规则组表的主键ID
     */
    @TableField(value = "condition_group_id")
    private Integer conditionGroupId;

    /**
     * 组优先级（用于排序）
     */
    @TableField(value = "priority")
    private Integer priority;

    /**
     * 字段ID (关联元数据表)
     */
    @TableField(value = "field_id")
    private Integer fieldId;

    /**
     * 操作符 (如 equals,not_equals,contains,not_contains)
     */
    @TableField(value = "operator")
    private String operator;

    /**
     * 匹配值
     */
    @TableField(value = "value")
    private String value;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}