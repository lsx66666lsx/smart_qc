package com.mjoys.smart.core.dto;

import com.mjoys.smart.common.constants.PageInfo;
import lombok.Data;

import java.util.List;

@Data
public class WorkbenchQueryDTO extends PageInfo {
    private String taskName;
    private List<Integer> taskType;
}
