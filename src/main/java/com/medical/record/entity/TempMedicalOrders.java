package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 临时医嘱实体类
 * 对应C#中的tempMedicalOrders类
 * 数据通过SQL语句进行管理和查询获取
 *
 * @author System
 * @version 1.0.0
 */
@Data
public class TempMedicalOrders implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 患者ID
     */
    private String patId;


    /**
     * 医嘱时间
     */
    private String operationOrderTime;

    /**
     * 医嘱内容
     */
    private String operationOrderContent;
}
