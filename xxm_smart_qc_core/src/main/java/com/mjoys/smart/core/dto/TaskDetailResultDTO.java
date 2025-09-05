package com.mjoys.smart.core.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 质检任务详情结果表
 * @TableName t_qc_task_detail_result
 */
@Data
@Accessors(chain = true)
public class TaskDetailResultDTO {
    /**
     * 主键id
     */
    private Long id;

    /**
     * 任务ID-关联质检任务表的主键ID
     */
    private Integer taskId;

    /**
     * 任务详情id
     */
    private Long taskDetailId;

    /**
     * 质检结果类型0-AI质检,1-人工质检
     */
    private Integer qcResultType;

    /**
     * 规则id
     */
    private Integer ruleId;

    /**
     * 质检规则编号(例如A1,A2)
     */
    private String ruleCode;

    /**
     * 质检规则说明
     */
    private String ruleDesc;

    /**
     * 异常对话
     */
    private String excRecord;

    /**
     * 质检备注
     */
    private String comment;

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
}