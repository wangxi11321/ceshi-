package com.medical.record.dto.ai;

import java.util.List;
import java.util.Map;

public class AiServiceResponse {
    
    private String status;
    private Integer code;
    private String message;
    private String requestId;
    private ResponseData data;
    private Long processingTimeMs;
    private RecoverySuggestion recovery;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getCode() { return code; }
    public void setCode(Integer code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public ResponseData getData() { return data; }
    public void setData(ResponseData data) { this.data = data; }
    public Long getProcessingTimeMs() { return processingTimeMs; }
    public void setProcessingTimeMs(Long processingTimeMs) { this.processingTimeMs = processingTimeMs; }
    public RecoverySuggestion getRecovery() { return recovery; }
    public void setRecovery(RecoverySuggestion recovery) { this.recovery = recovery; }

    public static class ResponseData {
        private String diagnosisSuggestion;
        private Double confidence;
        private List<String> evidence;
        private List<String> differentialDiagnoses;
        private RiskAssessment riskAssessment;
        private List<TreatmentRecommendation> recommendations;
        private AnalysisResult analysis;

        public String getDiagnosisSuggestion() { return diagnosisSuggestion; }
        public void setDiagnosisSuggestion(String diagnosisSuggestion) { this.diagnosisSuggestion = diagnosisSuggestion; }
        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }
        public List<String> getEvidence() { return evidence; }
        public void setEvidence(List<String> evidence) { this.evidence = evidence; }
        public List<String> getDifferentialDiagnoses() { return differentialDiagnoses; }
        public void setDifferentialDiagnoses(List<String> differentialDiagnoses) { this.differentialDiagnoses = differentialDiagnoses; }
        public RiskAssessment getRiskAssessment() { return riskAssessment; }
        public void setRiskAssessment(RiskAssessment riskAssessment) { this.riskAssessment = riskAssessment; }
        public List<TreatmentRecommendation> getRecommendations() { return recommendations; }
        public void setRecommendations(List<TreatmentRecommendation> recommendations) { this.recommendations = recommendations; }
        public AnalysisResult getAnalysis() { return analysis; }
        public void setAnalysis(AnalysisResult analysis) { this.analysis = analysis; }
    }

    public static class RiskAssessment {
        private String overallRisk;
        private Double riskScore;
        private List<RiskFactor> riskFactors;
        private List<String> warnings;

        public String getOverallRisk() { return overallRisk; }
        public void setOverallRisk(String overallRisk) { this.overallRisk = overallRisk; }
        public Double getRiskScore() { return riskScore; }
        public void setRiskScore(Double riskScore) { this.riskScore = riskScore; }
        public List<RiskFactor> getRiskFactors() { return riskFactors; }
        public void setRiskFactors(List<RiskFactor> riskFactors) { this.riskFactors = riskFactors; }
        public List<String> getWarnings() { return warnings; }
        public void setWarnings(List<String> warnings) { this.warnings = warnings; }
    }

    public static class RiskFactor {
        private String factor;
        private String level;
        private Double weight;
        private String description;

