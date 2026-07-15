package com.medical.record.dto;

import com.medical.record.enums.ExportTaskStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 历史数据导出任务总体进度DTO
 * 
 * @author System
 * @version 1.0.0
 */
public class HistoricalExportProgress {
    
    /**
     * 任务ID
     */
    private String taskId;
    
    /**
     * 任务开始时间
     */
    private LocalDateTime taskStartTime;
    
    /**
     * 任务结束时间
     */
    private LocalDateTime taskEndTime;
    
    /**
     * 任务状态
     */
    private ExportTaskStatus status;
    
    /**
     * 总月份数
     */
    private Integer totalMonths;
    
    /**
     * 已完成月份数
     */
    private Integer completedMonths;
    
    /**
     * 成功月份数
     */
    private Integer successMonths;
    
    /**
     * 失败月份数
     */
    private Integer failedMonths;
    
    /**
     * 跳过月份数
     */
    private Integer skippedMonths;
    
    /**
     * 当前执行位置
     */
    private String currentExecuting;
    
    /**
     * 月度导出记录列表
     */
    private List<MonthlyExportRecord> monthlyRecords;
    
    public HistoricalExportProgress() {
        this.monthlyRecords = new ArrayList<>();
        this.completedMonths = 0;
        this.successMonths = 0;
        this.failedMonths = 0;
        this.skippedMonths = 0;
    }
    
    /**
     * 添加月度记录
     */
    public void addMonthlyRecord(MonthlyExportRecord record) {
        this.monthlyRecords.add(record);
        this.totalMonths = monthlyRecords.size();
    }
    
    /**
     * 更新进度统计
     */
    public void updateStatistics() {
        this.completedMonths = (int) monthlyRecords.stream()
                .filter(r -> r.getStatus() != ExportTaskStatus.PENDING 
                        && r.getStatus() != ExportTaskStatus.RUNNING)
                .count();
        
        this.successMonths = (int) monthlyRecords.stream()
                .filter(r -> r.getStatus() == ExportTaskStatus.SUCCESS)
                .count();
        
        this.failedMonths = (int) monthlyRecords.stream()
                .filter(r -> r.getStatus() == ExportTaskStatus.FAILED)
                .count();
        
        this.skippedMonths = (int) monthlyRecords.stream()
                .filter(r -> r.getStatus() == ExportTaskStatus.SKIPPED)
                .count();
    }
    
    /**
     * 获取失败记录列表
     */
    public List<MonthlyExportRecord> getFailedRecords() {
        return monthlyRecords.stream()
                .filter(r -> r.getStatus() == ExportTaskStatus.FAILED)
                .toList();
    }
    
    /**
     * 获取成功记录列表
     */
    public List<MonthlyExportRecord> getSuccessRecords() {
        return monthlyRecords.stream()
                .filter(r -> r.getStatus() == ExportTaskStatus.SUCCESS)
                .toList();
    }
    
    /**
     * 获取待重试记录列表
     */
    public List<MonthlyExportRecord> getRetryRecords() {
        return monthlyRecords.stream()
                .filter(r -> r.getStatus() == ExportTaskStatus.FAILED)
                .toList();
    }
    
    /**
     * 检查任务是否全部完成
     */
    public boolean isCompleted() {
        return monthlyRecords.stream()
                .allMatch(r -> r.getStatus() == ExportTaskStatus.SUCCESS 
                        || r.getStatus() == ExportTaskStatus.SKIPPED);
    }
    
    /**
     * 获取完成百分比
     */
    public double getCompletionPercentage() {
        if (totalMonths == null || totalMonths == 0) {
            return 0.0;
        }
        return (completedMonths * 100.0) / totalMonths;
    }
    
    public String getTaskId() {
        return taskId;
    }
    
    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }
    
    public LocalDateTime getTaskStartTime() {
        return taskStartTime;
    }
    
    public void setTaskStartTime(LocalDateTime taskStartTime) {
        this.taskStartTime = taskStartTime;
    }
    
    public LocalDateTime getTaskEndTime() {
        return taskEndTime;
    }
    
    public void setTaskEndTime(LocalDateTime taskEndTime) {
        this.taskEndTime = taskEndTime;
    }
    
    public ExportTaskStatus getStatus() {
        return status;
    }
    
    public void setStatus(ExportTaskStatus status) {
        this.status = status;
    }
    
    public Integer getTotalMonths() {
        return totalMonths;
    }
    
    public void setTotalMonths(Integer totalMonths) {
        this.totalMonths = totalMonths;
    }
    
    public Integer getCompletedMonths() {
        return completedMonths;
    }
    
    public void setCompletedMonths(Integer completedMonths) {
        this.completedMonths = completedMonths;
    }
    
    public Integer getSuccessMonths() {
        return successMonths;
    }
    
    public void setSuccessMonths(Integer successMonths) {
        this.successMonths = successMonths;
    }
    
    public Integer getFailedMonths() {
        return failedMonths;
    }
    
    public void setFailedMonths(Integer failedMonths) {
        this.failedMonths = failedMonths;
    }
    
    public Integer getSkippedMonths() {
        return skippedMonths;
    }
    
    public void setSkippedMonths(Integer skippedMonths) {
        this.skippedMonths = skippedMonths;
    }
    
    public String getCurrentExecuting() {
        return currentExecuting;
    }
    
    public void setCurrentExecuting(String currentExecuting) {
        this.currentExecuting = currentExecuting;
    }
    
    public List<MonthlyExportRecord> getMonthlyRecords() {
        return monthlyRecords;
    }
    
    public void setMonthlyRecords(List<MonthlyExportRecord> monthlyRecords) {
        this.monthlyRecords = monthlyRecords;
    }
}
