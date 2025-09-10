package com.mjoys.smart.core.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 质检任务规则组表
 * @TableName t_qc_rule_condition_group
 */
@Data
@Accessors(chain = true)
public class TaskConditionGroupDTO {
    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 关联质检任务表的ID
     */
    private Integer taskId;

    /**
     * 组优先级（用于排序）
     */
    private Integer priority;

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