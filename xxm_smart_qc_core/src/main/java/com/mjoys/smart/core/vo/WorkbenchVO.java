package com.mjoys.smart.core.vo;

import lombok.Data;

@Data
public class WorkbenchVO {
    /**
     * 任务ID
     */
    private Integer id;
    /**
     * 任务名称
     */
    private String taskName;
    /**
     * 质检类型
     */
    private Integer qcType;
    /**
     * 质检状态
     */
    private Integer qcStatus;
    /**
     * 模型名称
     */
    private String modelName;
    /**
     * 未质检数量
     */
    private Integer remainCallCount = 0;
    /**
     * 已质检数量
     */
    private Integer qcedCallCount = 0;
    /**
     * 审核进度
     */
    private Double qcRate = 0.0;
}
