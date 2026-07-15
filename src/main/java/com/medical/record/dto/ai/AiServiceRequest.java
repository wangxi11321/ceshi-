package com.medical.record.dto.ai;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * AI服务请求DTO
 * 标准化AI功能模块的请求格式
 * 
 * 设计说明：
 * 1. 统一的请求结构，适配不同AI服务
 * 2. 支持超时配置
 * 3. 支持上下文传递
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class AiServiceRequest {
    
    /**
     * 请求ID，用于追踪
     */
    private String requestId;
    
    /**
     * 患者首页序号
     */
    private String syxh;
    
    /**
     * 请求类型
     * 可选值：diagnosis（诊断建议）、analysis（数据分析）、risk（风险评估）
     */
    private String requestType;
    
    /**
     * 患者数据
     */
    private PatientData patientData;
    
    /**
     * 分析参数
     */
    private AnalysisParameters parameters;
    
    /**
     * 超时时间（毫秒）
     * 默认30秒
     */
    private Integer timeoutMs = 30000;
    
    /**
     * 上下文信息
     */
    private Map<String, Object> context;
    
    /**
     * 患者数据
     */
    @Data
    public static class PatientData {
        private String syxh;
        private String name;
        private String gender;
        private Integer age;
        private String admissionDate;
        private String dischargeDate;
        private List<String> diagnoses;
        private List<String> symptoms;
        private List<ExamItem> examResults;
        private List<MedicationItem> medications;
        private String medicalHistory;
    }
    
    /**
     * 检查项目
     */
    @Data
    public static class ExamItem {
        private String itemName;
        private String value;
        private String unit;
        private String referenceRange;
        private String examDate;
    }
    
    /**
     * 用药项目
     */
    @Data
    public static class MedicationItem {
        private String drugName;
        private String dosage;
        private String frequency;
        private String startDate;
        private String endDate;
    }
    
    /**
     * 分析参数
     */
    @Data
    public static class AnalysisParameters {
        private String analysisType;
        private String timeRange;
        private List<String> indicators;
        private Double threshold;
        private Boolean includeTrend;
        private Boolean includeAnomaly;
    }
}
