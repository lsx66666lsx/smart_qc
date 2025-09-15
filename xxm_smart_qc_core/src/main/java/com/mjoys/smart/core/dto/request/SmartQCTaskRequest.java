package com.mjoys.smart.core.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mjoys.smart.core.dto.TaskDTO;
import com.mjoys.smart.entity.ConditionGroup;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class SmartQCTaskRequest {

    private TaskDTO taskDTO;
    @JsonProperty("conditionGroups")
    private List<ConditionGroup> conditionGroups;
    @JsonProperty("filePathList")
    private List<String> filePathList;
}