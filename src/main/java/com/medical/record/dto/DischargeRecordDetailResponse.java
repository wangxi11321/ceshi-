package com.medical.record.dto;

import lombok.Data;

/**
 * 出院记录详细信息响应DTO
 * <p>
 * 包含完整的出院记录信息，各字段通过DLDM代码标识
 * 注意：患者基本信息、住院信息、医护人员信息已通过其他系统维护，本接口不再重复返回
 * <p>
 * 文档版本：v1.2
 * 最后更新：2026-03-27
 *
 * @author System
 * @version 1.0.0
 */
@Data
public class DischargeRecordDetailResponse {

    /**
     * 模板ID
     * 回传的模板ID，用于区分不同的病历文书格式
     */
    private String template_id;

    /**
     * 首页序号（SYXH）
     * 回传的首页序号，住院首页的唯一流水号
     */
    private String syxh;

    /**
     * 住院简要病史
     * DLDM代码：DLDM.104
     */
    private DldmField brief_history;

    /**
     * 辅助检查
     * DLDM代码：DLDM.441
     */
    private DldmField auxiliary_exams;

    /**
     * 入院诊断
     * DLDM代码：DLDM.558
     */
    private DldmField admission_diag;

    /**
     * 诊疗经过
     * DLDM代码：DLDM.368
     */
    private DldmField treatment_course;

    /**
     * 出院情况
     * DLDM代码：DLDM.342
     */
    private DldmField discharge_condition;

    /**
     * 出院时症状与体征
     * DLDM代码：DLDM.342.1
     */
    private DldmField discharge_symptoms_signs;

    /**
     * 出院医嘱
     * DLDM代码：DLDM.581
     */
    private DldmField discharge_advice;
}
