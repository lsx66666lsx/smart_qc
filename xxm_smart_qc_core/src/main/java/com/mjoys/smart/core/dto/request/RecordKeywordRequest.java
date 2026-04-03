package com.mjoys.smart.core.dto.request;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class RecordKeywordRequest {
    //质检任务id
    private Integer taskId;
    //质检任务详情id
    private Long taskDetailId;
    //外呼id
    private Integer dialId;
    //对应的录音文本
    private String content;
    //质检对象(0-人机协同录音,1-人工外呼录音,2-手动上传录音)
    private Integer qcObject;
}
