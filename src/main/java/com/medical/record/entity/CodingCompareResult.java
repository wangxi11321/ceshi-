package com.medical.record.entity;

import java.io.Serializable;

public class CodingCompareResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private String syxh;
    private String bah;
    private String outdate;
    private String clinicalCode;
    private String aiCode;
    private String clinicalName;
    private String aiName;
    private Boolean isMatch;

    public String getSyxh() { return syxh; }
    public void setSyxh(String syxh) { this.syxh = syxh; }
    public String getBah() { return bah; }
    public void setBah(String bah) { this.bah = bah; }
    public String getOutdate() { return outdate; }
    public void setOutdate(String outdate) { this.outdate = outdate; }
    public String getClinicalCode() { return clinicalCode; }
    public void setClinicalCode(String clinicalCode) { this.clinicalCode = clinicalCode; }
    public String getAiCode() { return aiCode; }
    public void setAiCode(String aiCode) { this.aiCode = aiCode; }
    public String getClinicalName() { return clinicalName; }
    public void setClinicalName(String clinicalName) { this.clinicalName = clinicalName; }
    public String getAiName() { return aiName; }
    public void setAiName(String aiName) { this.aiName = aiName; }
    public Boolean getIsMatch() { return isMatch; }
    public void setIsMatch(Boolean isMatch) { this.isMatch = isMatch; }
}