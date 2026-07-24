package com.medical.record.entity;

import java.io.Serializable;

public class TripleCodingCompareResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private String syxh;
    private String bah;
    private String outdate;
    private String aiPredictionCode;
    private String aiPredictionName;
    private String clinicalCode;
    private String clinicalName;
    private String reviewCode;
    private String reviewName;
    private Boolean aiVsClinicalMatch;
    private Boolean aiVsReviewMatch;
    private Boolean clinicalVsReviewMatch;

    public String getSyxh() { return syxh; }
    public void setSyxh(String syxh) { this.syxh = syxh; }
    public String getBah() { return bah; }
    public void setBah(String bah) { this.bah = bah; }
    public String getOutdate() { return outdate; }
    public void setOutdate(String outdate) { this.outdate = outdate; }
    public String getAiPredictionCode() { return aiPredictionCode; }
    public void setAiPredictionCode(String aiPredictionCode) { this.aiPredictionCode = aiPredictionCode; }
    public String getAiPredictionName() { return aiPredictionName; }
    public void setAiPredictionName(String aiPredictionName) { this.aiPredictionName = aiPredictionName; }
    public String getClinicalCode() { return clinicalCode; }
    public void setClinicalCode(String clinicalCode) { this.clinicalCode = clinicalCode; }
    public String getClinicalName() { return clinicalName; }
    public void setClinicalName(String clinicalName) { this.clinicalName = clinicalName; }
    public String getReviewCode() { return reviewCode; }
    public void setReviewCode(String reviewCode) { this.reviewCode = reviewCode; }
    public String getReviewName() { return reviewName; }
    public void setReviewName(String reviewName) { this.reviewName = reviewName; }
    public Boolean getAiVsClinicalMatch() { return aiVsClinicalMatch; }
    public void setAiVsClinicalMatch(Boolean aiVsClinicalMatch) { this.aiVsClinicalMatch = aiVsClinicalMatch; }
    public Boolean getAiVsReviewMatch() { return aiVsReviewMatch; }
    public void setAiVsReviewMatch(Boolean aiVsReviewMatch) { this.aiVsReviewMatch = aiVsReviewMatch; }
    public Boolean getClinicalVsReviewMatch() { return clinicalVsReviewMatch; }
    public void setClinicalVsReviewMatch(Boolean clinicalVsReviewMatch) { this.clinicalVsReviewMatch = clinicalVsReviewMatch; }
}