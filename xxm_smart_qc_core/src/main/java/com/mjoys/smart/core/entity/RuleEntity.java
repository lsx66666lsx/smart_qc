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
 * 质检规则表
 * @TableName t_qc_rule
 */
@Data
@Accessors(chain = true)
@TableName(value ="t_qc_rule")
public class RuleEntity {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 关联 质检模型表 的主键ID
     */
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 质检规则编号(例如A1,A2)
     */
    @TableField(value = "rule_code")
    private String ruleCode;

    /**
     * 质检规则名称
     */
    @TableField(value = "rule_name")
    private String ruleName;

    /**
     * 质检规则说明
     */
    @TableField(value = "rule_desc")
    private String ruleDesc;

    /**
     * 质检规则标签（存储多个标签，可用逗号分隔等方式）
     */
    @TableField(value = "rule_tags")
    private String ruleTags;

    /**
     * 质检规则关键字，多个关键字可用换行符分隔
     */
    @TableField(value = "rule_keywords")
    private String ruleKeywords;

    /**
     * 是否删除，当值为0时，表示未删除，当值为非0时，表示已经删除
     */
    @TableField(value = "is_deleted")
    private Integer isDeleted;

    /**
     * 创建人
     */
    @TableField(value = "created_by")
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 记录更新时间
     */
    @TableField(value = "update_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}