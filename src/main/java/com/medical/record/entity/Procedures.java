package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 手术操作实体类
 * 对应C#中的Procedures类
 * 数据通过SQL语句进行管理和查询获取
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class Procedures implements Serializable {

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
     * 日期
     */
    private String date;

    /**
     * 编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * 级别
     */
    private String level;

    /**
     * 级别代码
     */
    private String djdm;

    /**
     * 排序
     */
    private String ord;

    /**
     * 类型排序
     */
    private String typeord;

    /**
     * 备注
     */
    private String memo;

    /**
     * 操作类型
     */
    private String operType;
}