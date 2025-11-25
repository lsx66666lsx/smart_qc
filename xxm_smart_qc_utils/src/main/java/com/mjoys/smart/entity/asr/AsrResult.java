package com.mjoys.smart.entity.asr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AsrResult {
    @JsonProperty("wav_name")
    public String wav_name;

    @JsonProperty("mode")
    public String mode;

    @JsonProperty("is_final")
    public Boolean is_final;

    @JsonProperty("stamp_sents")
    public List<Sentence> stamp_sents;

    @JsonProperty("stamp_sents_channel_two")
    public List<Sentence> stamp_sents_channel_two;
}