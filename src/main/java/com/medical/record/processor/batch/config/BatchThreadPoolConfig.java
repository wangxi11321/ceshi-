package com.medical.record.processor.batch.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PreDestroy;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 批处理线程池配置类
 * 负责创建、配置和管理批处理使用的线程池
 */
@Component
public class BatchThreadPoolConfig {

    private static final Logger logger = LoggerFactory.getLogger(BatchThreadPoolConfig.class);

    // 默认线程池配置
    private static final int DEFAULT_CORE_POOL_SIZE = Runtime.getRuntime().availableProcessors();
    private static final int DEFAULT_MAX_POOL_SIZE = DEFAULT_CORE_POOL_SIZE * 2;
    private static final int DEFAULT_QUEUE_CAPACITY = 2000;
    private static final long DEFAULT_KEEP_ALIVE_TIME = 60L;

    // 可配置的线程池参数
    @Value("${batch.thread.corePoolSize}")
    private int corePoolSize = DEFAULT_CORE_POOL_SIZE;
    
    @Value("${batch.thread.maxPoolSize}")
    private int maxPoolSize = DEFAULT_MAX_POOL_SIZE;
    
    @Value("${batch.thread.queueCapacity}")
    private int queueCapacity = DEFAULT_QUEUE_CAPACITY;
    
    @Value("${batch.thread.keepAliveTime}")
    private long keepAliveTime = DEFAULT_KEEP_ALIVE_TIME;

    // 线程池实例
    private ThreadPoolExecutor executorService;

    /**
     * 初始化线程池
     * 
     * @return 配置好的线程池实例
     */
    public synchronized ThreadPoolExecutor initializeThreadPool() {
        if (executorService == null || executorService.isShutdown()) {
            // 创建自定义线程工厂，支持线程命名
            ThreadFactory threadFactory = new ThreadFactory() {
                private final AtomicInteger threadNumber = new AtomicInteger(1);
                
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "BatchProcessing-" + threadNumber.getAndIncrement());
                    t.setDaemon(false);
                    t.setPriority(Thread.NORM_PRIORITY);
                    return t;
                }
            };
            
            // 创建拒绝策略
            RejectedExecutionHandler rejectedHandler = (r, executor) -> {
                logger.warn("批处理任务被拒绝，当前活跃线程: {}, 队列大小: {}", 
                    executor.getActiveCount(), executor.getQueue().size());
                // 使用调用线程执行策略作为备选
                new ThreadPoolExecutor.CallerRunsPolicy().rejectedExecution(r, executor);
            };
            
            executorService = new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                keepAliveTime,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(queueCapacity),
                threadFactory,
                rejectedHandler
            );
            
            logger.info("批处理线程池初始化完成 - 核心线程数: {}, 最大线程数: {}, 队列容量: {}", 
                corePoolSize, maxPoolSize, queueCapacity);
        }
        
        return executorService;
    }

    /**
     * 获取线程池实例
     * 如果线程池未初始化，会自动初始化
     * 
     * @return 线程池实例
     */
    public ThreadPoolExecutor getExecutorService() {
        if (executorService == null || executorService.isShutdown()) {
            return initializeThreadPool();
        }
        return executorService;
    }

    /**
     * 获取线程池核心线程数配置
     * 
     * @return 核心线程数
     */
    public int getCorePoolSize() {
        return corePoolSize;
    }

    /**
     * 获取线程池最大线程数配置
     * 
     * @return 最大线程数
     */
    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    /**
     * 关闭线程池资源
     */
    @PreDestroy
    public void shutdown() {
        logger.info("开始关闭批处理线程池...");
        
        if (executorService != null && !executorService.isShutdown()) {
            logger.info("正在关闭批处理线程池...");
            
            // 停止接受新任务
            executorService.shutdown();
            
            try {
                // 等待现有任务完成
                if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                    logger.warn("线程池未能在指定时间内关闭，强制关闭...");
                    
                    // 取消正在执行的任务
                    List<Runnable> pendingTasks = executorService.shutdownNow();
                    logger.warn("强制关闭，取消 {} 个待执行任务", pendingTasks.size());
                    
                    // 再次等待
                    if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                        logger.error("线程池无法完全关闭");
                    }
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
                logger.error("线程池关闭过程被中断", e);
            }
            
            logger.info("批处理线程池已关闭");
        }
        
        logger.info("批处理线程池配置类已关闭");
    }
}