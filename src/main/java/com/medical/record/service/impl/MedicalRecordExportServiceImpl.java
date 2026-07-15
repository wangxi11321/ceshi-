package com.medical.record.service.impl;

import com.medical.record.dto.MedicalRecordExportResponse;
import com.medical.record.service.IMedicalRecordExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;

/**
 * 医疗记录导出服务实现
 * 负责按时间范围查询医疗记录并导出为JSON文件
 * 每个月生成一个独立的JSON文件
 * 
 * @author System
 * @version 1.0.0
 */
@Service
public class MedicalRecordExportServiceImpl implements IMedicalRecordExportService {
    
    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordExportServiceImpl.class);
    
    @Autowired
    private DateRangeCalculator dateRangeCalculator;
    
    @Autowired
    private MedicalRecordExportProcessor exportProcessor;
    
    @Autowired
    private ExportFileWriter fileWriter;
    
    /**
     * 按时间范围导出医疗记录为JSON文件（同步）
     * 每个月生成一个独立的JSON文件
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 导出结果
     */
    @Override
    public MedicalRecordExportResponse exportMedicalRecordsByDateRange(LocalDate startDate, LocalDate endDate) {
        try {
            MedicalRecordExportResponse response = exportMedicalRecordsByDateRangeAsync(startDate, endDate);
            return response;
        } catch (Exception e) {
            logger.error("导出医疗记录时发生异常", e);
            return MedicalRecordExportResponse.failure("导出失败: " + e.getMessage());
        }
    }
    
    @Override
    public MedicalRecordExportResponse exportMedicalRecordsByDateRangeAsync(LocalDate startDate, LocalDate endDate) {
        logger.info("开始导出医疗记录，日期范围: {} - {}", startDate, endDate);
        
        try {
            if (!dateRangeCalculator.isValidDateRange(startDate, endDate)) {
                return MedicalRecordExportResponse.failure("开始日期不能晚于结束日期");
            }
            
            List<YearMonth> monthRange = dateRangeCalculator.calculateMonthRange(startDate, endDate);
            logger.info("需要处理{}个月的数据", monthRange.size());
            
            fileWriter.createExportDirectory();
            
            List<MedicalRecordExportResponse.FileInfo> files = exportProcessor.processRecordsByMonth(monthRange);
            
            if (files.isEmpty()) {
                logger.warn("未找到任何医疗记录");
                return MedicalRecordExportResponse.success(0, Collections.emptyList());
            }
            
            int totalRecords = files.stream().mapToInt(MedicalRecordExportResponse.FileInfo::getRecordCount).sum();
            
            logger.info("导出完成，共{}条记录，生成{}个文件", totalRecords, files.size());
            
            return MedicalRecordExportResponse.success(totalRecords, files);
            
        } catch (Exception e) {
            logger.error("导出医疗记录时发生异常", e);
            return MedicalRecordExportResponse.failure("导出失败: " + e.getMessage());
        }
    }
    
    @Override
    public MedicalRecordExportResponse exportMedicalRecordsByDateRangeAsyncByDay(LocalDate startDate, LocalDate endDate) {
        logger.info("开始按天导出医疗记录，日期范围: {} - {}", startDate, endDate);
        
        try {
            if (!dateRangeCalculator.isValidDateRange(startDate, endDate)) {
                return MedicalRecordExportResponse.failure("开始日期不能晚于结束日期");
            }
            
            List<LocalDate> dateRange = dateRangeCalculator.calculateDateRange(startDate, endDate);
            logger.info("需要处理{}天的数据", dateRange.size());
            
            fileWriter.createExportDirectory();
            
            List<MedicalRecordExportResponse.FileInfo> files = exportProcessor.processRecordsByDay(dateRange);
            
            if (files.isEmpty()) {
                logger.warn("未找到任何医疗记录");
                return MedicalRecordExportResponse.success(0, Collections.emptyList());
            }
            
            int totalRecords = files.stream().mapToInt(MedicalRecordExportResponse.FileInfo::getRecordCount).sum();
            
            logger.info("按天导出完成，共{}条记录，生成{}个文件", totalRecords, files.size());
            
            return MedicalRecordExportResponse.success(totalRecords, files);
            
        } catch (Exception e) {
            logger.error("按天导出医疗记录时发生异常", e);
            return MedicalRecordExportResponse.failure("导出失败: " + e.getMessage());
        }
    }
}
