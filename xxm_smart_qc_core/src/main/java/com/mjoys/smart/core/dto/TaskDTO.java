package com.mjoys.smart.core.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.mjoys.smart.common.constants.PageInfo;
import com.mjoys.smart.core.entity.TaskEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 质检任务表
 * @TableName qc_task
 */
@Data
@Accessors(chain = true)
public class TaskDTO extends PageInfo {
    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 质检任务编号
     */
    private String taskNumber;

    /**
     * 质检任务名称
     */
    private String taskName;

    /**
     * 关联 质检模型表 的主键ID
     */
    private Integer modelId;

    /**
     * 任务说明
     */
    private String taskDes;

    /**
     * 质检类型0-AI质检,1-人工质检
     */
    private Integer qcType;

    /**
     * 质检对象0-人机协同录音,1-人工外呼录音,2-手动上传录音
     */
    private Integer qcObject;

    /**
     * AI质检状态0-未开始,1-进行中,2-已暂停,3-已完成
     */
    private Integer aiQcStatus;

    /**
     * 人工质检状态0-未开始,1-进行中,2-已暂停,3-已完成
     */
    private Integer crmQcStatus;

    /**
     * 是否追加数据
     */
    private Integer isAdditional;

    /**
     * 已接通通话范围
     */
    private String callRange;

    /**
     * 用户id(审核员)
     */
    private Integer userId;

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

    public TaskEntity toEntity(){
        TaskEntity taskEntity = new TaskEntity()
                .setTaskNumber(this.taskNumber)
                .setTaskName(this.taskName)
                .setModelId(this.modelId)
                .setTaskDes(this.taskDes)
                .setQcType(this.qcType)
                .setQcObject(this.qcObject)
                .setAiQcStatus(this.aiQcStatus)
                .setCrmQcStatus(this.crmQcStatus)
                .setIsAdditional(this.isAdditional)
                .setCallRange(this.callRange)
                .setUserId(this.userId)
                .setCreatedBy(this.createdBy)
                .setAiQcFinishTime(this.aiQcFinishTime)
                .setCrmQcFinishTime(this.crmQcFinishTime);
        return taskEntity;
    }
}