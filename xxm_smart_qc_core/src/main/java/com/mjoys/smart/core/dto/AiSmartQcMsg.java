package com.mjoys.smart.core.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AiSmartQcMsg {
    private List<Integer> aiQcTaskIdAndQCStatus;

    private Integer dialId;
    private String content;
    //key 为任务id value为详情id
    private Map<Integer, Long> map;

    public AiSmartQcMsg() {
    }
    public AiSmartQcMsg(Integer dialId, Map<Integer, Long> map, String content,List<Integer> aiQcTaskIdAndQCStatus) {
        this.dialId = dialId;
        this.map = map;
        this.content = content;
        this.aiQcTaskIdAndQCStatus = aiQcTaskIdAndQCStatus;
    }
}
