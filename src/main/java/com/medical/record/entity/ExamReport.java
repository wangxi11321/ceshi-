package com.medical.record.entity;

import java.io.Serializable;

public class ExamReport implements Serializable {

    private static final long serialVersionUID = 1L;

    private String reportId;
    private String examType;
    private String examName;
    private String examDate;
    private String result;
    private String referenceRange;
    private String status;

    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }
    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }
    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }
    public String getExamDate() { return examDate; }
    public void setExamDate(String examDate) { this.examDate = examDate; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getReferenceRange() { return referenceRange; }
    public void setReferenceRange(String referenceRange) { this.referenceRange = referenceRange; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}