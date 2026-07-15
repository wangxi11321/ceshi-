package com.medical.record.controller;

import com.medical.record.dto.HistoricalExportProgress;
import com.medical.record.service.impl.HistoricalDataExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 历史数据导出控制器
 * 提供API接口用于启动、监控和重试历史数据导出任务
 * 
 * @author System
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/historical-export")
public class HistoricalDataExportController {
    
    private static final Logger logger = LoggerFactory.getLogger(HistoricalDataExportController.class);
    
    @Autowired
    private HistoricalDataExportService historicalDataExportService;
    
    /**
     * 启动历史数据导出任务
     * 
     * @param params 请求参数
     *   - startYear: 开始年份(默认2020)
     *   - startMonth: 开始月份(默认1)
     *   - endYear: 结束年份(默认2026)
     *   - endMonth: 结束月份(默认12)
     * @return 任务ID
     */
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startExportTask(@RequestBody Map<String, Integer> params) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 获取参数,设置默认值
            Integer startYear = params.getOrDefault("startYear", 2020);
            Integer startMonth = params.getOrDefault("startMonth", 1);
            Integer endYear = params.getOrDefault("endYear", 2026);
            Integer endMonth = params.getOrDefault("endMonth", 12);
            
            // 参数验证
            if (startYear < 2000 || startYear > 2100 || endYear < 2000 || endYear > 2100) {
                response.put("success", false);
                response.put("message", "年份必须在2000-2100之间");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (startMonth < 1 || startMonth > 12 || endMonth < 1 || endMonth > 12) {
                response.put("success", false);
                response.put("message", "月份必须在1-12之间");
                return ResponseEntity.badRequest().body(response);
            }
            
            logger.info("接收到历史数据导出请求: {}年{}月 - {}年{}月", 
                    startYear, startMonth, endYear, endMonth);
            
            // 启动导出任务
            String taskId = historicalDataExportService.startExportTask(
                    startYear, startMonth, endYear, endMonth);
            
            response.put("success", true);
            response.put("message", "历史数据导出任务已启动");
            response.put("taskId", taskId);
            response.put("startYear", startYear);
            response.put("startMonth", startMonth);
            response.put("endYear", endYear);
            response.put("endMonth", endMonth);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("启动历史数据导出任务失败", e);
            response.put("success", false);
            response.put("message", "启动失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 获取当前任务进度
     * 
     * @return 任务进度信息
     */
    @GetMapping("/progress")
    public ResponseEntity<Map<String, Object>> getProgress() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            HistoricalExportProgress progress = historicalDataExportService.getCurrentProgress();
            
            response.put("success", true);
            response.put("taskId", progress.getTaskId());
            response.put("status", progress.getStatus().getDescription());
            response.put("totalMonths", progress.getTotalMonths());
            response.put("completedMonths", progress.getCompletedMonths());
            response.put("successMonths", progress.getSuccessMonths());
            response.put("failedMonths", progress.getFailedMonths());
            response.put("skippedMonths", progress.getSkippedMonths());
            response.put("completionPercentage", String.format("%.1f%%", progress.getCompletionPercentage()));
            response.put("currentExecuting", progress.getCurrentExecuting());
            response.put("monthlyRecords", progress.getMonthlyRecords());
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalStateException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            logger.error("获取任务进度失败", e);
            response.put("success", false);
            response.put("message", "获取进度失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 获取进度报告(文本格式)
     * 
     * @return 进度报告文本
     */
    @GetMapping("/progress-report")
    public ResponseEntity<Map<String, Object>> getProgressReport() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String report = historicalDataExportService.generateProgressReport();
            
            response.put("success", true);
            response.put("report", report);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("获取进度报告失败", e);
            response.put("success", false);
            response.put("message", "获取报告失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 重试指定月份
     * 
     * @param params 请求参数
     *   - year: 年份
     *   - month: 月份
     * @return 重试结果
     */
    @PostMapping("/retry-month")
    public ResponseEntity<Map<String, Object>> retryMonth(@RequestBody Map<String, Integer> params) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Integer year = params.get("year");
            Integer month = params.get("month");
            
            if (year == null || month == null) {
                response.put("success", false);
                response.put("message", "必须提供year和month参数");
                return ResponseEntity.badRequest().body(response);
            }
            
            logger.info("接收到重试请求: {}年{}月", year, month);
            
            boolean success = historicalDataExportService.retryFailedMonth(year, month);
            
            response.put("success", success);
            response.put("message", success ? "重试成功" : "重试失败");
            response.put("year", year);
            response.put("month", month);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("重试月份失败", e);
            response.put("success", false);
            response.put("message", "重试失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 批量重试所有失败月份
     * 
     * @return 重试结果
     */
    @PostMapping("/retry-all-failed")
    public ResponseEntity<Map<String, Object>> retryAllFailed() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            logger.info("接收到批量重试请求");
            
            int successCount = historicalDataExportService.retryAllFailedMonths();
            HistoricalExportProgress progress = historicalDataExportService.getCurrentProgress();
            
            response.put("success", true);
            response.put("message", "批量重试完成");
            response.put("retrySuccessCount", successCount);
            response.put("stillFailedCount", progress.getFailedMonths());
            response.put("totalSuccessCount", progress.getSuccessMonths());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("批量重试失败", e);
            response.put("success", false);
            response.put("message", "批量重试失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 获取失败月份列表
     * 
     * @return 失败月份列表
     */
    @GetMapping("/failed-months")
    public ResponseEntity<Map<String, Object>> getFailedMonths() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            HistoricalExportProgress progress = historicalDataExportService.getCurrentProgress();
            
            response.put("success", true);
            response.put("failedCount", progress.getFailedMonths());
            response.put("failedRecords", progress.getFailedRecords());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("获取失败月份列表失败", e);
            response.put("success", false);
            response.put("message", "获取失败列表失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
