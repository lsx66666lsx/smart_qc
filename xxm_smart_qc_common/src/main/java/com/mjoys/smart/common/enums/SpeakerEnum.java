package com.mjoys.smart.common.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum SpeakerEnum {
    SPEAKER_ROLE_ROBOT(0, "机器人"),
    SPEAKER_ROLE_CUSTOMER(1, "客户");
    private final Integer code;
    private final String label;
    SpeakerEnum(Integer code, String label) {
        this.code = code;
        this.label = label;
    }
    public static SpeakerEnum getEnumByKey(Integer key) {
        if (Objects.isNull(key)) {
            return null;
        }
        for (SpeakerEnum speaker : SpeakerEnum.values()) {
            if (speaker.getCode()== key) {
                return speaker;
            }
        }
        return null;
    }
}
