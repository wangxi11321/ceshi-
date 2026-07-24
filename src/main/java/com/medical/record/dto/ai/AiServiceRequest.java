package com.medical.record.dto.ai;

import java.util.List;
import java.util.Map;

public class AiServiceRequest {
    
    private String requestId;
    private String syxh;
    private String requestType;
    private PatientData patientData;
    private AnalysisParameters parameters;
    private Integer timeoutMs = 30000;
    private Map<String, Object> context;

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getSyxh() { return syxh; }
    public void setSyxh(String syxh) { this.syxh = syxh; }
    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }
    public PatientData getPatientData() { return patientData; }
    public void setPatientData(PatientData patientData) { this.patientData = patientData; }
    public AnalysisParameters getParameters() { return parameters; }
    public void setParameters(AnalysisParameters parameters) { this.parameters = parameters; }
    public Integer getTimeoutMs() { return timeoutMs; }
    public void setTimeoutMs(Integer timeoutMs) { this.timeoutMs = timeoutMs; }
    public Map<String, Object> getContext() { return context; }
    public void setContext(Map<String, Object> context) { this.context = context; }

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

        public String getSyxh() { return syxh; }
        public void setSyxh(String syxh) { this.syxh = syxh; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
        public String getAdmissionDate() { return admissionDate; }
        public void setAdmissionDate(String admissionDate) { this.admissionDate = admissionDate; }
        public String getDischargeDate() { return dischargeDate; }
        public void setDischargeDate(String dischargeDate) { this.dischargeDate = dischargeDate; }
        public List<String> getDiagnoses() { return diagnoses; }
        public void setDiagnoses(List<String> diagnoses) { this.diagnoses = diagnoses; }
        public List<String> getSymptoms() { return symptoms; }
        public void setSymptoms(List<String> symptoms) { this.symptoms = symptoms; }
        public List<ExamItem> getExamResults() { return examResults; }
        public void setExamResults(List<ExamItem> examResults) { this.examResults = examResults; }
        public List<MedicationItem> getMedications() { return medications; }
        public void setMedications(List<MedicationItem> medications) { this.medications = medications; }
        public String getMedicalHistory() { return medicalHistory; }
        public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }
    }

    public static class ExamItem {
        private String itemName;
        private String value;
        private String unit;
        private String referenceRange;
        private String examDate;

        public String getItemName() { return itemName; }
        public void setItemName(String itemName) { this.itemName = itemName; }
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
        public String getReferenceRange() { return referenceRange; }
        public void setReferenceRange(String referenceRange) { this.referenceRange = referenceRange; }
        public String getExamDate() { return examDate; }
        public void setExamDate(String examDate) { this.examDate = examDate; }
    }

    public static class MedicationItem {
        private String drugName;
        private String dosage;
        private String frequency;
        private String startDate;
        private String endDate;

        public String getDrugName() { return drugName; }
        public void setDrugName(String drugName) { this.drugName = drugName; }
        public String getDosage() { return dosage; }
        public void setDosage(String dosage) { this.dosage = dosage; }
        public String getFrequency() { return frequency; }
        public void setFrequency(String frequency) { this.frequency = frequency; }
        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) { this.startDate = startDate; }
        public String getEndDate() { return endDate; }
        public void setEndDate(String endDate) { this.endDate = endDate; }
    }

    public static class AnalysisParameters {
        private String analysisType;
        private String timeRange;
        private List<String> indicators;
        private Double threshold;
        private Boolean includeTrend;
        private Boolean includeAnomaly;

        public String getAnalysisType() { return analysisType; }
        public void setAnalysisType(String analysisType) { this.analysisType = analysisType; }
        public String getTimeRange() { return timeRange; }
        public void setTimeRange(String timeRange) { this.timeRange = timeRange; }
        public List<String> getIndicators() { return indicators; }
        public void setIndicators(List<String> indicators) { this.indicators = indicators; }
        public Double getThreshold() { return threshold; }
        public void setThreshold(Double threshold) { this.threshold = threshold; }
        public Boolean getIncludeTrend() { return includeTrend; }
        public void setIncludeTrend(Boolean includeTrend) { this.includeTrend = includeTrend; }
        public Boolean getIncludeAnomaly() { return includeAnomaly; }
        public void setIncludeAnomaly(Boolean includeAnomaly) { this.includeAnomaly = includeAnomaly; }
    }
}