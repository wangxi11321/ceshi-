package com.medical.record.entity;

import java.io.Serializable;

public class MedicalRecordSummary implements Serializable {

    private static final long serialVersionUID = 1L;

    private String recordId;
    private String recordType;
    private String recordDate;
    private String summary;
    private String doctor;
    private String department;

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }
    public String getRecordType() { return recordType; }
    public void setRecordType(String recordType) { this.recordType = recordType; }
    public String getRecordDate() { return recordDate; }
    public void setRecordDate(String recordDate) { this.recordDate = recordDate; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getDoctor() { return doctor; }
    public void setDoctor(String doctor) { this.doctor = doctor; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}