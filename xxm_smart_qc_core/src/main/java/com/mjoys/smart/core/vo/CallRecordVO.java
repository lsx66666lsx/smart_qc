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
     * 创建时间
     */
    private String createTime; // 若需日期类型可改为LocalDateTime，需配合格式化注解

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
