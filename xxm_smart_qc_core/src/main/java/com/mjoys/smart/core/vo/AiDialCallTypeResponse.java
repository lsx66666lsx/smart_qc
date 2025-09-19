package com.mjoys.smart.core.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class AiDialCallTypeResponse {
    private Integer id;
    private String name;
}
