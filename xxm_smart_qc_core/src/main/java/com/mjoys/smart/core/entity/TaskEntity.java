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
 * 质检任务表
 * @TableName qc_task
 */
@Data
@Accessors(chain = true)
@TableName(value ="t_qc_task")
public class TaskEntity {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 质检任务编号
     */
    @TableField(value = "task_number")
    private String taskNumber;
    /**
     * 质检任务名称
     */
    @TableField(value = "task_name")
    private String taskName;

    /**
     * 关联 质检模型表 的主键ID
     */
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 任务说明
     */
    @TableField(value = "task_des")
    private String taskDes;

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
     * AI质检状态0-未开始,1-进行中,2-已暂停,3-已完成
     */
    @TableField(value = "ai_qc_status")
    private Integer aiQcStatus;

    /**
     * 人工质检状态0-未开始,1-进行中,2-已暂停,3-已完成
     */
    @TableField(value = "crm_qc_status")
    private Integer crmQcStatus;

    /**
     * 是否追加数据
     */
    @TableField(value = "is_additional")
    private Integer isAdditional;

    /**
     * 已接通通话范围
     */
    @TableField(value = "call_range")
    private String callRange;

    /**
     * 用户id(审核员)
     */
    @TableField(value = "user_id")
    private Integer userId;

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