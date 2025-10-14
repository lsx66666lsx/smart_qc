package com.mjoys.smart.core.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class CallRecordVO {
    /**
     * 通话内容
     */
    private String callContent;

    /**
     * 通话时间（时间戳，毫秒级）
     */
    private Long callTime;

    /**
     * 是否为机器人
     */
    private Boolean robot;

    /**
     * 触发质检项
     */
    private String ruleCode;

    /**
     * 质检备注
     */
    private String comment;
}
