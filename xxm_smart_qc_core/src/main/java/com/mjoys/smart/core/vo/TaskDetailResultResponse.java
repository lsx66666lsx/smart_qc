package com.mjoys.smart.core.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class TaskDetailResultResponse {
    /**
     * 质检结果列表
     */
    public List<TaskDetailResultVO> taskDetailResultVOList;
    /**
     * 质检总结
     */
    public String summary;
}
