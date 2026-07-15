package com.medical.record.dto;

import com.medical.record.enums.ExportTaskStatus;

import java.time.LocalDateTime;

/**
 * 历史数据导出任务月度记录DTO
 * 记录每个月份的导出状态和异常信息
 * 
 * @author System
 * @version 1.0.0
 */
public class MonthlyExportRecord {
    
    /**
     * 年份
     */
    private Integer year;
    
    /**
     * 月份
     */
    private Integer month;
    
    /**
     * 任务状态
     */
    private ExportTaskStatus status;
    
    /**
     * 异常信息(如果有)
     */
    private String errorMessage;
    
    /**
     * 异常详情(堆栈信息)
     */
    private String errorDetail;
    
    /**
     * 导出记录数
     */
    private Integer recordCount;
    
    /**
     * 导出文件路径
     */
    private String filePath;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 重试次数
     */
    private Integer retryCount;
    
    public MonthlyExportRecord() {
        this.status = ExportTaskStatus.PENDING;
        this.retryCount = 0;
        this.recordCount = 0;
    }
    
    public MonthlyExportRecord(Integer year, Integer month) {
        this.year = year;
        this.month = month;
        this.status = ExportTaskStatus.PENDING;
        this.retryCount = 0;
        this.recordCount = 0;
    }
    
    /**
     * 标记为执行中
     */
    public void markRunning() {
        this.status = ExportTaskStatus.RUNNING;
        this.startTime = LocalDateTime.now();
    }
    
    /**
     * 标记为成功
     */
    public void markSuccess(int recordCount, String filePath) {
        this.status = ExportTaskStatus.SUCCESS;
        this.recordCount = recordCount;
        this.filePath = filePath;
        this.endTime = LocalDateTime.now();
    }
    
    /**
     * 标记为失败
     */
    public void markFailed(String errorMessage, String errorDetail) {
        this.status = ExportTaskStatus.FAILED;
        this.errorMessage = errorMessage;
        this.errorDetail = errorDetail;
        this.endTime = LocalDateTime.now();
    }
    
    /**
     * 标记为跳过(数据为空)
     */
    public void markSkipped() {
        this.status = ExportTaskStatus.SKIPPED;
        this.endTime = LocalDateTime.now();
    }
    
    /**
     * 增加重试次数
     */
    public void incrementRetryCount() {
        this.retryCount++;
    }
    
    public Integer getYear() {
        return year;
    }
    
    public void setYear(Integer year) {
        this.year = year;
    }
    
    public Integer getMonth() {
        return month;
    }
    
    public void setMonth(Integer month) {
        this.month = month;
    }
    
    public ExportTaskStatus getStatus() {
        return status;
    }
    
    public void setStatus(ExportTaskStatus status) {
        this.status = status;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public String getErrorDetail() {
        return errorDetail;
    }
    
    public void setErrorDetail(String errorDetail) {
        this.errorDetail = errorDetail;
    }
    
    public Integer getRecordCount() {
        return recordCount;
    }
    
    public void setRecordCount(Integer recordCount) {
        this.recordCount = recordCount;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    public Integer getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
    
    @Override
    public String toString() {
        return String.format("%04d-%02d [%s] 记录数:%d 重试:%d", 
                year, month, status.getDescription(), recordCount, retryCount);
    }
}
