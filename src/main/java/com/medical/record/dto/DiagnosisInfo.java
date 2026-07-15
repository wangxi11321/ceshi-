package com.medical.record.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 诊断信息DTO
 * 包含疾病编码和名称
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class DiagnosisInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 疾病编码（如 ICD-10 或扩展码，例：A41.900x003）
     */
    private String code;

    /**
     * 疾病中文名称
     */
    private String name;

    /**
     * 构造函数
     */
    public DiagnosisInfo() {
    }

    /**
     * 构造函数
     * 
     * @param code 疾病编码
     * @param name 疾病名称
     */
    public DiagnosisInfo(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
