package com.mjoys.smart.core.vo;

import lombok.Data;

@Data
public class TaskQueryVO extends TaskVO{
    private String modelName;
    private Integer qcedCount;
    private Integer totalCount;
    private Integer manualStatus;
    private Double qcPercent;
}
