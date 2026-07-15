package com.medical.record.service.impl;

import com.medical.record.dto.HistoricalExportProgress;
import com.medical.record.dto.MonthlyExportRecord;
import com.medical.record.dto.MedicalRecordExportResponse;
import com.medical.record.enums.ExportTaskStatus;
import com.medical.record.service.IMedicalRecordExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 历史数据导出服务
 * 负责按月份分批导出2020-2026年的历史数据
 * 
 * @author System
 * @version 1.0.0
 */
@Service
public class HistoricalDataExportService {
    
    private static final Logger logger = LoggerFactory.getLogger(HistoricalDataExportService.class);
    
    @Autowired
    private IMedicalRecordExportService exportService;
    
    /**
     * 每个月导出后的暂停时间(秒)
     */
    @Value("${historical.export.pauseSeconds:60}")
    private Integer pauseSeconds;
    
    /**
     * 任务进度缓存(实际应用应使用数据库或Redis)
     */
    private HistoricalExportProgress currentProgress;
    
    /**
     * 启动历史数据导出任务
     * 
     * @param startYear 开始年份
     * @param startMonth 开始月份
     * @param endYear 结束年份
     * @param endMonth 结束月份
     * @return 任务ID
     */
    public synchronized String startExportTask(Integer startYear, Integer startMonth, 
                                                 Integer endYear, Integer endMonth) {
        // 生成任务ID
        String taskId = UUID.randomUUID().toString().replace("-", "");
        
        logger.info("========== 启动历史数据导出任务 ==========");
        logger.info("任务ID: {}", taskId);
        logger.info("时间范围: {}年{}月 - {}年{}月", startYear, startMonth, endYear, endMonth);
        
        // 初始化进度对象
        currentProgress = new HistoricalExportProgress();
        currentProgress.setTaskId(taskId);
        currentProgress.setTaskStartTime(java.time.LocalDateTime.now());
        currentProgress.setStatus(ExportTaskStatus.RUNNING);
        
        // 生成所有待导出的月份
        YearMonth start = YearMonth.of(startYear, startMonth);
        YearMonth end = YearMonth.of(endYear, endMonth);
        
        YearMonth current = start;
        while (!current.isAfter(end)) {
            MonthlyExportRecord record = new MonthlyExportRecord(
                    current.getYear(), current.getMonthValue());
            currentProgress.addMonthlyRecord(record);
            current = current.plusMonths(1);
        }
        
        currentProgress.setTotalMonths(currentProgress.getMonthlyRecords().size());
        logger.info("总月份数: {}", currentProgress.getTotalMonths());
        
        // 在新线程中执行导出任务
        Thread exportThread = new Thread(() -> executeExportTask(), "historical-export-" + taskId);
        exportThread.setDaemon(false);
        exportThread.start();
        
        return taskId;
    }
    
    /**
     * 执行导出任务的核心逻辑
     */
    private void executeExportTask() {
        logger.info("开始执行历史数据导出任务...");
        
        try {
            for (int i = 0; i < currentProgress.getMonthlyRecords().size(); i++) {
                MonthlyExportRecord record = currentProgress.getMonthlyRecords().get(i);
                
                // 更新当前执行位置
                currentProgress.setCurrentExecuting(
                        String.format("%04d-%02d", record.getYear(), record.getMonth()));
                
                logger.info("\n========== 导出进度: {}/{} ==========", 
                        i + 1, currentProgress.getMonthlyRecords().size());
                logger.info("正在导出: {}", record);
                
                // 执行单月导出
                exportSingleMonth(record);
                
                // 更新统计
                currentProgress.updateStatistics();
                
                // 如果不是最后一个月,暂停指定时间
                if (i < currentProgress.getMonthlyRecords().size() - 1) {
                    logger.info("暂停 {} 秒后继续下一个月...", pauseSeconds);
                    try {
                        TimeUnit.SECONDS.sleep(pauseSeconds);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        logger.warn("暂停被中断");
                        break;
                    }
                }
            }
            
            // 任务完成
            currentProgress.setTaskEndTime(java.time.LocalDateTime.now());
            if (currentProgress.isCompleted()) {
                currentProgress.setStatus(ExportTaskStatus.SUCCESS);
                logger.info("\n✅ 历史数据导出任务全部完成!");
            } else {
                currentProgress.setStatus(ExportTaskStatus.FAILED);
                logger.warn("\n⚠️ 历史数据导出任务完成,但有{}个月份失败", 
                        currentProgress.getFailedMonths());
            }
            
            // 记录最终统计
            logFinalStatistics();
            
        } catch (Exception e) {
            logger.error("历史数据导出任务执行异常", e);
            currentProgress.setStatus(ExportTaskStatus.FAILED);
            currentProgress.setTaskEndTime(java.time.LocalDateTime.now());
        }
    }
    
