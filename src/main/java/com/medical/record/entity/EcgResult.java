package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 心电图结果实体类
 *
 * @author 系统生成
 */
@Data
public class EcgResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 索引号（syxh）
     */
    private String syxh;


    /**
     * 检查项目名称
     */
    private String reportName;


    /**
     * 检查日期
     */
    private String applyDate;

    /**
     * 诊断结果
     */
    private String diagnosticResult;

    /**
     * 报告描述（bgfbs）
     */
    private String reportDescription;
}
