package com.medical.record.service;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.Patients;

/**
 * 预测日志服务接口
 * 用于异步保存大模型预测日志
 */
public interface IPredictionLogService {

    void savePredictionLogAsync(Patients patient, CaseCoding caseCoding, String requestParams, 
                                String predictionResult, long durationMs, int status, String errorMessage);
}
