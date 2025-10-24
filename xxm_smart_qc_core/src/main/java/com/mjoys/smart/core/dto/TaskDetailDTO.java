package com.mjoys.smart.core.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.mjoys.smart.common.constants.PageInfo;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 质检任务详情表
 * @TableName t_qc_task_detail
 */
@Data
@Accessors(chain = true)
public class TaskDetailDTO extends PageInfo {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 任务ID-关联质检任务表的主键ID
     */
    private Integer taskId;

    /**
     * 通话记录ID
     */
    private Integer resId;

    /**
     * 分配坐席
     */
    private String custReceiver;

    /**
     * AI质检状态 0-未完成，1-已失败,2-已完成（仅智能质检有效）
     */
    private Integer qcAiStatus;

    /**
     * 人工审核状态 0-未完成，1-已完成
     */
    private Integer qcCrmStatus;

    /**
     * 触发质检规则
     */
    private String triggerQualityRule;

    /**
     * 人工是否修改0-未修改，1-已修改（NULL表示只有人工质检）
     */
    private Integer isManualModified;

    /**
     * 质检类型0-AI质检,1-人工质检
     */
    private Integer qcType;

    /**
     * 质检对象0-人机协同录音,1-人工外呼录音,2-手动上传录音
     */
    private Integer qcObject;

    /**
     * AI质检总结
     */
    private String aiQcComment;

    /**
     * 人工质检总结
     */
    private String crmQcComment;

    /**
     * 创建人
     */
    private String createdBy;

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

    /**
     * AI质检完成时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime aiQcFinishTime;

    /**
     * 人工质检完成时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime crmQcFinishTime;
}