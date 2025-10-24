package com.mjoys.smart.entity;


import lombok.Data;

import java.util.List;

/**
 * 质检结果包装类
 */
@Data
public class QualityCheckResponse {
    private Integer taskId;
    private final Long taskDetailId;
    private final String recording;
    private final List<RuleCheckResult> results;
    //质检总结
    private final String aiQcComment;
    private final String error;
    private final int retryCount;

    public QualityCheckResponse(Integer taskId, Long taskDetailId, String recording, List<RuleCheckResult> results, String qcComment, String error, int retryCount) {
        this.taskId = taskId;
        this.taskDetailId = taskDetailId;
        this.recording = recording;
        this.results = results;
        this.error = error;
        this.retryCount = retryCount;
        this.aiQcComment = qcComment;
    }


    public boolean isSuccess() {
        return error == null;
    }

    @Override
    public String toString() {
        if (error != null) {
            return String.format("TaskID: %d, Error: %s, Retries: %d", taskDetailId, error, retryCount);
        }
        return String.format("TaskID: %d, Results: %s, Retries: %d", taskDetailId, results, retryCount);
    }
}