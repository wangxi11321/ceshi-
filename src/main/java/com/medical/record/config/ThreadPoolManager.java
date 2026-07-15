package com.medical.record.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import jakarta.annotation.PreDestroy;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 线程池管理器
 * 负责创建和管理系统中使用的各种线程池
 */
@Component
public class ThreadPoolManager {
    private static final Logger logger = LoggerFactory.getLogger(ThreadPoolManager.class);

    // 主任务线程池 - 用于执行顶层任务
    private ExecutorService mainTaskExecutor;

    // 批次处理线程池 - 用于执行实际的批次处理任务
    private ExecutorService batchTaskExecutor;

    /**
     * 初始化线程池
     */
    public void initializeExecutors() {
        initializeMainTaskExecutor();
        initializeBatchTaskExecutor();
        logger.info("线程池初始化完成 - 主任务线程池: {}, 批次处理线程池: {}",
                mainTaskExecutor, batchTaskExecutor);
    }

    /**
     * 初始化主任务线程池
     * 配置较小的线程池，只用于执行顶层任务
     */
    private void initializeMainTaskExecutor() {
        int corePoolSize = 1;
        int maximumPoolSize = 2;
        int queueCapacity = 20000;
        
        mainTaskExecutor = new ThreadPoolExecutor(
                corePoolSize,
                maximumPoolSize,
                60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(queueCapacity),
                r -> {
                    Thread thread = new Thread(r, "MedicalRecordMainTask-" + Thread.currentThread().getId());
                    thread.setDaemon(false);
                    return thread;
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
        
        logger.info("主任务线程池初始化完成 - 核心线程数: {}, 最大线程数: {}, 队列容量: {}",
                corePoolSize, maximumPoolSize, queueCapacity);
    }

    /**
     * 初始化批次处理线程池
     * 配置较大的线程池，用于并行处理批次任务
     */
    private void initializeBatchTaskExecutor() {
        //int availableProcessors = Runtime.getRuntime().availableProcessors();
        int corePoolSize = 3;
        int maximumPoolSize = 3;
        int queueCapacity = 10000;
        
        batchTaskExecutor = new ThreadPoolExecutor(
                corePoolSize,
                maximumPoolSize,
                60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(queueCapacity),
                r -> {
                    Thread thread = new Thread(r, "MedicalRecordBatchTask-" + Thread.currentThread().getId());
                    thread.setDaemon(false);
                    return thread;
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
        
        logger.info("批次处理线程池初始化完成 - 核心线程数: {}, 最大线程数: {}, 队列容量: {}",
                corePoolSize, maximumPoolSize, queueCapacity);
    }

    /**
     * 获取主任务线程池
     * @return 主任务线程池
     */
    public ExecutorService getMainTaskExecutor() {
        if (mainTaskExecutor == null) {
            initializeExecutors();
        }
        return mainTaskExecutor;
    }

    /**
     * 获取批次处理线程池
     * @return 批次处理线程池
     */
    public ExecutorService getBatchTaskExecutor() {
        if (batchTaskExecutor == null) {
            initializeExecutors();
        }
        return batchTaskExecutor;
    }

    /**
     * 获取主任务线程池状态信息
     * @return 线程池状态字符串
     */
    public String getMainTaskExecutorStatus() {
        if (mainTaskExecutor instanceof ThreadPoolExecutor) {
            ThreadPoolExecutor executor = (ThreadPoolExecutor) mainTaskExecutor;
            return String.format("主任务线程池状态 [核心线程数: %d, 最大线程数: %d, 当前线程数: %d, 活跃线程数: %d, 已完成任务数: %d, 队列大小: %d]",
                    executor.getCorePoolSize(), executor.getMaximumPoolSize(),
                    executor.getPoolSize(), executor.getActiveCount(),
                    executor.getCompletedTaskCount(), executor.getQueue().size());
        }
        return "主任务线程池状态未知";
    }

    /**
     * 获取批次处理线程池状态信息
     * @return 线程池状态字符串
     */
    public String getBatchTaskExecutorStatus() {
        if (batchTaskExecutor instanceof ThreadPoolExecutor) {
            ThreadPoolExecutor executor = (ThreadPoolExecutor) batchTaskExecutor;
            return String.format("批次处理线程池状态 [核心线程数: %d, 最大线程数: %d, 当前线程数: %d, 活跃线程数: %d, 已完成任务数: %d, 队列大小: %d]",
                    executor.getCorePoolSize(), executor.getMaximumPoolSize(),
                    executor.getPoolSize(), executor.getActiveCount(),
                    executor.getCompletedTaskCount(), executor.getQueue().size());
        }
        return "批次处理线程池状态未知";
    }

    /**
     * 关闭线程池
     */
    @PreDestroy
    public void shutdownExecutors() {
        shutdownMainTaskExecutor();
        shutdownBatchTaskExecutor();
    }

    /**
     * 关闭主任务线程池
     */
    private void shutdownMainTaskExecutor() {
        if (mainTaskExecutor != null && !mainTaskExecutor.isShutdown()) {
            logger.info("正在关闭主任务线程池...");
            logger.info(getMainTaskExecutorStatus());
            
            mainTaskExecutor.shutdown();
            try {
                // 等待30秒让任务完成
                if (!mainTaskExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                    logger.warn("主任务线程池未能在30秒内正常关闭，强制关闭");
                    mainTaskExecutor.shutdownNow();
                    // 再等待10秒
                    if (!mainTaskExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                        logger.error("主任务线程池强制关闭失败");
                    }
                } else {
                    logger.info("主任务线程池已成功关闭");
                }
            } catch (InterruptedException e) {
                logger.error("关闭主任务线程池时被中断", e);
                mainTaskExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * 关闭批次处理线程池
     */
    private void shutdownBatchTaskExecutor() {
        if (batchTaskExecutor != null && !batchTaskExecutor.isShutdown()) {
            logger.info("正在关闭批次处理线程池...");
            logger.info(getBatchTaskExecutorStatus());
            
            batchTaskExecutor.shutdown();
            try {
                // 等待30秒让任务完成
                if (!batchTaskExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                    logger.warn("批次处理线程池未能在30秒内正常关闭，强制关闭");
                    batchTaskExecutor.shutdownNow();
                    // 再等待10秒
                    if (!batchTaskExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                        logger.error("批次处理线程池强制关闭失败");
                    }
                } else {
                    logger.info("批次处理线程池已成功关闭");
                }
            } catch (InterruptedException e) {
                logger.error("关闭批次处理线程池时被中断", e);
                batchTaskExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}