    /**
     * 导出单个月份的数据
     */
    private void exportSingleMonth(MonthlyExportRecord record) {
        record.markRunning();
        
        try {
            // 计算该月的第一天和最后一天
            YearMonth yearMonth = YearMonth.of(record.getYear(), record.getMonth());
            LocalDate startDate = yearMonth.atDay(1);
            LocalDate endDate = yearMonth.atEndOfMonth();
            
            logger.info("导出月份: {}年{}月 ({} 至 {})", 
                    record.getYear(), record.getMonth(), startDate, endDate);
            
            // 调用现有的按月导出功能
            MedicalRecordExportResponse response = exportService.exportMedicalRecordsByDateRange(
                    startDate, endDate);
            
            if (response.isSuccess() && response.getTotalRecords() > 0) {
                // 导出成功
                String filePath = response.getFiles().isEmpty() ? "" : 
                        response.getFiles().get(0).getFilePath();
                record.markSuccess(response.getTotalRecords(), filePath);
                logger.info("✅ {}年{}月导出成功: {}条记录", 
                        record.getYear(), record.getMonth(), response.getTotalRecords());
            } else if (response.isSuccess()) {
                // 成功但无数据
                record.markSkipped();
                logger.info("⏭️ {}年{}月无数据,跳过", record.getYear(), record.getMonth());
            } else {
                // 导出失败
                record.markFailed(response.getErrorMessage(), null);
                record.incrementRetryCount();
                logger.error("❌ {}年{}月导出失败: {}", 
                        record.getYear(), record.getMonth(), response.getErrorMessage());
            }
            
        } catch (Exception e) {
            // 捕获异常
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            
            record.markFailed(e.getMessage(), sw.toString());
            record.incrementRetryCount();
            
            logger.error("❌ {}年{}月导出异常: {}", 
                    record.getYear(), record.getMonth(), e.getMessage());
            logger.debug("异常详情: {}", sw.toString());
        }
    }
    
    /**
     * 记录最终统计信息
     */
    private void logFinalStatistics() {
        logger.info("\n========================================");
        logger.info("          历史数据导出任务统计          ");
        logger.info("========================================");
        logger.info("任务ID: {}", currentProgress.getTaskId());
        logger.info("总月份数: {}", currentProgress.getTotalMonths());
        logger.info("成功月份: {}", currentProgress.getSuccessMonths());
        logger.info("失败月份: {}", currentProgress.getFailedMonths());
        logger.info("跳过月份: {}", currentProgress.getSkippedMonths());
        logger.info("完成百分比: {:.1f}%", currentProgress.getCompletionPercentage());
        logger.info("开始时间: {}", currentProgress.getTaskStartTime());
        logger.info("结束时间: {}", currentProgress.getTaskEndTime());
        logger.info("========================================\n");
        
        // 打印失败记录
        if (!currentProgress.getFailedRecords().isEmpty()) {
            logger.warn("\n失败月份详情:");
            for (MonthlyExportRecord failed : currentProgress.getFailedRecords()) {
                logger.warn("  - {}年{}月: {} (重试{}次)", 
                        failed.getYear(), failed.getMonth(), 
                        failed.getErrorMessage(), failed.getRetryCount());
            }
        }
    }
    
    /**
     * 获取当前任务进度
     */
    public HistoricalExportProgress getCurrentProgress() {
        if (currentProgress == null) {
            throw new IllegalStateException("当前没有执行中的导出任务");
        }
        return currentProgress;
    }
    
