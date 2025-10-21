package com.mjoys.smart.core.config;

import lombok.Data;

import java.util.List;
@Data
public class ContextAwareRunnable implements Runnable {
    private final Runnable task;
    // 任务 ID集合，当该数据存在时，需要将任务状态更新为已暂停（针对ASR录音分析，重试、新建质检任务、数据追加）
    private final List<Integer> taskIds;
    // 任务详情id，当该数据存储在时，需要将任务详情的状态更新为已失败
    private final Long taskDetail;

    public ContextAwareRunnable(Runnable task, List<Integer> taskIds, Long taskDetailId) {
        this.task = task;
        this.taskIds = taskIds;
        this.taskDetail = taskDetailId;
    }

    @Override
    public void run() {
        task.run();
    }
}