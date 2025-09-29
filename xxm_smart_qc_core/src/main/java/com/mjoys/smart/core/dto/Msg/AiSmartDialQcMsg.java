package com.mjoys.smart.core.dto.Msg;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AiSmartDialQcMsg {

    private Integer dialId;
    private String content;
    //key 为任务id value为详情id
    private Map<Integer, Long> map;

    private String apiKey;
    public AiSmartDialQcMsg() {
    }
    public AiSmartDialQcMsg(Integer dialId, Map<Integer, Long> map, String content) {
        this.dialId = dialId;
        this.map = map;
        this.content = content;
    }
    public AiSmartDialQcMsg(Integer dialId, Map<Integer, Long> map) {
        this.dialId = dialId;
        this.map = map;
    }

}
