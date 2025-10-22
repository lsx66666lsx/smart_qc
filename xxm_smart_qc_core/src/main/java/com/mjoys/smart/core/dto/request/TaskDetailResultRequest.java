package com.mjoys.smart.core.dto.request;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mjoys.smart.core.dto.TaskDetailResultDTO;
import lombok.Data;
import java.util.List;

@Data
public class TaskDetailResultRequest {
    /**
     * 质检结果列表
     */
    @JsonProperty("taskDetailResultDTOList")
    private List<TaskDetailResultDTO> taskDetailResultDTOList;
    /**
     * 质检总结
     */
    private String qcComment;
    /**
     * 详情id
     */
    private Long taskDetailId;
}
