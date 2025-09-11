package com.mjoys.smart.entity;


import lombok.Data;

import java.util.List;

/**
 * 质检结果包装类
 */
@Data
public class QualityCheckResult {
    private Integer taskId;
    private final Long taskDetailId;
    private final String recording;
    private final List<RuleCheckResult> results;
    private final String error;
    private final int retryCount;

    public QualityCheckResult(Integer taskId,Long taskDetailId, String recording, List<RuleCheckResult> results, String error, int retryCount) {
        this.taskId = taskId;
        this.taskDetailId = taskDetailId;
        this.recording = recording;
        this.results = results;
        this.error = error;
        this.retryCount = retryCount;
    }
    public QualityCheckResult(Long taskDetailId, String recording, List<RuleCheckResult> results, String error, int retryCount) {
        this.taskDetailId = taskDetailId;
        this.recording = recording;
        this.results = results;
        this.error = error;
        this.retryCount = retryCount;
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