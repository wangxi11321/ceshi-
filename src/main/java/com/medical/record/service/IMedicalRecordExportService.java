package com.medical.record.service;

import com.medical.record.dto.MedicalRecordExportResponse;

import java.time.LocalDate;

/**
 * 医疗记录导出服务接口
 * 负责按时间范围查询医疗记录并导出为JSON文件
 * 
 * @author System
 * @version 1.0.0
 */
public interface IMedicalRecordExportService {
    
    /**
     * 按时间范围导出医疗记录为JSON文件
     * 每个月生成一个独立的JSON文件
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 导出结果
     */
    MedicalRecordExportResponse exportMedicalRecordsByDateRange(LocalDate startDate, LocalDate endDate);
    
    /**
     * 按时间范围导出医疗记录为JSON文件（异步）
     * 每个月生成一个独立的JSON文件
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 导出结果
     */
    MedicalRecordExportResponse exportMedicalRecordsByDateRangeAsync(LocalDate startDate, LocalDate endDate);
    
    /**
     * 按时间范围导出医疗记录为JSON文件（异步，按天）
     * 每天生成一个独立的JSON文件
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 导出结果
     */
    MedicalRecordExportResponse exportMedicalRecordsByDateRangeAsyncByDay(LocalDate startDate, LocalDate endDate);
}
