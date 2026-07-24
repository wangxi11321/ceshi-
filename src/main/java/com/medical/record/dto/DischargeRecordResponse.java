package com.medical.record.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DischargeRecordResponse {

    @JsonProperty("success")
    private Boolean success;

    @JsonProperty("brief_history")
    private String briefHistory;

    @JsonProperty("treatment_course")
    private String treatmentCourse;

    @JsonProperty("discharge_condition")
    private String dischargeCondition;

    @JsonProperty("discharge_symptoms_signs")
    private String dischargeSymptomsSigns;

    @JsonProperty("discharge_instructions")
    private String dischargeInstructions;

    @JsonProperty("error")
    private String error;

    @JsonProperty("time_cost")
    private Double timeCost;

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getBriefHistory() {
        return briefHistory;
    }

    public void setBriefHistory(String briefHistory) {
        this.briefHistory = briefHistory;
    }

    public String getTreatmentCourse() {
        return treatmentCourse;
    }

    public void setTreatmentCourse(String treatmentCourse) {
        this.treatmentCourse = treatmentCourse;
    }

    public String getDischargeCondition() {
        return dischargeCondition;
    }

    public void setDischargeCondition(String dischargeCondition) {
        this.dischargeCondition = dischargeCondition;
    }

    public String getDischargeSymptomsSigns() {
        return dischargeSymptomsSigns;
    }

    public void setDischargeSymptomsSigns(String dischargeSymptomsSigns) {
        this.dischargeSymptomsSigns = dischargeSymptomsSigns;
    }

    public String getDischargeInstructions() {
        return dischargeInstructions;
    }

    public void setDischargeInstructions(String dischargeInstructions) {
        this.dischargeInstructions = dischargeInstructions;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public Double getTimeCost() {
        return timeCost;
    }

    public void setTimeCost(Double timeCost) {
        this.timeCost = timeCost;
    }
}