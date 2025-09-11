package com.mjoys.smart.core.dto;

import lombok.Data;

import java.util.Map;

@Data
public class AiSmartQcMsg {
    private Integer dialId;
    private String content;
    //key 为任务id value为详情id
    private Map<Integer, Long> map;

    public AiSmartQcMsg(Integer dialId, Map<Integer, Long> map, String content) {
        this.dialId = dialId;
        this.map = map;
        this.content = content;
    }
}
