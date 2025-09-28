package com.mjoys.smart.core.dto.request;

import com.mjoys.smart.entity.DialContentVo;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class DialBatchQualityCheckRequest {
    private Integer taskId;
    private Long taskDetailId;
    private String apiKey;
    private DialContentVo dialContentVo;
}
