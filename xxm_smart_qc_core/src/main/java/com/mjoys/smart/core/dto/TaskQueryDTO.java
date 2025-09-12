package com.mjoys.smart.core.dto;

import lombok.Data;

@Data
public class TaskQueryDTO extends TaskDTO{
    private String modelName;
    private Integer manualStatus;
}
