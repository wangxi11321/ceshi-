package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 检验结果项实体类
 * 对应ExamResult表
 *
 * @author System
 * @version 1.0.0
 */
@Data
public class ExamResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 样本类型
     */
    private String specimenType;

    /**
     * 检验项目
     */
    private String examItemsMem;

    /**
     * 患者ID (syxh)
     */
    private String syxh;

    /**
     * 病历号 (blh)
     */
    private String patId;

    /**
     * 检验项中文
     */
    private String itemCName;

    /**
     * 检验项英文
     */
    private String itemEName;

    /**
     * 单位 (dw)
     */
    private String itemUnit;

    /**
     * 检验结果
     */
    private String examResult;

    /**
     * 异常标志 (ycbz)
     */
    private String valueFlag;

    /**
     * 参考值
     */
    private String referPrint;

    /**
     * 审核日期
     */
    private String approveDate;

    /**
     * 报告类型,住院、门诊
     */
    private String reportType;

    private String jyjg1;
    private String jyjg2;
    private String jyjg3;
    private String jyjg4;
    private String jyjg5;

    /**
     * 获取拼接后的检验结果
     * 格式: jyjg1 + itemUnit + "," + jyjg2 + "," + jyjg3 + "," + jyjg4 + "," + jyjg5
     *
     * @return 拼接后的检验结果字符串
     */
    public String getExamResult() {
        StringBuilder result = new StringBuilder();

//        if (jyjg1 != null && !jyjg1.trim().isEmpty()) {
//            result.append(jyjg1+jyjg2);
//            if (itemUnit != null && !itemUnit.trim().isEmpty()) {
//                result.append(itemUnit);
//            }
//        }
//
//        if (jyjg2 != null && !jyjg2.trim().isEmpty()) {
//            result.append(";").append(jyjg2);
//        }
//
//        if (jyjg3 != null && !jyjg3.trim().isEmpty()) {
//            result.append(";").append(jyjg3);
//        }

        if (jyjg4 == null || jyjg4.trim().isEmpty()) {
            result.append(jyjg1 + jyjg2);
            if (itemUnit != null && !itemUnit.trim().isEmpty()) {
                result.append(itemUnit);
            }
        } else {
            result.append(jyjg3 + jyjg4);
            if (itemUnit != null && !itemUnit.trim().isEmpty()) {
                result.append(itemUnit);
            }
        }

//        if (jyjg5 != null && !jyjg5.trim().isEmpty()) {
//            result.append(";").append(jyjg5);
//        }

        return result.toString();
    }

}
