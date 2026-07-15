package com.medical.record.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 出院记录响应DTO类
 * 用于接收Python服务返回的出院记录数据
 */
@Data
public class DischargeRecordResponse {
    /**
     * 操作是否成功
     */
    @JsonProperty("success")
    private Boolean success;

    /**
     * 住院简要病史
     */
    @JsonProperty("brief_history")
    private String briefHistory;

    /**
     * 诊疗经过
     */
    @JsonProperty("treatment_course")
    private String treatmentCourse;

    /**
     * 出院情况
     */
    @JsonProperty("discharge_condition")
    private String dischargeCondition;

    /**
     * 出院医嘱
     */
    @JsonProperty("discharge_symptoms_signs")
    private String dischargeSymptomsSigns;

    /**
     * 出院医嘱
     */
    @JsonProperty("discharge_instructions")
    private String dischargeInstructions;

    /**
     * 错误信息
     */
    @JsonProperty("error")
    private String error;

    /**
     * 耗时（秒）
     */
    @JsonProperty("time_cost")
    private Double timeCost;
}
