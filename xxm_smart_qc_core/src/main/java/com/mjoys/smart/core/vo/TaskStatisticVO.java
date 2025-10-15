package com.mjoys.smart.core.vo;

import lombok.Data;

@Data
public class TaskStatisticVO extends TaskVO{
    /**
     * AI已质检数量
     */
    private int aiCheckedCount;
    /**
     * AI质检进度
     */
    private double aiQcRate;
    /**
     * 人工已质检数量
     */
    private int manualCheckedCount;
    /**
     * 人工质检进度
     */
    private double manualQcRate;
    /**
     * 任务对应详情总数
     */
    private int total;

    /**
     * 模型名称
     */
    private String modelName;

    /**
     * 审核员
     */
    private String userName;
}
