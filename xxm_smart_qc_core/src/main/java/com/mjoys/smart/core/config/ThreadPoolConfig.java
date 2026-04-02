package com.mjoys.smart.core.config;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.core.service.db.TaskDetailService;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import io.netty.util.concurrent.DefaultThreadFactory;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * 线程池配置
 */
@Configuration
@Slf4j
public class ThreadPoolConfig {
    // 线程池配置(后续从配置文件读取值)
    private static final int BATCH_SIZE = BusinessConstants.ThreadPoolConstants.BATCH_SIZE;

    @Resource
    private TaskManageService taskManageService;
    @Resource
    private TaskDetailService taskDetailService;

    @Resource
    private FieldMetadataFeignClient fieldMetadataFeignClient;

    // 存储所有创建的线程池引用
    private final List<ExecutorService> managedExecutors = new ArrayList<>();
    private final List<ScheduledExecutorService> managedScheduledExecutors = new ArrayList<>();


    /**
     * 质检任务使用的线程池
     * @return
     */
    @Bean
    public ExecutorService qcTaskThreadPool() {
        //对mq消息进行消费使用的线程池（同一时间处理的任务数量）
        ExecutorService qcTaskExecutor =new ThreadPoolExecutor(
                Runtime.getRuntime().availableProcessors() - 1, // 核心线程数
                Runtime.getRuntime().availableProcessors() - 1, // 最大线程数
                5, TimeUnit.SECONDS, // 空闲线程存活时间
                new LinkedBlockingQueue<>(100), // 阻塞队列大小
                new DefaultThreadFactory("qcTask-thread-"),
                new CustomRejectedHandler(taskManageService, taskDetailService,fieldMetadataFeignClient) // 拒绝策略
        );
        managedExecutors.add(qcTaskExecutor);
        return qcTaskExecutor;
    }


    /**
     * dify使用的线程池
     * @return
     */
    @Bean
    public ExecutorService difyThreadPool() {
        // 根据可用处理器核心数计算线程池大小，最多不超过BATCH_SIZE个线程
        // 通常设置为CPU核心数的2倍，以充分利用CPU资源并减少线程上下文切换开销
        ExecutorService difyExecutor = new ThreadPoolExecutor(
                Math.min(BATCH_SIZE, Runtime.getRuntime().availableProcessors() * 2), // 核心线程数
                Math.min(BATCH_SIZE, Runtime.getRuntime().availableProcessors() * 4), // 最大线程数
                5, TimeUnit.SECONDS, // 空闲线程存活时间
                new LinkedBlockingQueue<>(1024), // 阻塞队列大小
                new DefaultThreadFactory("dify-thread-"),
                new CustomRejectedHandler(taskManageService, taskDetailService,fieldMetadataFeignClient) // 拒绝策略
        );
        managedExecutors.add(difyExecutor);
        return difyExecutor;
    }

    /**
     * 录音分析使用的线程池
     * @return
     */
    @Bean
    public ExecutorService recordAnalyThreadPool() {
        //对mq消息进行消费使用的线程池（同一时间处理的任务数量）
        ExecutorService recordAnalyExecutor = new ThreadPoolExecutor(
                Runtime.getRuntime().availableProcessors()-1, // 核心线程数
                Runtime.getRuntime().availableProcessors()-1, // 最大线程数
                5, TimeUnit.SECONDS, // 空闲线程存活时间
                new LinkedBlockingQueue<>(100), // 阻塞队列大小
                new DefaultThreadFactory("recordAnalyTask-thread-"),
                new CustomRejectedHandler(taskManageService, taskDetailService,fieldMetadataFeignClient)
        );
        managedExecutors.add(recordAnalyExecutor);
        return recordAnalyExecutor;
    }

    /**
     * asr使用的线程池
     * @return
     */
    @Bean
    public ExecutorService asrThreadPool() {
        // 根据可用处理器核心数计算线程池大小，最多不超过BATCH_SIZE个线程
        // 通常设置为CPU核心数的2倍，以充分利用CPU资源并减少线程上下文切换开销
        ExecutorService asrExecutor = new ThreadPoolExecutor(
                Math.min(BATCH_SIZE, Runtime.getRuntime().availableProcessors() * 2), // 核心线程数
                Math.min(BATCH_SIZE, Runtime.getRuntime().availableProcessors() * 4), // 最大线程数
                5, TimeUnit.SECONDS, // 空闲线程存活时间
                new LinkedBlockingQueue<>(1024), // 阻塞队列大小
                new DefaultThreadFactory("asr-thread-"),
                new CustomRejectedHandler(taskManageService, taskDetailService,fieldMetadataFeignClient)
        );
        managedExecutors.add(asrExecutor);
        return asrExecutor;
    }

    //定时线程池
    @Bean
    public ScheduledExecutorService schedulerThreadPool() {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(
                Math.max(5, Runtime.getRuntime().availableProcessors())
        );
        managedScheduledExecutors.add(scheduler);
        return scheduler;
    }
    @Bean("qcHandleTaskExecutor")
    public Executor qcHandleTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("qc-HandleTask-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
    /**
     * 关闭线程池
     */
    @PreDestroy
    public void shutdownAllThreadPools() {
        log.info("开始关闭所有线程池...");
        // 关闭普通线程池
        for (ExecutorService executor : managedExecutors) {
            executor.shutdown();
        }
        // 关闭调度线程池
        for (ScheduledExecutorService scheduler : managedScheduledExecutors) {
            scheduler.shutdown();
        }
        // 等待终止
        try {
            for (ExecutorService executor : managedExecutors) {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            }

            for (ScheduledExecutorService scheduler : managedScheduledExecutors) {
                if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            }
        } catch (InterruptedException e) {
            // 强制关闭所有线程池
            managedExecutors.forEach(ExecutorService::shutdownNow);
            managedScheduledExecutors.forEach(ScheduledExecutorService::shutdownNow);
            Thread.currentThread().interrupt();
        }
        log.info("所有线程池已关闭");
    }
}
