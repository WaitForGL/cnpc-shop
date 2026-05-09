package com.cnpc.shop.purchaseorder.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * 线程池配置
 */
@Configuration
public class ThreadPoolConfig {
    @Bean("customThreadPool")
    public Executor customThreadPool() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 设置核心线程数，根据实际业务场景和服务器资源合理设置
        executor.setCorePoolSize(10);
        // 设置最大线程数，可适当大于核心线程数，以应对任务突发高峰
        executor.setMaxPoolSize(20);
        // 设置队列容量，用于存放等待执行的任务
        executor.setQueueCapacity(50);
        // 设置线程空闲时间，超过该时间空闲线程将被回收
        executor.setKeepAliveSeconds(60);
        // 设置线程名称前缀，方便在日志等场景中识别线程来源
        executor.setThreadNamePrefix("custom-thread-");
        // 设置线程不是守护线程
        executor.setDaemon(Boolean.FALSE);
        // 初始化线程池
        executor.initialize();
        return executor;
    }

    //订单统计专用
    @Bean("orderStatisticsExecutor")
    public Executor orderStatisticsExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 设置核心线程数，根据实际业务场景和服务器资源合理设置
        executor.setCorePoolSize(10);
        // 设置最大线程数，可适当大于核心线程数，以应对任务突发高峰
        executor.setMaxPoolSize(20);
        // 设置队列容量，用于存放等待执行的任务
        executor.setQueueCapacity(50);
        // 设置线程空闲时间，超过该时间空闲线程将被回收
        executor.setKeepAliveSeconds(60);
        // 设置线程名称前缀，方便在日志等场景中识别线程来源
        executor.setThreadNamePrefix("order-stat-");
        // 设置线程不是守护线程
        executor.setDaemon(Boolean.FALSE);
        // 初始化线程池
        executor.initialize();
        return executor;
    }
}
