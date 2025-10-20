package com.mjoys.smart.core.config;

import lombok.Data;

import java.util.List;
@Data
public class ContextAwareRunnable implements Runnable {
    private final Runnable task;
    private final List<Integer> taskIds; // 任务 ID
    private final Long taskDetail; // 批次信息

    public ContextAwareRunnable(Runnable task, List<Integer> taskIds, Long taskDetails) {
        this.task = task;
        this.taskIds = taskIds;
        this.taskDetail = taskDetails;
    }

    @Override
    public void run() {
        task.run();
    }
}