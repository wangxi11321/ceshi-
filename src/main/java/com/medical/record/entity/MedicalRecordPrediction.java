package com.medical.record.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 医疗记录预测编码实体类
 * 用于存储大模型API返回的预测编码结果
 */
@Data
@TableName("medical_record_prediction")
public class MedicalRecordPrediction {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 首页序号
     */
    @TableField("syxh")
    private String syxh;

    /**
     * 病案号
     */
    @TableField("bah")
    private String bah;

    /**
     * 出院日期
     */
    @TableField("cyrq")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime cyrq;

    /**
     * 标记 (0:主要诊断, 1:其他诊断, 2:病理诊断)
     */
    @TableField("flag")
    private Integer flag;

    /**
     * 预测类型(0-主要诊断, 1-其他诊断, 2-病理诊断, 3-手术操作, 4-检验项目)
     */
    @TableField("prediction_type")
    private Integer predictionType;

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
     * 排序
     */
    @TableField("ord")
    private Integer ord;

    /**
     * 预测耗时(毫秒)
     */
    @TableField("prediction_duration")
    private Integer predictionDuration;

    /**
     * 预测模型版本
     */
    @TableField("model_version")
    private String modelVersion;

    /**
     * 预测API版本
     */
    @TableField("api_version")
    private String apiVersion;

    /**
     * 系统标识（1-sys系统，2-病案系统，3-his系统）
     */
    @TableField("sys_flag")
    private Integer sysFlag;

    /**
     * 预测触发方式(1-定时任务, 2-手动触发, 3-API调用)
     */
    @TableField("trigger_type")
    private Integer triggerType;

    /**
     * 预测状态（0-待处理，1-处理中，2-成功，3-失败）
     */
    @TableField("prediction_status")
    private Integer predictionStatus;

    /**
     * 是否引用（0-否，1-是）
     */
    @TableField("is_reference")
    private Integer isReference;

    /**
     * 审核状态(0-待审核, 1-审核中, 2-审核通过, 3-审核不通过)
     */
    @TableField("review_status")
    private Integer reviewStatus;

    /**
     * 审核人ID
     */
    @TableField("reviewer_id")
    private String reviewerId;

    /**
     * 审核时间
     */
    @TableField("review_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reviewTime;

    /**
     * 审核意见
     */
    @TableField("review_comments")
    private String reviewComments;

    /**
     * 原始数据
     */
    @TableField("raw_data")
    private String rawData;

    /**
     * 预测结果
     */
    @TableField("prediction_result")
    private String predictionResult;

    /**
     * 预测失败原因
     */
    @TableField("failure_reason")
    private String failureReason;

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

    /**
     * 创建者
     */
    @TableField("create_by")
    private String createBy;

    /**
     * 更新者
     */
    @TableField("update_by")
    private String updateBy;

}
