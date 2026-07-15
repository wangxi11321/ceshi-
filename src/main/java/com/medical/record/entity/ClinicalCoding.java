package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 临床编码实体类
 * 对应临床编码SQL查询结果
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class ClinicalCoding implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 首页序号
     */
    private String syxh;

    /**
     * 病历号
     */
    private String blh;

    /**
     * 患者姓名
     */
    private String hzxm;

    /**
     * 诊断类型
     * 0-主要诊断，其他-其他诊断
     */
    private String zdlx;

    /**
     * 诊断代码
     */
    private String zddm;

    /**
     * 诊断名称
     */
    private String zdmc;

    /**
     * 入院日期
     */
    private String ryrq;

    /**
     * 出院日期
     */
    private String cyrq;
}
