package com.mjoys.smart.core.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mjoys.smart.core.dto.TaskDetailDTO;
import com.mjoys.smart.core.dto.TaskDetailResultDTO;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import lombok.Data;

import java.util.List;

@Data
public class TaskDetailResultRequest {
    @JsonProperty("taskDetailResultDTOList")
    private List<TaskDetailResultDTO> taskDetailResultDTOList;
    private String qcComment;
}
