package com.mjoys.smart.core.vo;

import lombok.Data;

@Data
public class TaskQueryVO extends TaskVO{
    /**
     * 模型名称
     */
    private String modelName;
    /**
     * 已质检数量
     */
    private Integer qcedCount;
    /**
     * 总数量
     */
    private Integer totalCount;
    /**
     * 人工审核状态
     */
    private Integer manualStatus;
    /**
     * 质检百分比
     */
    private Double qcPercent;
    /**
     * 用户名称
     */
    private String userName;
}