        public String getFactor() { return factor; }
        public void setFactor(String factor) { this.factor = factor; }
        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
        public Double getWeight() { return weight; }
        public void setWeight(Double weight) { this.weight = weight; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class TreatmentRecommendation {
        private String type;
        private String description;
        private String priority;
        private List<String> rationale;

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
        public List<String> getRationale() { return rationale; }
        public void setRationale(List<String> rationale) { this.rationale = rationale; }
    }

    public static class AnalysisResult {
        private TrendAnalysis trend;
        private AnomalyDetection anomaly;
        private ComparisonAnalysis comparison;

        public TrendAnalysis getTrend() { return trend; }
        public void setTrend(TrendAnalysis trend) { this.trend = trend; }
        public AnomalyDetection getAnomaly() { return anomaly; }
        public void setAnomaly(AnomalyDetection anomaly) { this.anomaly = anomaly; }
        public ComparisonAnalysis getComparison() { return comparison; }
        public void setComparison(ComparisonAnalysis comparison) { this.comparison = comparison; }
    }

    public static class TrendAnalysis {
        private String indicator;
        private String trend;
        private Double slope;
        private String prediction;
        private List<DataPoint> dataPoints;

        public String getIndicator() { return indicator; }
        public void setIndicator(String indicator) { this.indicator = indicator; }
        public String getTrend() { return trend; }
        public void setTrend(String trend) { this.trend = trend; }
        public Double getSlope() { return slope; }
        public void setSlope(Double slope) { this.slope = slope; }
        public String getPrediction() { return prediction; }
        public void setPrediction(String prediction) { this.prediction = prediction; }
        public List<DataPoint> getDataPoints() { return dataPoints; }
        public void setDataPoints(List<DataPoint> dataPoints) { this.dataPoints = dataPoints; }
    }

    public static class DataPoint {
        private String date;
        private Double value;
        private String status;

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public Double getValue() { return value; }
        public void setValue(Double value) { this.value = value; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class AnomalyDetection {
        private Boolean hasAnomaly;
        private List<AnomalyItem> anomalies;
        private List<String> alerts;

        public Boolean getHasAnomaly() { return hasAnomaly; }
        public void setHasAnomaly(Boolean hasAnomaly) { this.hasAnomaly = hasAnomaly; }
        public List<AnomalyItem> getAnomalies() { return anomalies; }
        public void setAnomalies(List<AnomalyItem> anomalies) { this.anomalies = anomalies; }
        public List<String> getAlerts() { return alerts; }
        public void setAlerts(List<String> alerts) { this.alerts = alerts; }
    }

    public static class AnomalyItem {
        private String indicator;
        private String date;
        private Double value;
        private String expectedRange;
        private String severity;
        private String description;

        public String getIndicator() { return indicator; }
        public void setIndicator(String indicator) { this.indicator = indicator; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public Double getValue() { return value; }
        public void setValue(Double value) { this.value = value; }
        public String getExpectedRange() { return expectedRange; }
        public void setExpectedRange(String expectedRange) { this.expectedRange = expectedRange; }
        public String getSeverity() { return severity; }
        public void setSeverity(String severity) { this.severity = severity; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class ComparisonAnalysis {
        private String baseline;
        private List<ComparisonItem> comparisons;

        public String getBaseline() { return baseline; }
        public void setBaseline(String baseline) { this.baseline = baseline; }
        public List<ComparisonItem> getComparisons() { return comparisons; }
        public void setComparisons(List<ComparisonItem> comparisons) { this.comparisons = comparisons; }
    }

    public static class ComparisonItem {
        private String indicator;
        private Double currentValue;
        private Double baselineValue;
        private Double changePercent;
        private String status;

        public String getIndicator() { return indicator; }
        public void setIndicator(String indicator) { this.indicator = indicator; }
        public Double getCurrentValue() { return currentValue; }
        public void setCurrentValue(Double currentValue) { this.currentValue = currentValue; }
        public Double getBaselineValue() { return baselineValue; }
        public void setBaselineValue(Double baselineValue) { this.baselineValue = baselineValue; }
        public Double getChangePercent() { return changePercent; }
        public void setChangePercent(Double changePercent) { this.changePercent = changePercent; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class RecoverySuggestion {
        private String type;
        private String message;
        private List<String> actions;
        private Boolean retryable;
        private Integer retryDelayMs;

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public List<String> getActions() { return actions; }
        public void setActions(List<String> actions) { this.actions = actions; }
        public Boolean getRetryable() { return retryable; }
        public void setRetryable(Boolean retryable) { this.retryable = retryable; }
        public Integer getRetryDelayMs() { return retryDelayMs; }
        public void setRetryDelayMs(Integer retryDelayMs) { this.retryDelayMs = retryDelayMs; }
    }

    public static AiServiceResponse success(String requestId, ResponseData data) {
        AiServiceResponse response = new AiServiceResponse();
        response.setStatus("success");
        response.setCode(200);
        response.setMessage("AI分析成功");
        response.setRequestId(requestId);
        response.setData(data);
        return response;
    }

    public static AiServiceResponse error(String requestId, Integer code, String message, RecoverySuggestion recovery) {
        AiServiceResponse response = new AiServiceResponse();
        response.setStatus("error");
        response.setCode(code);
        response.setMessage(message);
        response.setRequestId(requestId);
        response.setRecovery(recovery);
        return response;
    }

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