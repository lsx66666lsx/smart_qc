package com.mjoys.smart.entity.asr;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
@Data
public  class MergedSegment {
    public Long start;
    public Long end;
    public List<String> textSegments = new ArrayList<>();
    public List<String> puncs = new ArrayList<>();
    public List<long[]> tsList = new ArrayList<>();
}