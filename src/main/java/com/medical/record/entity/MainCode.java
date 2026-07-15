package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 主要编码实体类
 * 对应C#中的MainCode类
 * 数据通过SQL语句进行管理和查询获取
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class MainCode implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 首页序号
     */
    private String syxh;

    /**
     * 病案号
     */
    private String bah;

    /**
     * 标记 (0:主要诊断, 1:其他诊断, 2:病理诊断)
     */
    private Integer flag;

    /**
     * 编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * 排序
     */
    private Integer ord;

    /**
     * 编码类型
     */
    private Integer codeType;

    /**
     * 类型名称
     */
    private String typeName;

    /**
     * 编码名称
     */
    private String codeName;
}