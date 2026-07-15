package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 电子病历记录实体类
 * 对应C#中的EmrRecord类
 * 数据通过SQL语句进行管理和查询获取
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class EmrRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 首页序号
     */
    private String syxh;

    /**
     * 患者姓名
     */
    private String hzxm;

    /**
     * 科室名称
     */
    private String ksmc;

    /**
     * 文件结构名称
     */
    private String wjjgmc;

    /**
     * 病历文本内容
     */
    private String wbnr;

    /**
     * 模板名称
     */
    private String mbkmc;
}