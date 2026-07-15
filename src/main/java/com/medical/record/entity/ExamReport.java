package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 检查报告实体类
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class ExamReport implements Serializable {

    private static final long serialVersionUID = 1L;

    private String reportId;
    private String examType;
    private String examName;
    private String examDate;
    private String result;
    private String referenceRange;
    private String status;
}
