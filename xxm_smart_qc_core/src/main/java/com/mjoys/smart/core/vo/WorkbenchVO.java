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
     * 质检对象
     */
    private Integer qcObject;
    /**
     * AI质检状态
     */
    private Integer aiQcStatus;
    /**
     * 人工质检状态
     */
    private Integer crmQcStatus;
    /**
     * 模型ID
     */
    private Integer modelId;
    /**
     * 模型名称
     */
    private String modelName;
    /**
     * 未质检详情数量
     */
    private Integer remainCallCount = 0;
    /**
     * 已质检详情数量
     */
    private Integer qcedCallCount = 0;
    /**
     * 详情总数
     */
    private Integer totalCallCount = 0;
    /**
     * 审核进度
     */
    private Double qcRate = 0.0;
}
