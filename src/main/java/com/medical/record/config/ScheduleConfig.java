package com.medical.record.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 定时任务配置类
 * 用于管理application.yml中的定时任务相关配置
 */
@Component
@ConfigurationProperties(prefix = "schedule.medical-record")
public class ScheduleConfig {
    
    /**
     * 是否启用定时任务
     */
    private boolean enabled = true;
    
    /**
     * 定时任务执行时间（cron表达式）
     */
    private String cron = "0 30 2 * * ?";
    
    /**
     * 获取医疗记录的天数范围（从当前时间往前推）
     */
    private int daysRange = 7;
    
    /**
     * 数据处理批次大小
     */
    private int batchSize = 100;
    
    /**
     * 任务超时时间（分钟）
     */
    private int timeoutMinutes = 60;

    // Getters and Setters
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getCron() {
        return cron;
    }

    public void setCron(String cron) {
        this.cron = cron;
    }

    public int getDaysRange() {
        return daysRange;
    }

    public void setDaysRange(int daysRange) {
        this.daysRange = daysRange;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public int getTimeoutMinutes() {
        return timeoutMinutes;
    }

    public void setTimeoutMinutes(int timeoutMinutes) {
        this.timeoutMinutes = timeoutMinutes;
    }
}