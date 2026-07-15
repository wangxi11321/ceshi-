package com.medical.record.dto.ai;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * AI服务响应DTO
 * 标准化AI功能模块的响应格式
 * 
 * 设计说明：
 * 1. 统一的响应结构，便于前端处理
 * 2. 包含置信度和证据支持
 * 3. 支持错误恢复信息
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class AiServiceResponse {
    
    /**
     * 响应状态
     * 可选值：success（成功）、partial（部分成功）、error（失败）
     */
    private String status;
    
    /**
     * 响应码
     * 200-成功，400-参数错误，500-服务错误，503-超时
     */
    private Integer code;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 请求ID
     */
    private String requestId;
    
    /**
     * 响应数据
     */
    private ResponseData data;
    
    /**
     * 处理时间（毫秒）
     */
    private Long processingTimeMs;
    
    /**
     * 错误恢复建议
     */
    private RecoverySuggestion recovery;
    
    /**
     * 响应数据
     */
    @Data
    public static class ResponseData {
        private String diagnosisSuggestion;
        private Double confidence;
        private List<String> evidence;
        private List<String> differentialDiagnoses;
        private RiskAssessment riskAssessment;
        private List<TreatmentRecommendation> recommendations;
        private AnalysisResult analysis;
    }
    
    /**
     * 风险评估
     */
    @Data
    public static class RiskAssessment {
        private String overallRisk;
        private Double riskScore;
        private List<RiskFactor> riskFactors;
        private List<String> warnings;
    }
    
    /**
     * 风险因素
     */
    @Data
    public static class RiskFactor {
        private String factor;
        private String level;
        private Double weight;
        private String description;
    }
    
    /**
     * 治疗建议
     */
    @Data
    public static class TreatmentRecommendation {
        private String type;
        private String description;
        private String priority;
        private List<String> rationale;
    }
    
    /**
     * 分析结果
     */
    @Data
    public static class AnalysisResult {
        private TrendAnalysis trend;
        private AnomalyDetection anomaly;
        private ComparisonAnalysis comparison;
    }
    
    /**
     * 趋势分析
     */
    @Data
    public static class TrendAnalysis {
        private String indicator;
        private String trend;
        private Double slope;
        private String prediction;
        private List<DataPoint> dataPoints;
    }
    
    /**
     * 数据点
     */
    @Data
    public static class DataPoint {
        private String date;
        private Double value;
        private String status;
    }
    
    /**
     * 异常检测
     */
    @Data
    public static class AnomalyDetection {
        private Boolean hasAnomaly;
        private List<AnomalyItem> anomalies;
        private List<String> alerts;
    }
    
    /**
     * 异常项
     */
    @Data
    public static class AnomalyItem {
        private String indicator;
        private String date;
        private Double value;
        private String expectedRange;
        private String severity;
        private String description;
    }
    
    /**
     * 对比分析
     */
    @Data
    public static class ComparisonAnalysis {
        private String baseline;
        private List<ComparisonItem> comparisons;
    }
    
    /**
     * 对比项
     */
    @Data
    public static class ComparisonItem {
        private String indicator;
        private Double currentValue;
        private Double baselineValue;
        private Double changePercent;
        private String status;
    }
    
    /**
     * 错误恢复建议
     */
    @Data
    public static class RecoverySuggestion {
        private String type;
        private String message;
        private List<String> actions;
        private Boolean retryable;
        private Integer retryDelayMs;
    }
    
    /**
     * 创建成功响应
     */
    public static AiServiceResponse success(String requestId, ResponseData data) {
        AiServiceResponse response = new AiServiceResponse();
        response.setStatus("success");
        response.setCode(200);
        response.setMessage("AI分析成功");
        response.setRequestId(requestId);
        response.setData(data);
        return response;
    }
    
    /**
     * 创建错误响应
     */
    public static AiServiceResponse error(String requestId, Integer code, String message, RecoverySuggestion recovery) {
        AiServiceResponse response = new AiServiceResponse();
        response.setStatus("error");
        response.setCode(code);
        response.setMessage(message);
        response.setRequestId(requestId);
        response.setRecovery(recovery);
        return response;
    }
    
    /**
     * 创建超时响应
     */
    public static AiServiceResponse timeout(String requestId) {
        RecoverySuggestion recovery = new RecoverySuggestion();
        recovery.setType("timeout");
        recovery.setMessage("AI服务响应超时");
        recovery.setRetryable(true);
        recovery.setRetryDelayMs(5000);
        recovery.setActions(List.of("稍后重试", "减少分析数据量", "联系管理员"));
        
        return error(requestId, 503, "AI服务响应超时，请稍后重试", recovery);
    }
}
