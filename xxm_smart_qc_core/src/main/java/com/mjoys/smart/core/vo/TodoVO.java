package com.mjoys.smart.core.vo;

import lombok.Data;

@Data
public class TodoVO {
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
     * 模型名称
     */
    private String modelName;

    /**
     * 模型ID
     */
    private Integer modelId;

    /**
     * AI质检状态
     */
    private Integer aiQcStatus;

    /**
     * 人工质检状态
     */
    private Integer crmQcStatus;
    /**
     * 待处理通话数
     */
    private Integer remainCallCount = 0;
    /**
     * 已处理通话数
     */
    private Integer qcedCallCount = 0;
    /**
     * 通话总数
     */
    private Integer callTotalCount = 0;
    /**
     * 审核进度
     */
    private Double qcRate = 0.0;
}
