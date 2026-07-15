package com.medical.record.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 患者信息响应DTO
 * 用于返回患者基本信息、诊疗记录、AI辅助诊断结果等
 * 
 * 设计说明：
 * 1. 包含患者完整的基本信息
 * 2. 包含诊疗记录摘要
 * 3. 包含AI辅助诊断结果
 * 4. 包含治疗计划和用药记录
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class PatientInfoResponse {
    
    /**
     * 首页序号
     */
    private String syxh;
    
    /**
     * 病案号
     */
    private String blh;
    
    /**
     * 患者姓名
     */
    private String name;
    
    /**
     * 性别
     */
    private String gender;
    
    /**
     * 年龄
     */
    private Integer age;
    
    /**
     * 出生日期
     */
    private String birthDate;
    
    /**
     * 身份证号（脱敏）
     */
    private String idCardMasked;
    
    /**
     * 入院日期
     */
    private String admissionDate;
    
    /**
     * 出院日期
     */
    private String dischargeDate;
    
    /**
     * 入院科室
     */
    private String admissionDepartment;
    
    /**
     * 出院科室
     */
    private String dischargeDepartment;
    
    /**
     * 住院天数
     */
    private Integer hospitalDays;
    
    /**
     * 入院诊断
     */
    private List<String> admissionDiagnoses;
    
    /**
     * 出院诊断
     */
    private List<String> dischargeDiagnoses;
    
    /**
     * 主要诊断
     */
    private String primaryDiagnosis;
    
    /**
     * 手术操作列表
     */
    private List<ProcedureInfo> procedures;
    
    /**
     * AI辅助诊断结果
     */
    private AiDiagnosisInfo aiDiagnosis;
    
    /**
     * 治疗计划
     */
    private TreatmentPlan treatmentPlan;
    
    /**
     * 用药记录摘要
     */
    private List<MedicationRecord> medications;
    
    /**
     * 检查报告摘要
     */
    private List<ExamSummary> examSummaries;
    
    /**
     * 患者状态
     */
    private String patientStatus;
    
    /**
     * 数据更新时间
     */
    private String updateTime;
    
    /**
     * 手术操作信息
     */
    @Data
    public static class ProcedureInfo {
        private String code;
        private String name;
        private String date;
        private String status;
    }
    
    /**
     * AI辅助诊断信息
     */
    @Data
    public static class AiDiagnosisInfo {
        private String diagnosisSuggestion;
        private Double confidence;
        private List<String> evidence;
        private List<String> differentialDiagnoses;
        private String riskLevel;
        private String analysisTime;
    }
    
    /**
     * 治疗计划
     */
    @Data
    public static class TreatmentPlan {
        private String planId;
        private String description;
        private List<String> goals;
        private List<String> interventions;
        private String expectedOutcome;
        private String startDate;
        private String endDate;
        private String status;
    }
    
    /**
     * 用药记录
     */
    @Data
    public static class MedicationRecord {
        private String drugName;
        private String dosage;
        private String frequency;
        private String route;
        private String startDate;
        private String endDate;
        private String status;
    }
    
    /**
     * 检查报告摘要
     */
    @Data
    public static class ExamSummary {
        private String examType;
        private String examName;
        private String examDate;
        private String result;
        private String status;
    }
}
