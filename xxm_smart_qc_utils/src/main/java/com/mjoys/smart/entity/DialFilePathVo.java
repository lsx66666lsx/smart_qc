package com.mjoys.smart.entity;

import lombok.Data;

/**
 * 查询某外呼的录音文件地址
 */
@Data
public class DialFilePathVo {
    private Integer dialId;
    private String filePath;
}