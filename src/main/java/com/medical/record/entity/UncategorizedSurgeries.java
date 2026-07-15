package com.medical.record.entity;


import lombok.Data;


/**
 * 未归档手术
 */
@Data
public class UncategorizedSurgeries {

     private static final long serialVersionUID = 1L;

    /**
     * 患者首页序号
     */
    private String syxh;


    /**
     * 患者病历号
     */
    private String blh;

    /**
     * 手术代码
     */
    private String ssdm;

    /**
     * 手术名称
     */
    private String ssmc;

    /**
     * 备注
     */
    private String memo;

    /**
     * 登记日期
     */
    private String djrq;

    /**
     * 麻醉名称
     */
    private String mzmc;

    /**
     * 等级名称
     */
    private String djmc;




}
