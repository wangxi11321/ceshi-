package com.medical.record.service.impl;

import com.medical.record.config.ScheduleConfig;
import com.medical.record.config.ThreadPoolManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 定时任务执行器类
 * 负责定时任务的主要执行流程，处理任务超时和异常
 */
@Service
public class ScheduledTaskExecutor {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTaskExecutor.class);

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHH:mm:ss");

    @Autowired
    private ScheduleConfig scheduleConfig;

    @Autowired
    private MedicalRecordProcessor medicalRecordProcessor;

    @Autowired
    private TaskStatisticsService statisticsService;

    @Autowired
    private ThreadPoolManager threadPoolManager;

    @Autowired
    private MedicalRecordValidator validator;

    /**
     * 执行医疗记录处理任务（指定日期范围）
     *
     * @param startTime 开始时间，格式为yyyyMMdd
     * @param endTime 结束时间，格式为yyyyMMdd
     */
    public void executeTask(String startTime, String endTime) {
        if (!scheduleConfig.isEnabled()) {
            logger.info("定时任务已禁用，跳过执行");
            return;
        }

        String taskStartTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        logger.info("开始执行医疗记录处理定时任务，时间: {}", taskStartTime);

        // 重置计数器
        statisticsService.resetCounters();

        // 确保线程池已初始化
        threadPoolManager.initializeExecutors();

        long startTime1 = System.currentTimeMillis();

        try {
            // 设置任务超时时间
            CompletableFuture<Void> taskFuture = CompletableFuture.runAsync(() -> {
                executeTaskByDateRange(startTime, endTime);
            }, threadPoolManager.getMainTaskExecutor());

            // 等待任务完成或超时
            taskFuture.get(scheduleConfig.getTimeoutMinutes(), TimeUnit.MINUTES);

            long endTime1 = System.currentTimeMillis();
            logger.info("医疗记录处理定时任务执行完成，耗时: {} 毫秒", endTime1 - startTime1);
            statisticsService.logProcessingStatistics();

        } catch (Exception e) {
            long endTime1 = System.currentTimeMillis();
            logger.error("医疗记录处理定时任务执行失败，耗时: {} 毫秒，错误信息: {}", endTime1 - startTime1, e.getMessage(), e);
        }
    }

    /**
     * 执行常规医疗记录处理任务（按配置的天数范围）
     */
    public void executeTask() {
        if (!scheduleConfig.isEnabled()) {
            logger.info("定时任务已禁用，跳过执行");
            return;
        }

        String taskStartTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        logger.info("开始执行医疗记录处理定时任务，时间: {}", taskStartTime);

        // 重置计数器
        statisticsService.resetCounters();

        // 确保线程池已初始化
        threadPoolManager.initializeExecutors();

        long startTime = System.currentTimeMillis();

        try {
            // 设置任务超时时间
            CompletableFuture<Void> taskFuture = CompletableFuture.runAsync(this::processMedicalRecords, threadPoolManager.getMainTaskExecutor());

            // 等待任务完成或超时
            taskFuture.get(scheduleConfig.getTimeoutMinutes(), TimeUnit.MINUTES);

            long endTime = System.currentTimeMillis();
            logger.info("医疗记录处理定时任务执行完成，耗时: {} 毫秒", endTime - startTime);
            statisticsService.logProcessingStatistics();

        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            logger.error("医疗记录处理定时任务执行失败，耗时: {} 毫秒，错误信息: {}", endTime - startTime, e.getMessage(), e);
        }
    }

    /**
     * 处理指定日期范围的医疗记录
     *
     * @param startTime 开始时间，格式为yyyyMMdd
     * @param endTime 结束时间，格式为yyyyMMdd
     */
    private void executeTaskByDateRange(String startTime, String endTime) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
            LocalDate start = LocalDate.parse(startTime, formatter);
            LocalDate end = LocalDate.parse(endTime, formatter);

            // 验证日期范围是否有效
            if (!validator.isValidDateRange(start, end)) {
                logger.error("无效的日期范围，startDate: {}, endDate: {}", start, end);
                return;
            }

            for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                LocalDateTime targetDate = date.atStartOfDay();
                LocalDateTime startDate = targetDate.withHour(0).withMinute(0).withSecond(0);
                LocalDateTime endDate = targetDate.withHour(23).withMinute(59).withSecond(59);

                // 转换为字符串格式：yyyyMMddHH:mm
                String startDateStr = startDate.format(TIME_FORMATTER);
                String endDateStr = endDate.format(TIME_FORMATTER);

                // 处理单日记录
                medicalRecordProcessor.processMedicalRecordsByDateRange(startDateStr, endDateStr);
            }
        } catch (Exception e) {
            logger.error("处理指定日期范围的医疗记录时发生异常", e);
            throw new RuntimeException("处理医疗记录失败", e);
        }
    }

    /**
     * 处理医疗记录的主流程（按配置的天数范围）
     */
    private void processMedicalRecords() {
        try {
            // 计算日期范围（当前时间往前推7天）
            int daysRange = scheduleConfig.getDaysRange();
            for (int i = 0; i < daysRange; i++) {
                LocalDateTime targetDate = LocalDateTime.now().minusDays(i);
                LocalDateTime startDate = targetDate.withHour(0).withMinute(0).withSecond(0);
                LocalDateTime endDate = targetDate.withHour(23).withMinute(59).withSecond(59);

                // 转换为字符串格式：yyyyMMddHH:mm
                String startDateStr = startDate.format(TIME_FORMATTER);
                String endDateStr = endDate.format(TIME_FORMATTER);

                // 处理单日记录
                medicalRecordProcessor.processMedicalRecordsByDateRange(startDateStr, endDateStr);
            }
        } catch (Exception e) {
            logger.error("处理医疗记录时发生异常", e);
            throw new RuntimeException("处理医疗记录失败", e);
        }
    }
}
