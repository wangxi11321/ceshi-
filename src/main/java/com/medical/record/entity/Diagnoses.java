package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 诊断实体类
 * 对应C#中的Diagnoses类
 * 数据通过SQL语句进行管理和查询获取
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class Diagnoses implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主要诊断
     */
    private MainCode main;

    /**
     * 其他诊断
     */
    private List<MainCode> others;

    /**
     * 病理诊断
     */
    private List<MainCode> pathologys;
}