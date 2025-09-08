package com.mjoys.smart.feign.entity;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class CompanyBusinessSmartVo {
    //场景ID
    private Integer id;
    //场景名称
    private String businessName;
}