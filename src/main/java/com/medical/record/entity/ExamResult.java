package com.medical.record.entity;

import java.io.Serializable;

public class ExamResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private String specimenType;
    private String examItemsMem;
    private String syxh;
    private String patId;
    private String itemCName;
    private String itemEName;
    private String itemUnit;
    private String examResult;
    private String valueFlag;
    private String referPrint;
    private String approveDate;
    private String reportType;
    private String jyjg1;
    private String jyjg2;
    private String jyjg3;
    private String jyjg4;
    private String jyjg5;

    public String getSpecimenType() {
        return specimenType;
    }

    public void setSpecimenType(String specimenType) {
        this.specimenType = specimenType;
    }

    public String getExamItemsMem() {
        return examItemsMem;
    }

    public void setExamItemsMem(String examItemsMem) {
        this.examItemsMem = examItemsMem;
    }

    public String getSyxh() {
        return syxh;
    }

    public void setSyxh(String syxh) {
        this.syxh = syxh;
    }

    public String getPatId() {
        return patId;
    }

    public void setPatId(String patId) {
        this.patId = patId;
    }

    public String getItemCName() {
        return itemCName;
    }

    public void setItemCName(String itemCName) {
        this.itemCName = itemCName;
    }

    public String getItemEName() {
        return itemEName;
    }

    public void setItemEName(String itemEName) {
        this.itemEName = itemEName;
    }

    public String getItemUnit() {
        return itemUnit;
    }

    public void setItemUnit(String itemUnit) {
        this.itemUnit = itemUnit;
    }

    public String getExamResult() {
        StringBuilder result = new StringBuilder();
        if (jyjg4 == null || jyjg4.trim().isEmpty()) {
            result.append(jyjg1 + jyjg2);
            if (itemUnit != null && !itemUnit.trim().isEmpty()) {
                result.append(itemUnit);
            }
        } else {
            result.append(jyjg3 + jyjg4);
            if (itemUnit != null && !itemUnit.trim().isEmpty()) {
                result.append(itemUnit);
            }
        }
        return result.toString();
    }

    public void setExamResult(String examResult) {
        this.examResult = examResult;
    }

    public String getValueFlag() {
        return valueFlag;
    }

    public void setValueFlag(String valueFlag) {
        this.valueFlag = valueFlag;
    }

    public String getReferPrint() {
        return referPrint;
    }

    public void setReferPrint(String referPrint) {
        this.referPrint = referPrint;
    }

    public String getApproveDate() {
        return approveDate;
    }

    public void setApproveDate(String approveDate) {
        this.approveDate = approveDate;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getJyjg1() {
        return jyjg1;
    }

    public void setJyjg1(String jyjg1) {
        this.jyjg1 = jyjg1;
    }

    public String getJyjg2() {
        return jyjg2;
    }

    public void setJyjg2(String jyjg2) {
        this.jyjg2 = jyjg2;
    }

    public String getJyjg3() {
        return jyjg3;
    }

    public void setJyjg3(String jyjg3) {
        this.jyjg3 = jyjg3;
    }

    public String getJyjg4() {
        return jyjg4;
    }

    public void setJyjg4(String jyjg4) {
        this.jyjg4 = jyjg4;
    }

    public String getJyjg5() {
        return jyjg5;
    }

    public void setJyjg5(String jyjg5) {
        this.jyjg5 = jyjg5;
    }
}