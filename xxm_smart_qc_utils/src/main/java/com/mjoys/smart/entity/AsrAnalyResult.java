package com.mjoys.smart.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * ASR录音分析的结果映射实体类
 */
@Data
@Getter
@Setter
public class AsrAnalyResult {
    @JsonProperty("start")
    private  Integer start;
    @JsonProperty("end")
    private  Integer end;
    @JsonProperty("punc")
    private  String punc;
    @JsonProperty("text_seg")
    private  String text_seg;
    @JsonProperty("ts_list")
    private List<List<Integer>> ts_list;
}
