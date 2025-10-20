package com.mjoys.smart.core.config;

import io.netty.util.concurrent.DefaultThreadFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.*;

/**
 * 线程池配置
 */
@Configuration
@Slf4j
public class ThreadPoolConfig {
    // 线程池配置
    private static final int BATCH_SIZE = 20; // dify每批处理数量（核心参数）


    /**
     * 质检任务使用的线程池
     * @return
     */
    @Bean
    public ExecutorService qcTaskThreadPool() {
        //对mq消息进行消费使用的线程池（同一时间处理的任务数量）
        ExecutorService executor1 =new ThreadPoolExecutor(
                Runtime.getRuntime().availableProcessors() - 1, // 核心线程数
                Runtime.getRuntime().availableProcessors() - 1, // 最大线程数
                5, TimeUnit.SECONDS, // 空闲线程存活时间
                new LinkedBlockingQueue<>(100), // 阻塞队列大小
                new DefaultThreadFactory("qcTask-thread-"),
                new CustomRejectedHandler() // 拒绝策略
        );
        return executor1;
    }
//    @Bean
//    public ExecutorService qcTaskThreadPool1() {
//        //对mq消息进行消费使用的线程池（同一时间处理的任务数量）
//        ExecutorService executor1 = new ThreadPoolExecutor(
//                1, // 核心线程数
//                1, // 最大线程数
//                5, TimeUnit.SECONDS, // 空闲线程存活时间
//                new LinkedBlockingQueue<>(1) , // 阻塞队列大小
//                new DefaultThreadFactory("qcTask-thread-"),
//                new CustomRejectedHandler() // 拒绝策略
//        );
//        return executor1;
//    }
    /**
     * dify使用的线程池
     * @return
     */
    @Bean
    public ExecutorService difyThreadPool() {
        // 根据可用处理器核心数计算线程池大小，最多不超过BATCH_SIZE个线程
        // 通常设置为CPU核心数的2倍，以充分利用CPU资源并减少线程上下文切换开销
        ExecutorService executor2 = new ThreadPoolExecutor(
                Math.min(BATCH_SIZE, Runtime.getRuntime().availableProcessors() * 2), // 核心线程数
                Math.min(BATCH_SIZE, Runtime.getRuntime().availableProcessors() * 4), // 最大线程数
                5, TimeUnit.SECONDS, // 空闲线程存活时间
                new LinkedBlockingQueue<>(1024), // 阻塞队列大小
                new DefaultThreadFactory("dify-thread-"),
                new CustomRejectedHandler() // 拒绝策略
        );
        return executor2;
    }

    /**
     * 录音分析使用的线程池
     * @return
     */
    @Bean
    public ExecutorService recordAnalyThreadPool() {
        //对mq消息进行消费使用的线程池（同一时间处理的任务数量）
        ExecutorService executor1 = new ThreadPoolExecutor(
                Runtime.getRuntime().availableProcessors()-1, // 核心线程数
                Runtime.getRuntime().availableProcessors()-1, // 最大线程数
                5, TimeUnit.SECONDS, // 空闲线程存活时间
                new LinkedBlockingQueue<>(100), // 阻塞队列大小
                new DefaultThreadFactory("recordAnalyTask-thread-"),
                (r, executor) -> {
                    log.warn("Task rejected from recordAnalyExecutor1: {}", r.toString());
                    log.warn("录音分析任务线程池任务队列已满，任务被拒绝执行。当前活跃线程数：{}，队列大小：{}",
                            executor.getActiveCount(), executor.getQueue().size());
                } // 拒绝策略
        );
        return executor1;
    }

    /**
     * dify使用的线程池
     * @return
     */
    @Bean
    public ExecutorService asrThreadPool() {
        // 根据可用处理器核心数计算线程池大小，最多不超过BATCH_SIZE个线程
        // 通常设置为CPU核心数的2倍，以充分利用CPU资源并减少线程上下文切换开销
        ExecutorService executor2 = new ThreadPoolExecutor(
                Math.min(BATCH_SIZE, Runtime.getRuntime().availableProcessors() * 2), // 核心线程数
                Math.min(BATCH_SIZE, Runtime.getRuntime().availableProcessors() * 4), // 最大线程数
                5, TimeUnit.SECONDS, // 空闲线程存活时间
                new LinkedBlockingQueue<>(1024), // 阻塞队列大小
                new DefaultThreadFactory("asr-thread-"),
                (r, executor) -> {
                    log.warn("Task rejected from asrExecutor2: {}", r.toString());
                    log.warn("asr线程池任务队列已满，任务被拒绝执行。当前活跃线程数：{}，队列大小：{}",
                            executor.getActiveCount(), executor.getQueue().size());
                } // 拒绝策略
        );
        return executor2;
    }

    //定时线程池
    @Bean
    public ScheduledExecutorService schedulerThreadPool() {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(
                Math.max(5, Runtime.getRuntime().availableProcessors())
        );
        return scheduler;
    }

}
