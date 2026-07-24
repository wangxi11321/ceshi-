package com.medical.record.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PredictRequest {

    @JsonProperty("case")
    private CaseCoding caseData;

    @JsonProperty("include-discharge-diagnosis")
    private boolean includeDischargeDiagnosis;

    @JsonProperty("temperature")
    private double temperature;

    @JsonProperty("max-tokens")
    private int maxTokens;

    public CaseCoding getCaseData() {
        return caseData;
    }

    public void setCaseData(CaseCoding caseData) {
        this.caseData = caseData;
    }

    public boolean isIncludeDischargeDiagnosis() {
        return includeDischargeDiagnosis;
    }

    public void setIncludeDischargeDiagnosis(boolean includeDischargeDiagnosis) {
        this.includeDischargeDiagnosis = includeDischargeDiagnosis;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(int maxTokens) {
        this.maxTokens = maxTokens;
    }
}