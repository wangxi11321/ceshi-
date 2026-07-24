package com.medical.record.dto;

import java.util.List;
import java.util.Map;

public class PatientInfoResponse {
    
    private String syxh;
    private String blh;
    private String name;
    private String gender;
    private Integer age;
    private String birthDate;
    private String idCardMasked;
    private String admissionDate;
    private String dischargeDate;
    private String admissionDepartment;
    private String dischargeDepartment;
    private Integer hospitalDays;
    private List<String> admissionDiagnoses;
    private List<String> dischargeDiagnoses;
    private String primaryDiagnosis;
    private List<ProcedureInfo> procedures;
    private AiDiagnosisInfo aiDiagnosis;
    private TreatmentPlan treatmentPlan;
    private List<MedicationRecord> medications;
    private List<ExamSummary> examSummaries;
    private String patientStatus;
    private String updateTime;

    public String getSyxh() { return syxh; }
    public void setSyxh(String syxh) { this.syxh = syxh; }
    public String getBlh() { return blh; }
    public void setBlh(String blh) { this.blh = blh; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getBirthDate() { return birthDate; }
    public void setBirthDate(String birthDate) { this.birthDate = birthDate; }
    public String getIdCardMasked() { return idCardMasked; }
    public void setIdCardMasked(String idCardMasked) { this.idCardMasked = idCardMasked; }
    public String getAdmissionDate() { return admissionDate; }
    public void setAdmissionDate(String admissionDate) { this.admissionDate = admissionDate; }
    public String getDischargeDate() { return dischargeDate; }
    public void setDischargeDate(String dischargeDate) { this.dischargeDate = dischargeDate; }
    public String getAdmissionDepartment() { return admissionDepartment; }
    public void setAdmissionDepartment(String admissionDepartment) { this.admissionDepartment = admissionDepartment; }
    public String getDischargeDepartment() { return dischargeDepartment; }
    public void setDischargeDepartment(String dischargeDepartment) { this.dischargeDepartment = dischargeDepartment; }
    public Integer getHospitalDays() { return hospitalDays; }
    public void setHospitalDays(Integer hospitalDays) { this.hospitalDays = hospitalDays; }
    public List<String> getAdmissionDiagnoses() { return admissionDiagnoses; }
    public void setAdmissionDiagnoses(List<String> admissionDiagnoses) { this.admissionDiagnoses = admissionDiagnoses; }
    public List<String> getDischargeDiagnoses() { return dischargeDiagnoses; }
    public void setDischargeDiagnoses(List<String> dischargeDiagnoses) { this.dischargeDiagnoses = dischargeDiagnoses; }
    public String getPrimaryDiagnosis() { return primaryDiagnosis; }
    public void setPrimaryDiagnosis(String primaryDiagnosis) { this.primaryDiagnosis = primaryDiagnosis; }
    public List<ProcedureInfo> getProcedures() { return procedures; }
    public void setProcedures(List<ProcedureInfo> procedures) { this.procedures = procedures; }
    public AiDiagnosisInfo getAiDiagnosis() { return aiDiagnosis; }
    public void setAiDiagnosis(AiDiagnosisInfo aiDiagnosis) { this.aiDiagnosis = aiDiagnosis; }
    public TreatmentPlan getTreatmentPlan() { return treatmentPlan; }
    public void setTreatmentPlan(TreatmentPlan treatmentPlan) { this.treatmentPlan = treatmentPlan; }
    public List<MedicationRecord> getMedications() { return medications; }
    public void setMedications(List<MedicationRecord> medications) { this.medications = medications; }
    public List<ExamSummary> getExamSummaries() { return examSummaries; }
    public void setExamSummaries(List<ExamSummary> examSummaries) { this.examSummaries = examSummaries; }
    public String getPatientStatus() { return patientStatus; }
    public void setPatientStatus(String patientStatus) { this.patientStatus = patientStatus; }
    public String getUpdateTime() { return updateTime; }
    public void setUpdateTime(String updateTime) { this.updateTime = updateTime; }

    public static class ProcedureInfo {
        private String code;
        private String name;
        private String date;
        private String status;

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class AiDiagnosisInfo {
        private String diagnosisSuggestion;
        private Double confidence;
        private List<String> evidence;
        private List<String> differentialDiagnoses;
        private String riskLevel;
        private String analysisTime;

        public String getDiagnosisSuggestion() { return diagnosisSuggestion; }
        public void setDiagnosisSuggestion(String diagnosisSuggestion) { this.diagnosisSuggestion = diagnosisSuggestion; }
        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }
        public List<String> getEvidence() { return evidence; }
        public void setEvidence(List<String> evidence) { this.evidence = evidence; }
        public List<String> getDifferentialDiagnoses() { return differentialDiagnoses; }
        public void setDifferentialDiagnoses(List<String> differentialDiagnoses) { this.differentialDiagnoses = differentialDiagnoses; }
        public String getRiskLevel() { return riskLevel; }
        public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
        public String getAnalysisTime() { return analysisTime; }
        public void setAnalysisTime(String analysisTime) { this.analysisTime = analysisTime; }
    }

    public static class TreatmentPlan {
        private String planId;
        private String description;
        private List<String> goals;
        private List<String> interventions;
        private String expectedOutcome;
        private String startDate;
        private String endDate;
        private String status;

        public String getPlanId() { return planId; }
        public void setPlanId(String planId) { this.planId = planId; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public List<String> getGoals() { return goals; }
        public void setGoals(List<String> goals) { this.goals = goals; }
        public List<String> getInterventions() { return interventions; }
        public void setInterventions(List<String> interventions) { this.interventions = interventions; }
        public String getExpectedOutcome() { return expectedOutcome; }
        public void setExpectedOutcome(String expectedOutcome) { this.expectedOutcome = expectedOutcome; }
        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) { this.startDate = startDate; }
        public String getEndDate() { return endDate; }
        public void setEndDate(String endDate) { this.endDate = endDate; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class MedicationRecord {
        private String drugName;
        private String dosage;
        private String frequency;
        private String route;
        private String startDate;
        private String endDate;
        private String status;

        public String getDrugName() { return drugName; }
        public void setDrugName(String drugName) { this.drugName = drugName; }
        public String getDosage() { return dosage; }
        public void setDosage(String dosage) { this.dosage = dosage; }
        public String getFrequency() { return frequency; }
        public void setFrequency(String frequency) { this.frequency = frequency; }
        public String getRoute() { return route; }
        public void setRoute(String route) { this.route = route; }
        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) { this.startDate = startDate; }
        public String getEndDate() { return endDate; }
        public void setEndDate(String endDate) { this.endDate = endDate; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class ExamSummary {
        private String examType;
        private String examName;
        private String examDate;
        private String result;
        private String status;

        public String getExamType() { return examType; }
        public void setExamType(String examType) { this.examType = examType; }
        public String getExamName() { return examName; }
        public void setExamName(String examName) { this.examName = examName; }
        public String getExamDate() { return examDate; }
        public void setExamDate(String examDate) { this.examDate = examDate; }
        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}