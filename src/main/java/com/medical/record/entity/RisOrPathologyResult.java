package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 检查或病理结果实体类
 * 对应C#中的risOrPathologyResult类
 * 数据通过SQL语句进行管理和查询获取
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class RisOrPathologyResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 项目名称
     */
    private String itemName;

    /**
     * 项目结果
     */
    private String itemResult;
}