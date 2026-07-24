package com.medical.record.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

@TableName("emr_prediction_log")
public class EmrPredictionLog {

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

    @TableField("response_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime responseTime;

    @TableField("response_result")
    private String responseResult;

    @TableField("response_length")
    private Integer responseLength;

    @TableField("duration_ms")
    private Double durationMs;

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
    public LocalDateTime getResponseTime() { return responseTime; }
    public void setResponseTime(LocalDateTime responseTime) { this.responseTime = responseTime; }
    public String getResponseResult() { return responseResult; }
    public void setResponseResult(String responseResult) { this.responseResult = responseResult; }
    public Integer getResponseLength() { return responseLength; }
    public void setResponseLength(Integer responseLength) { this.responseLength = responseLength; }
    public Double getDurationMs() { return durationMs; }
    public void setDurationMs(Double durationMs) { this.durationMs = durationMs; }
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
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}