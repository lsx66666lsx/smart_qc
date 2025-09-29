package com.mjoys.smart.entity;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class DialContentVo {
    private Integer dialId;
    private String content;
}