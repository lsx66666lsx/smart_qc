package com.mjoys.smart.core.dto;

import lombok.Data;

import java.util.List;
@Data
public class AiSmartQcMsg {
    private String content;
    private List<Long> taskDetailIdList;

    public AiSmartQcMsg(List<Long> taskDetailIdList, String content) {
        this.taskDetailIdList = taskDetailIdList;
        this.content = content;
    }
}
