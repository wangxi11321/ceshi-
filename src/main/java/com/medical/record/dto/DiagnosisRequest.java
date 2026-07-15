package com.medical.record.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 诊断信息请求DTO
 * 对应接口文档中的请求参数
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class DiagnosisRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 首页序号
     * 无特殊字符，长度 ≤ 30
     */
    private String syxh;
}
