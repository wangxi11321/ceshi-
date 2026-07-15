package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 编码对比结果实体类
 * 用于存储临床编码和AI编码的对比结果
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class CodingCompareResult implements Serializable {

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
     * 临床诊断代码
     */
    private String clinicalCode;

    /**
     * AI诊断代码
     */
    private String aiCode;

    /**
     * 临床诊断名称
     */
    private String clinicalName;

    /**
     * AI诊断名称
     */
    private String aiName;

    /**
     * 是否一致
     */
    private Boolean isMatch;
}
