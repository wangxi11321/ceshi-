package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 三方编码对比结果实体类
 * 用于存储AI预测、临床医生填写、人工审核三方的编码对比结果
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class TripleCodingCompareResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 首页序号
     */
    private String syxh;

    /**
     * 病案号
     */
    private String bah;

    private String outdate;

    /**
     * AI预测代码 (从medical_record_prediction表flag=0获取)
     */
    private String aiPredictionCode;

    /**
     * AI预测名称
     */
    private String aiPredictionName;

    /**
     * 临床医生填写代码 (从VW_BRZDQK表zdlx=0获取)
     */
    private String clinicalCode;

    /**
     * 临床医生填写名称
     */
    private String clinicalName;

    /**
     * 人工审核代码 (从vw_icde_yy表flag=31获取)
     */
    private String reviewCode;

    /**
     * 人工审核名称
     */
    private String reviewName;

    /**
     * AI预测与临床是否一致
     */
    private Boolean aiVsClinicalMatch;

    /**
     * AI预测与审核是否一致
     */
    private Boolean aiVsReviewMatch;

    /**
     * 临床与审核是否一致
     */
    private Boolean clinicalVsReviewMatch;
}
