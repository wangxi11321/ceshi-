package com.medical.record.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

@TableName("prediction_log")
public class PredictionLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("syxh")
    private String syxh;

    @TableField("blh")
    private String blh;

    @TableField("patient_name")
    private String patientName;

    @TableField("sex")
    private String sex;

    @TableField("age")
    private String age;

    @TableField("ryksmc")
    private String ryksmc;

    @TableField("cyksmc")
    private String cyksmc;

    @TableField("ryrq")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime ryrq;

    @TableField("cyrq")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime cyrq;

    @TableField("request_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime requestTime;

    @TableField("request_params")
    private String requestParams;

    @TableField("request_params_length")
    private Integer requestParamsLength;

    @TableField("response_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime responseTime;

    @TableField("response_result")
    private String responseResult;

    @TableField("response_length")
    private Integer responseLength;

    @TableField("duration_ms")
    private Long durationMs;

    @TableField("status")
    private Integer status;

    @TableField("error_message")
    private String errorMessage;

    @TableField("model_version")
    private String modelVersion;

    @TableField("api_version")
    private String apiVersion;

    @TableField("trigger_type")
    private Integer triggerType;

    @TableField("main_diagnosis_code")
    private String mainDiagnosisCode;

    @TableField("main_diagnosis_name")
    private String mainDiagnosisName;

    @TableField("other_diagnosis_count")
    private Integer otherDiagnosisCount;

    @TableField("code")
    private String code;

    @TableField("name")
    private String name;

    @TableField("was_main")
    private Boolean wasMain;

    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSyxh() { return syxh; }
    public void setSyxh(String syxh) { this.syxh = syxh; }
    public String getBlh() { return blh; }
    public void setBlh(String blh) { this.blh = blh; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }
    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }
    public String getRyksmc() { return ryksmc; }
    public void setRyksmc(String ryksmc) { this.ryksmc = ryksmc; }
    public String getCyksmc() { return cyksmc; }
    public void setCyksmc(String cyksmc) { this.cyksmc = cyksmc; }
    public LocalDateTime getRyrq() { return ryrq; }
    public void setRyrq(LocalDateTime ryrq) { this.ryrq = ryrq; }
    public LocalDateTime getCyrq() { return cyrq; }
    public void setCyrq(LocalDateTime cyrq) { this.cyrq = cyrq; }
    public LocalDateTime getRequestTime() { return requestTime; }
    public void setRequestTime(LocalDateTime requestTime) { this.requestTime = requestTime; }
    public String getRequestParams() { return requestParams; }
    public void setRequestParams(String requestParams) { this.requestParams = requestParams; }
    public Integer getRequestParamsLength() { return requestParamsLength; }
    public void setRequestParamsLength(Integer requestParamsLength) { this.requestParamsLength = requestParamsLength; }
    public LocalDateTime getResponseTime() { return responseTime; }
    public void setResponseTime(LocalDateTime responseTime) { this.responseTime = responseTime; }
    public String getResponseResult() { return responseResult; }
    public void setResponseResult(String responseResult) { this.responseResult = responseResult; }
    public Integer getResponseLength() { return responseLength; }
    public void setResponseLength(Integer responseLength) { this.responseLength = responseLength; }
    public Long getDurationMs() { return durationMs; }
    public void setDurationMs(Long durationMs) { this.durationMs = durationMs; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }
    public String getApiVersion() { return apiVersion; }
    public void setApiVersion(String apiVersion) { this.apiVersion = apiVersion; }
    public Integer getTriggerType() { return triggerType; }
    public void setTriggerType(Integer triggerType) { this.triggerType = triggerType; }
    public String getMainDiagnosisCode() { return mainDiagnosisCode; }
    public void setMainDiagnosisCode(String mainDiagnosisCode) { this.mainDiagnosisCode = mainDiagnosisCode; }
    public String getMainDiagnosisName() { return mainDiagnosisName; }
    public void setMainDiagnosisName(String mainDiagnosisName) { this.mainDiagnosisName = mainDiagnosisName; }
    public Integer getOtherDiagnosisCount() { return otherDiagnosisCount; }
    public void setOtherDiagnosisCount(Integer otherDiagnosisCount) { this.otherDiagnosisCount = otherDiagnosisCount; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Boolean getWasMain() { return wasMain; }
    public void setWasMain(Boolean wasMain) { this.wasMain = wasMain; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}