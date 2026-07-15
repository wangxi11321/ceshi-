package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 检查结果实体类
 * 对应C#中的RisResults类
 * 数据通过SQL语句进行管理和查询获取
 *
 * @author System
 * @version 1.0.0
 */
@Data
public class RisResults implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 患者ID
     */
    private String patId;

    /**
     * 项目名称
     */
    private String itemName;

    /**
     * 检查部位
     */
    private String checkPart;

    /**
     * 检查结果
     */
    private String itemResult;

    /**
     * 报告时间
     */
    private String reportTime;

    /**
     * 检查所见
     */
    private String checkView;

}
