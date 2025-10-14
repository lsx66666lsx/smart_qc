package com.mjoys.smart.entity;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 表达式中某条件组中的某个条件
 */
@Data
@Accessors(chain = true)
public class Condition {
    //优先级
    private Integer priority;
    //字段英文名称
    private String fieldCode;
    //字段中文名称
    private String fieldLabel;
    //字段类型
    private String fieldType;
    //操作符
    private String operator;
    //字段值
    private String value;
    //字段值名称
    private String valueName;
}