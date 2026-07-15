package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 诊疗记录摘要实体类
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class MedicalRecordSummary implements Serializable {

    private static final long serialVersionUID = 1L;

    private String recordId;
    private String recordType;
    private String recordDate;
    private String summary;
    private String doctor;
    private String department;
}
