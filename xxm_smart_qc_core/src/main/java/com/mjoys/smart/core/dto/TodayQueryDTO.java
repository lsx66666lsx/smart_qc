package com.mjoys.smart.core.dto;

import com.mjoys.smart.common.constants.PageInfo;
import lombok.Data;

@Data
public class TodayQueryDTO extends PageInfo {
    //0-人机协呼，1-人工外呼（包括手动上传）
    private Integer qcObject;
}
