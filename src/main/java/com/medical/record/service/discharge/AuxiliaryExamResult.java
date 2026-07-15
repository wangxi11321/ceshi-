package com.medical.record.service.discharge;

/**
 * 辅助检查结果容器
 * 检验、检查(RIS)、心电图各自独立格式化段落
 *
 * @author System
 * @version 1.0.0
 */
public class AuxiliaryExamResult {

    /** 检验报告文本 */
    private String examText;

    /** 检查报告文本（RIS影像） */
    private String inspectionText;

    /** 心电图报告文本 */
    private String ecgText;

    public String getExamText() {
        return examText;
    }

    public void setExamText(String examText) {
        this.examText = examText;
    }

    public String getInspectionText() {
        return inspectionText;
    }

    public void setInspectionText(String inspectionText) {
        this.inspectionText = inspectionText;
    }

    public String getEcgText() {
        return ecgText;
    }

    public void setEcgText(String ecgText) {
        this.ecgText = ecgText;
    }

    public boolean isEmpty() {
        return examText == null && inspectionText == null && ecgText == null;
    }
}
