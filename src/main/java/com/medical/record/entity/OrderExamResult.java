package com.medical.record.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * HIS医嘱检验报告实体类 (orderDb/THIS4)
 * 从 ZY_BRSYK + VW_YS_REPORT + VW_SF_YJJGK + SF_YS_REPORT_CLASS 联合查询
 * 对应 LIS 类型检验报告
 *
 * @author System
 * @version 1.0.0
 */
@Data
public class OrderExamResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 首页序号
     */
    private String syxh;

    /**
     * 报告号 (repno)
     */
    private String repno;

    /**
     * 报告类别名称 (replbmc) -> 对应检验项目名
     */
    private String replbmc;

    /**
     * 报告日期 (reprq)
     */
    private String reprq;

    /**
     * 项目代码 (xmdm)
     */
    private String xmdm;

    /**
     * 项目名称 (xmmc)
     */
    private String xmmc;

    /**
     * 项目结果 (xmjg)
     */
    private String xmjg;

    /**
     * 项目单位 (xmdw)
     */
    private String xmdw;

    /**
     * 结果参考值 (jgckz)
     */
    private String jgckz;

    /**
     * 高低标志 (gdbz)
     */
    private String gdbz;

}
