package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * AI编码实体类
 * 对应AI编码SQL查询结果
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class AiCoding implements Serializable {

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
     * 编码类型
     * 2-出院诊断，7-病理诊断
     */
    private Integer codeType;

    /**
     * 类型名称
     * 出院诊断/病理诊断
     */
    private String typeName;

    /**
     * 编码名称
     * 主要诊断/其他诊断
     */
    private String codeName;

    /**
     * 标识
     * 31-主要诊断，32-其他诊断
     */
    private Integer flag;

    /**
     * 排序
     */
    private Integer ord;

    /**
     * 编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;
}
