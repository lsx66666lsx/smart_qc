package com.mjoys.smart.core.vo;

import lombok.Data;

@Data
public class StatisticsVO {
    /**
     * 我的质检任务数量
     */
    private Integer myQcTaskCount = 0;
    /**
     * AI质检任务数量
     */
    private Integer aiQcTaskCount = 0;
    /**
     * 人工质检任务数量
     */
    private Integer manualQcTaskCount = 0;
    /**
     * 今日已质检通话
     */
    private Integer todayQcedCallCount = 0;
    /**
     * 当前已质检总数
     */
    private Integer qcedCallCount = 0;
    /**
     * 剩余待质检总数
     */
    private Integer remainQcCallCount = 0;
    /**
     * 质检完成率
     */
    private Double qcCompletionRate = 0.0;

    /**
     * 质检对象
     */
    private Integer qcObject;

    /**
     * 模型ID
     */
    private Integer modelId;
    /**
     * 模型名称
     */
    private String modelName;
}
