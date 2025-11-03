package com.mjoys.smart.core.dto;

import com.mjoys.smart.common.constants.PageInfo;
import lombok.Data;

import java.util.List;

@Data
public class WorkbenchQueryDTO extends PageInfo {
    //任务ID
    private Integer taskId;
    //任务名称
    private String taskName;
    //任务分类0-待办（未开始、进行中） 1-全部（未开始、进行中、已暂停、已完成）
    private Integer taskType;
}
