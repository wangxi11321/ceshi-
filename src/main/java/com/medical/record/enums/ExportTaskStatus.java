package com.medical.record.enums;

/**
 * 历史数据导出任务状态枚举
 * 
 * @author System
 * @version 1.0.0
 */
public enum ExportTaskStatus {
    
    /**
     * 待执行
     */
    PENDING("PENDING", "待执行"),
    
    /**
     * 执行中
     */
    RUNNING("RUNNING", "执行中"),
    
    /**
     * 执行成功
     */
    SUCCESS("SUCCESS", "执行成功"),
    
    /**
     * 执行失败
     */
    FAILED("FAILED", "执行失败"),
    
    /**
     * 已跳过(数据为空)
     */
    SKIPPED("SKIPPED", "已跳过");
    
    private final String code;
    private final String description;
    
    ExportTaskStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDescription() {
        return description;
    }
}
