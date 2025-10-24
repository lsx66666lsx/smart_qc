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
 * 质检任务详情表
 * @TableName t_qc_task_detail
 */
@Data
@Accessors(chain = true)
@TableName(value ="t_qc_task_detail")
public class TaskDetailEntity {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 任务ID-关联质检任务表的主键ID
     */
    @TableField(value = "task_id")
    private Integer taskId;

    /**
     * 通话记录ID
     */
    @TableField(value = "res_id")
    private Integer resId;

    /**
     * 分配坐席
     */
    @TableField(value = "cust_receiver")
    private String custReceiver;

    /**
     * AI质检状态 0-未完成，1-已失败,2-已完成（仅智能质检有效）
     */
    @TableField(value = "qc_ai_status")
    private Integer qcAiStatus;

    /**
     * 人工质检状态 0-未完成，1-已完成
     */
    @TableField(value = "qc_crm_status")
    private Integer qcCrmStatus;

    /**
     * 触发质检规则
     */
    @TableField(value = "trigger_quality_rule")
    private String triggerQualityRule;

    /**
     * 人工是否修改0-未修改，1-已修改（NULL表示只有人工质检）
     */
    @TableField(value = "is_manual_modified")
    private Integer isManualModified;

    /**
     * 质检类型0-AI质检,1-人工质检
     */
    @TableField(value = "qc_type")
    private Integer qcType;

    /**
     * 质检对象0-人机协同录音,1-人工外呼录音,2-手动上传录音
     */
    @TableField(value = "qc_object")
    private Integer qcObject;

    /**
     * 质检总结
     */
    @TableField(value = "qc_comment")
    private String qcComment;

    /**
     * AI质检总结
     */
    @TableField(value = "ai_qc_comment")
    private String aiQcComment;

    /**
     * AI质检总结
     */
    @TableField(value = "crm_qc_comment")
    private String crmQcComment;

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

    /**
     * AI质检完成时间
     */
    @TableField(value = "ai_qc_finish_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime aiQcFinishTime;

    /**
     * 人工质检完成时间
     */
    @TableField(value = "crm_qc_finish_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime crmQcFinishTime;
}