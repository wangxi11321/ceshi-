package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 病案ID实体类
 * 对应C#中的BaId查询结果
 * 数据通过SQL语句进行管理和查询获取
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class BaId implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 首页序号
     */
    private String syxh;

    /**
     * 病历号
     */
    private String blh;
}