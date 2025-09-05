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
 * 质检任务详情结果表
 * @TableName t_qc_task_detail_result
 */
@Data
@Accessors(chain = true)
@TableName(value ="t_qc_task_detail_result")
public class TaskDetailResultEntity {
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 任务ID-关联质检任务表的主键ID
     */
    @TableField(value = "task_id")
    private Integer taskId;

    /**
     * 任务详情id
     */
    @TableField(value = "task_detail_id")
    private Long taskDetailId;

    /**
     * 质检结果类型0-AI质检,1-人工质检
     */
    @TableField(value = "qc_result_type")
    private Integer qcResultType;

    /**
     * 规则id
     */
    @TableField(value = "rule_id")
    private Integer ruleId;

    /**
     * 质检规则编号(例如A1,A2)
     */
    @TableField(value = "rule_code")
    private String ruleCode;

    /**
     * 质检规则说明
     */
    @TableField(value = "rule_desc")
    private String ruleDesc;

    /**
     * 异常对话
     */
    @TableField(value = "exc_record")
    private String excRecord;

    /**
     * 质检备注
     */
    @TableField(value = "comment")
    private String comment;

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
     * 更新时间
     */
    @TableField(value = "update_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}