package com.mjoys.smart.entity.asr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Sentence {
    @JsonProperty("start")
    public long start;

    @JsonProperty("end")
    public long end;

    @JsonProperty("text_seg")
    public String text_seg;

    @JsonProperty("punc")
    public String punc;

    // ts_list: [[start_ms, end_ms], ...]
    @JsonProperty("ts_list")
    public List<long[]> ts_list;
}