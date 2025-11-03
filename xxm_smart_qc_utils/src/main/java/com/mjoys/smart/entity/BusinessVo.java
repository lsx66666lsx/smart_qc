package com.mjoys.smart.entity;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class BusinessVo {
    private Integer id;
    private String BusinessName;
}