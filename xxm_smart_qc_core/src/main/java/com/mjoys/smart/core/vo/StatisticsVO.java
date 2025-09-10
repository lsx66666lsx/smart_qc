package com.mjoys.smart.core.vo;

import lombok.Data;

@Data
public class StatisticsVO {
    /**
     * 我的质检任务数量
     */
    private Integer myQcTaskCount;
    /**
     * AI质检任务数量
     */
    private Integer aiQcTaskCount;
    /**
     * 人工质检任务数量
     */
    private Integer manualQcTaskCount;
    /**
     * 今日已质检通话
     */
    private Integer todayQcedCallCount;
    /**
     * 剩余待质检通话
     */
    private Integer remainQcCallCount;
    /**
     * 质检完成率
     */
    private Double qcCompletionRate;
}
