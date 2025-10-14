package com.mjoys.smart.entity;

import lombok.Data;

/**
 * ASR录音结果拼接后进行响应信息
 */
@Data
public class AsrRecordAnalyResponse {
    private Integer id;
    private Integer taskId;
    private final Long taskDetailId;
    private final String filePath;
    private final String recording;
    private final String error;
    private final int retryCount;

    public AsrRecordAnalyResponse(Integer id, Integer taskId, Long taskDetailId, String filePath, String recording, String error, int retryCount) {
        this.id=id;
        this.taskId=taskId;
        this.taskDetailId = taskDetailId;
        this.filePath = filePath;
        this.recording = recording;
        this.error = error;
        this.retryCount = retryCount;
    }
    public boolean isSuccess() {
        return error == null;
    }
}
