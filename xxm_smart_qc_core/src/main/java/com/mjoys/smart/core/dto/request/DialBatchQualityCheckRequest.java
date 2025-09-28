package com.mjoys.smart.core.dto.request;

import com.mjoys.smart.entity.DialContentVo;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class DialBatchQualityCheckRequest {
    //追加数据影响的任务id集合
    private List<Integer> aiQcTaskIdAndQCStatus;
    //质检任务id
    private Integer taskId;
    //质检任务详情id
    private Long taskDetailId;
    //AI质检模型的APIKEY
    private String apiKey;
    //话单id和对应的录音文本
    private DialContentVo dialContentVo;
}
