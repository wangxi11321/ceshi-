package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 患者实体类
 * 对应C#中的Patients类
 * 数据通过SQL语句进行管理和查询获取
 *
 * @author System
 * @version 1.0.0
 */
@Data
public class Patients implements Serializable {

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
     * 就诊ID
     */
    private String visitId;


    /**
     * 患者姓名
     */
    private String hzxm;

    /**
     * 性别
     */
    private String sex;

    /**
     * 出生日期
     */
    private String birth;

    /**
     * 科室代码
     */
    private String ksdm;

    /**
     * 病区代码
     */
    private String bqdm;

    /**
     * 入院日期
     */
    private String ryrq;

    /**
     * 入科日期
     */
    private String rqrq;

    /**
     * 出科日期
     */
    private String cqrq;

    /**
     * 出院日期
     */
    private String cyrq;

    /**
     * 虚岁年龄
     */
    private String xsnl;

    /**
     * 入院科室名称
     */
    private String ryksmc;

    /**
     * 出院科室名称
     */
    private String cyksmc;

    /**
     * 出院病区名称
     */
    private String bqmc;


    /**
     * 医生代码
     */
    private String ysdm;
}
