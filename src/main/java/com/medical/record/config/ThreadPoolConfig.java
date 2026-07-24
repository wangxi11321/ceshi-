package com.medical.record.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池配置类
 * 用于配置系统中使用的线程池
 * 
 * @author medical-record-system
 * @version 1.0
 */
@Configuration
@EnableAsync
public class ThreadPoolConfig {
    
    private static final Logger log = LoggerFactory.getLogger(ThreadPoolConfig.class);
    
    /**
     * 配置用于病例编码处理的线程池
     * 
     * @return 线程池执行器
     */
    @Bean("caseCodingTaskExecutor")
    public Executor caseCodingTaskExecutor() {
        log.info("开始创建病例编码处理线程池");
        
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 核心线程数：CPU核心数
        //int corePoolSize = Runtime.getRuntime().availableProcessors();
        int corePoolSize =5;
                executor.setCorePoolSize(corePoolSize);
        
        // 最大线程数：CPU核心数的2倍 corePoolSize * 2;
        int maxPoolSize =5;
        executor.setMaxPoolSize(maxPoolSize);
        
        // 队列容
        executor.setQueueCapacity(5000);
        
        // 线程空闲时间：60秒
        executor.setKeepAliveSeconds(60);
        
        // 线程名前缀
        executor.setThreadNamePrefix("case-coding-");
        
        // 拒绝策略：由调用线程执行该任务
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        // 等待所有任务结束后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        // 等待时间
        executor.setAwaitTerminationSeconds(60);
        
        executor.initialize();
        
        log.info("病例编码处理线程池创建完成，核心线程数：{}，最大线程数：{}", corePoolSize, maxPoolSize);
        
        return executor;
    }
}