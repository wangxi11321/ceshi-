package com.medical.record.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 大模型预测日志实体类
 * 用于记录大模型API调用的详细信息，便于排查问题
 */
@Data
@TableName("prediction_log")
public class PredictionLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 首页序号
     */
    @TableField("syxh")
    private String syxh;

    /**
     * 病历号
     */
    @TableField("blh")
    private String blh;

    /**
     * 患者姓名
     */
    @TableField("patient_name")
    private String patientName;

    /**
     * 性别
     */
    @TableField("sex")
    private String sex;

    /**
     * 年龄
     */
    @TableField("age")
    private String age;

    /**
     * 入院科室名称
     */
    @TableField("ryksmc")
    private String ryksmc;

    /**
     * 出院科室名称
     */
    @TableField("cyksmc")
    private String cyksmc;

    /**
     * 入院日期
     */
    @TableField("ryrq")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime ryrq;

    /**
     * 出院日期
     */
    @TableField("cyrq")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime cyrq;

    /**
     * 请求时间
     */
    @TableField("request_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime requestTime;

    /**
     * 请求参数JSON
     */
    @TableField("request_params")
    private String requestParams;

    /**
     * 请求参数长度
     */
    @TableField("request_params_length")
    private Integer requestParamsLength;

    /**
     * 响应时间
     */
    @TableField("response_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime responseTime;

    /**
     * 响应结果JSON
     */
    @TableField("response_result")
    private String responseResult;

    /**
     * 响应结果长度
     */
    @TableField("response_length")
    private Integer responseLength;

    /**
     * 请求耗时(毫秒)
     */
    @TableField("duration_ms")
    private Long durationMs;

    /**
     * 状态(2-成功,3-失败)
     */
    @TableField("status")
    private Integer status;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 模型版本
     */
    @TableField("model_version")
    private String modelVersion;

    /**
     * API版本
     */
    @TableField("api_version")
    private String apiVersion;

    /**
     * 触发类型(3-API调用)
     */
    @TableField("trigger_type")
    private Integer triggerType;

    /**
     * 主要诊断编码
     */
    @TableField("main_diagnosis_code")
    private String mainDiagnosisCode;

    /**
     * 主要诊断名称
     */
    @TableField("main_diagnosis_name")
    private String mainDiagnosisName;

    /**
     * 其他诊断数量
     */
    @TableField("other_diagnosis_count")
    private Integer otherDiagnosisCount;

    /**
     * 编码
     */
    @TableField("code")
    private String code;

    /**
     * 名称
     */
    @TableField("name")
    private String name;

    /**
     * 是否为主诊断标识
     */
    @TableField("was_main")
    private Boolean wasMain;

    /**
     * 创建时间
     */
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