    /**
     * 重试失败的月份
     * 
     * @param year 年份
     * @param month 月份
     * @return 是否重试成功
     */
    public synchronized boolean retryFailedMonth(Integer year, Integer month) {
        if (currentProgress == null) {
            throw new IllegalStateException("当前没有执行中的导出任务");
        }
        
        // 查找失败的记录
        MonthlyExportRecord record = currentProgress.getMonthlyRecords().stream()
                .filter(r -> r.getYear().equals(year) && r.getMonth().equals(month)
                        && r.getStatus() == ExportTaskStatus.FAILED)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        String.format("未找到%d年%d月的失败记录", year, month)));
        
        logger.info("========== 重试失败月份: {}年{}月 ==========", year, month);
        logger.info("当前重试次数: {}", record.getRetryCount());
        
        // 执行重试
        record.setRetryCount(record.getRetryCount()); // 保留原重试次数
        exportSingleMonth(record);
        currentProgress.updateStatistics();
        
        return record.getStatus() == ExportTaskStatus.SUCCESS;
    }
    
    /**
     * 批量重试所有失败的月份
     * 
     * @return 重试成功的月份数
     */
    public synchronized int retryAllFailedMonths() {
        if (currentProgress == null) {
            throw new IllegalStateException("当前没有执行中的导出任务");
        }
        
        int successCount = 0;
        int failedCount = 0;
        
        logger.info("========== 批量重试所有失败月份 ==========");
        logger.info("失败月份数: {}", currentProgress.getFailedMonths());
        
        for (MonthlyExportRecord record : currentProgress.getFailedRecords()) {
            logger.info("重试: {}年{}月", record.getYear(), record.getMonth());
            
            exportSingleMonth(record);
            
            if (record.getStatus() == ExportTaskStatus.SUCCESS) {
                successCount++;
            } else {
                failedCount++;
            }
            
            // 暂停
            if (failedCount > 0) {
                try {
                    TimeUnit.SECONDS.sleep(pauseSeconds);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        currentProgress.updateStatistics();
        
        logger.info("\n========== 批量重试完成 ==========");
        logger.info("成功: {}个月", successCount);
        logger.info("仍失败: {}个月", failedCount);
        
        return successCount;
    }
    
    /**
     * 生成进度报告
     */
    public String generateProgressReport() {
        if (currentProgress == null) {
            return "当前没有执行中的导出任务";
        }
        
        StringBuilder report = new StringBuilder();
        report.append("========================================\n");
        report.append("       历史数据导出任务进度报告        \n");
        report.append("========================================\n");
        report.append(String.format("任务ID: %s\n", currentProgress.getTaskId()));
        report.append(String.format("任务状态: %s\n", currentProgress.getStatus().getDescription()));
        report.append(String.format("总月份数: %d\n", currentProgress.getTotalMonths()));
        report.append(String.format("已完成: %d\n", currentProgress.getCompletedMonths()));
        report.append(String.format("成功: %d\n", currentProgress.getSuccessMonths()));
        report.append(String.format("失败: %d\n", currentProgress.getFailedMonths()));
        report.append(String.format("跳过: %d\n", currentProgress.getSkippedMonths()));
        report.append(String.format("完成百分比: %.1f%%\n", currentProgress.getCompletionPercentage()));
        report.append(String.format("当前执行: %s\n", currentProgress.getCurrentExecuting()));
        report.append("========================================\n\n");
        
        // 详细月度记录
        report.append("月度详情:\n");
        report.append(String.format("%-10s %-10s %-10s %-10s %-10s\n", 
                "年月", "状态", "记录数", "重试次数", "文件路径"));
        report.append("-".repeat(80)).append("\n");
        
        for (MonthlyExportRecord record : currentProgress.getMonthlyRecords()) {
            report.append(String.format("%04d-%02d    %-10s %-10d %-10d %s\n",
                    record.getYear(), record.getMonth(),
                    record.getStatus().getDescription(),
                    record.getRecordCount(),
                    record.getRetryCount(),
                    record.getFilePath() != null ? record.getFilePath() : "-"));
        }
        
        return report.toString();
    }
}
