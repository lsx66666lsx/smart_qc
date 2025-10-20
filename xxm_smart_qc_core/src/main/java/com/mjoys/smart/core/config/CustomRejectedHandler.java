package com.mjoys.smart.core.config;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
@Slf4j
public class CustomRejectedHandler implements RejectedExecutionHandler {
    @Override
    public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
        // 1. 记录日志
        log.warn("Task rejected from executor1: {}", r.toString());
        log.warn("线程池任务队列已满，任务被拒绝执行。当前活跃线程数：{}，队列大小：{},线程池{}",
                executor.getActiveCount(), executor.getQueue().size(),executor.getThreadFactory());
    }
}