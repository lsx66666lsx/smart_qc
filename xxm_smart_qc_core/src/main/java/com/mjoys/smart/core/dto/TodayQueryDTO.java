package com.mjoys.smart.core.dto;

import com.mjoys.smart.common.constants.PageInfo;
import lombok.Data;

@Data
public class TodayQueryDTO extends PageInfo {
    private Integer qcType;
}
