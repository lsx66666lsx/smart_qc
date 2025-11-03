package com.mjoys.smart.common.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

@Getter
public enum SpeakerEnum {
    SPEAKER_ROLE_ROBOT("0", "机器人"),
    SPEAKER_ROLE_CUSTOMER("1", "客户");
    private final String code;
    private final String label;
    SpeakerEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }
    public static SpeakerEnum getEnumByKey(String key) {
        if (StringUtils.isBlank( key)) {
            return null;
        }
        for (SpeakerEnum speaker : SpeakerEnum.values()) {
            if (StringUtils.equals( key, speaker.getCode())) {
                return speaker;
            }
        }
        return null;
    }
}
