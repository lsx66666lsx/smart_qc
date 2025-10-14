package com.mjoys.smart.entity;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 查询对话内容
 */
@Data
@Accessors(chain = true)
public class DialContentVo {
    private Integer dialId;
    private String content;
}