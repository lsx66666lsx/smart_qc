package com.mjoys.smart.core.config;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.core.service.db.TaskDetailService;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import io.netty.util.concurrent.DefaultThreadFactory;
import jakarta.annotation.Resource;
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
    private static final int BATCH_SIZE = BusinessConstants.ThreadPoolConstants.BATCH_SIZE;

    @Resource
    private TaskManageService taskManageService;
    @Resource
    private TaskDetailService taskDetailService;

    @Resource
    private FieldMetadataFeignClient fieldMetadataFeignClient;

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
                new CustomRejectedHandler(taskManageService, taskDetailService,fieldMetadataFeignClient) // 拒绝策略
        );
        return executor1;
    }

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
                new CustomRejectedHandler(taskManageService, taskDetailService,fieldMetadataFeignClient) // 拒绝策略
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
                new CustomRejectedHandler(taskManageService, taskDetailService,fieldMetadataFeignClient)
        );
        return executor1;
    }

    /**
     * asr使用的线程池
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
                new CustomRejectedHandler(taskManageService, taskDetailService,fieldMetadataFeignClient)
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
