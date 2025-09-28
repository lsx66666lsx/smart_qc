package com.mjoys.smart.core.dto.Msg;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AiSmartDialQcMsg {
    //追加数据影响的任务id集合
    private List<Integer> aiQcTaskIdAndQCStatus;

    private Integer dialId;
    private String content;
    //key 为任务id value为详情id
    private Map<Integer, Long> map;

    public AiSmartDialQcMsg() {
    }
    public AiSmartDialQcMsg(Integer dialId, Map<Integer, Long> map, String content, List<Integer> aiQcTaskIdAndQCStatus) {
        this.dialId = dialId;
        this.map = map;
        this.content = content;
        this.aiQcTaskIdAndQCStatus = aiQcTaskIdAndQCStatus;
    }
    public AiSmartDialQcMsg(Integer dialId, Map<Integer, Long> map, List<Integer> aiQcTaskIdAndQCStatus) {
        this.dialId = dialId;
        this.map = map;
        this.aiQcTaskIdAndQCStatus = aiQcTaskIdAndQCStatus;
    }

}
