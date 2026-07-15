package com.medical.record.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 任务统计服务类
 * 负责处理过程中的统计信息收集和记录
 */
@Service
public class TaskStatisticsService {

    private static final Logger logger = LoggerFactory.getLogger(TaskStatisticsService.class);

    // 使用原子计数器保证线程安全
    private final AtomicInteger totalRecords = new AtomicInteger(0);
    private final AtomicInteger successfulRecords = new AtomicInteger(0);
    private final AtomicInteger failedRecords = new AtomicInteger(0);
    private final AtomicInteger skippedRecords = new AtomicInteger(0);

    /**
     * 重置所有计数器
     */
    public void resetCounters() {
        totalRecords.set(0);
        successfulRecords.set(0);
        failedRecords.set(0);
        skippedRecords.set(0);
    }

    /**
     * 设置总记录数
     *
     * @param count 总记录数
     */
    public void setTotalRecords(int count) {
        totalRecords.set(count);
    }

    /**
     * 增加总记录数
     *
     * @param count 增加的数量
     */
    public void addTotalRecords(int count) {
        totalRecords.addAndGet(count);
    }

    /**
     * 增加成功记录数
     *
     * @param count 增加的数量，默认为1
     */
    public void incrementSuccessfulRecords(int count) {
        successfulRecords.addAndGet(count);
    }

    /**
     * 增加成功记录数（默认增加1）
     */
    public void incrementSuccessfulRecords() {
        successfulRecords.incrementAndGet();
    }

    /**
     * 增加失败记录数
     *
     * @param count 增加的数量，默认为1
     */
    public void incrementFailedRecords(int count) {
        failedRecords.addAndGet(count);
    }

    /**
     * 增加失败记录数（默认增加1）
     */
    public void incrementFailedRecords() {
        failedRecords.incrementAndGet();
    }

    /**
     * 增加跳过记录数
     *
     * @param count 增加的数量，默认为1
     */
    public void incrementSkippedRecords(int count) {
        skippedRecords.addAndGet(count);
    }

    /**
     * 增加跳过记录数（默认增加1）
     */
    public void incrementSkippedRecords() {
        skippedRecords.incrementAndGet();
    }

    /**
     * 获取总记录数
     *
     * @return 总记录数
     */
    public int getTotalRecords() {
        return totalRecords.get();
    }

    /**
     * 获取成功记录数
     *
     * @return 成功记录数
     */
    public int getSuccessfulRecords() {
        return successfulRecords.get();
    }

    /**
     * 获取失败记录数
     *
     * @return 失败记录数
     */
    public int getFailedRecords() {
        return failedRecords.get();
    }

    /**
     * 获取跳过记录数
     *
     * @return 跳过记录数
     */
    public int getSkippedRecords() {
        return skippedRecords.get();
    }

    /**
     * 计算成功率
     *
     * @return 成功率（百分比）
     */
    public double getSuccessRate() {
        int total = totalRecords.get();
        if (total == 0) {
            return 0.0;
        }
        return (successfulRecords.get() * 100.0 / total);
    }

    /**
     * 记录处理结果统计
     */
    public void logProcessingStatistics() {
        int total = totalRecords.get();
        int successful = successfulRecords.get();
        int failed = failedRecords.get();
        int skipped = skippedRecords.get();

        logger.info("处理结果统计 - 总数: {}, 成功: {}, 失败: {}, 跳过: {}, 成功率: {}%",
                total, successful, failed, skipped, getSuccessRate());
    }
}
