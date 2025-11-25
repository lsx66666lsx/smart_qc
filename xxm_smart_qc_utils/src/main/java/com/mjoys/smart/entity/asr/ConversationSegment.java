package com.mjoys.smart.entity.asr;

import lombok.Data;

@Data
public class ConversationSegment {
    public String channel;
    public long start;
    public long end;
    public String text;
    public String segmentType;
}