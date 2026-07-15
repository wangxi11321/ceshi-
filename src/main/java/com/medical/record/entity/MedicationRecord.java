package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 用药记录实体类
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class MedicationRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private String drugName;
    private String dosage;
    private String frequency;
    private String startDate;
    private String endDate;
    private String status;
}
