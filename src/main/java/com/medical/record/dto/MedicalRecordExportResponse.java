package com.medical.record.dto;

import lombok.Data;

import java.util.List;

/**
 * 医疗记录导出响应
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class MedicalRecordExportResponse {
    
    /**
     * 是否成功
     */
    private boolean success;
    
    /**
     * 总记录数
     */
    private int totalRecords;
    
    /**
     * 导出的文件信息列表
     */
    private List<FileInfo> files;
    
    /**
     * 错误信息（失败时）
     */
    private String errorMessage;
    
    /**
     * 构造函数
     */
    public MedicalRecordExportResponse() {
    }
    
    /**
     * 构造函数
     * 
     * @param success 是否成功
     * @param totalRecords 总记录数
     * @param files 文件列表
     */
    public MedicalRecordExportResponse(boolean success, int totalRecords, List<FileInfo> files) {
        this.success = success;
        this.totalRecords = totalRecords;
        this.files = files;
    }
    
    /**
     * 创建成功响应
     * 
     * @param totalRecords 总记录数
     * @param files 文件列表
     * @return 成功响应
     */
    public static MedicalRecordExportResponse success(int totalRecords, List<FileInfo> files) {
        return new MedicalRecordExportResponse(true, totalRecords, files);
    }
    
    /**
     * 创建失败响应
     * 
     * @param errorMessage 错误信息
     * @return 失败响应
     */
    public static MedicalRecordExportResponse failure(String errorMessage) {
        MedicalRecordExportResponse response = new MedicalRecordExportResponse();
        response.setSuccess(false);
        response.setErrorMessage(errorMessage);
        return response;
    }
    
    /**
     * 文件信息
     */
    @Data
    public static class FileInfo {
        
        /**
         * 文件名
         */
        private String fileName;
        
        /**
         * 文件路径
         */
        private String filePath;
        
        /**
         * 记录数
         */
        private int recordCount;
        
        /**
         * 月份（格式：yyyy-MM）
         */
        private String month;
        
        /**
         * 日期（格式：yyyy-MM-dd）
         */
        private String date;
        
        /**
         * 构造函数
         */
        public FileInfo() {
        }
        
        /**
         * 构造函数
         * 
         * @param fileName 文件名
         * @param filePath 文件路径
         * @param recordCount 记录数
         * @param month 月份
         */
        public FileInfo(String fileName, String filePath, int recordCount, String month) {
            this.fileName = fileName;
            this.filePath = filePath;
            this.recordCount = recordCount;
            this.month = month;
        }
        
        /**
         * 构造函数
         * 
         * @param fileName 文件名
         * @param filePath 文件路径
         * @param recordCount 记录数
         * @param month 月份
         * @param date 日期
         */
        public FileInfo(String fileName, String filePath, int recordCount, String month, String date) {
            this.fileName = fileName;
            this.filePath = filePath;
            this.recordCount = recordCount;
            this.month = month;
            this.date = date;
        }
    }
}
