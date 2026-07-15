package com.medical.record.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PredictRequest {

    @JsonProperty("case")
    private CaseCoding caseData;

    @JsonProperty("include-discharge-diagnosis")
    private  boolean includeDischargeDiagnosis;
    @JsonProperty("temperature")
    private double temperature;
    @JsonProperty("max-tokens")
    private int maxTokens;
}
