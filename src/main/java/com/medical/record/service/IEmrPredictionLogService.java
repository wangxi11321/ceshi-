package com.medical.record.service;

import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.DischargeRecordResponse;

/**
 * 预测日志服务接口
 * 用于异步保存大模型预测日志
 */
public interface IEmrPredictionLogService {

    void savePredictionLogAsync(String syxh, CaseCoding caseCoding,
                                String predictionResult, Double durationMs, int status, String errorMessage);
}
