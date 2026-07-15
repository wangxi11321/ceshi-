package com.medical.record.controller;

import com.medical.record.dto.MedicalRecordExportResponse;
import com.medical.record.service.IMedicalRecordExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 医疗记录导出控制器
 * 负责按时间范围查询医疗记录并导出为JSON文件
 * 每个月生成一个独立的JSON文件
 * 
 * @author System
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/medical-records/export")
public class MedicalRecordExportController {
    
    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordExportController.class);
    
    @Autowired
    private IMedicalRecordExportService medicalRecordExportService;
    
    /**
     * 按时间范围导出医疗记录为JSON文件（异步）
     * 每个月生成一个独立的JSON文件
     *
     * @param startDate 开始日期 (格式: yyyy-MM-dd)
     * @param endDate   结束日期 (格式: yyyy-MM-dd)
     * @return 导出结果（异步）
     */
    @PostMapping("/by-date-range")
    public ResponseEntity<String> exportMedicalRecordsByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        
        logger.info("接收到医疗记录导出请求，日期范围: {} - {}", startDate, endDate);
        
         CompletableFuture.runAsync(() -> {
            try {
                MedicalRecordExportResponse response = medicalRecordExportService.exportMedicalRecordsByDateRange(startDate, endDate);

                if (response.isSuccess()) {
                    // 可选：发送邮件、更新数据库状态、写日志等
                    logger.info("医疗记录导出成功: {}", response.getFiles());
                } else {
                    logger.warn("医疗记录导出失败: {}", response.getTotalRecords());
                }
                
            } catch (Exception e) {
                logger.error("导出医疗记录时发生异常", e);

            }
        });
        // 3. 立即响应客户端
        return ResponseEntity.ok("导出任务已提交，完成后将通过邮件/消息通知您");
    }
    
    /**
     * 按时间范围导出医疗记录为JSON文件（异步，按天）
     * 每天生成一个独立的JSON文件
     * 
     * @param startDate 开始日期 (格式: yyyy-MM-dd)
     * @param endDate 结束日期 (格式: yyyy-MM-dd)
     * @return 导出结果（异步）
     */
    @PostMapping("/by-date-range/by-day")
    public CompletableFuture<ResponseEntity<MedicalRecordExportResponse>> exportMedicalRecordsByDateRangeByDay(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        
        logger.info("接收到按天导出医疗记录请求，日期范围: {} - {}", startDate, endDate);
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                MedicalRecordExportResponse response = medicalRecordExportService.exportMedicalRecordsByDateRangeAsyncByDay(startDate, endDate);
                
                if (response.isSuccess()) {
                    return ResponseEntity.ok(response);
                } else {
                    return ResponseEntity.badRequest().body(response);
                }
                
            } catch (Exception e) {
                logger.error("按天导出医疗记录时发生异常", e);
                return ResponseEntity.internalServerError()
                        .body(MedicalRecordExportResponse.failure("导出失败: " + e.getMessage()));
            }
        });
    }
    
    /**
     * 获取导出目录路径
     * 
     * @return 导出目录路径
     */
    @GetMapping("/export-path")
    public ResponseEntity<Map<String, String>> getExportPath() {
        Map<String, String> response = new HashMap<>();
        response.put("exportPath", "./export");
        return ResponseEntity.ok(response);
    }
}
