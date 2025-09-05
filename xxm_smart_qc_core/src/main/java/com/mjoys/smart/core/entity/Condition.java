package com.mjoys.smart.core.entity;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class Condition {
    private Integer priority;
    private String field_code;
    private String field_label;
    private String fieldType;
    private String operator;
    private String value;
}