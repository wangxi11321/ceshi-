package com.medical.record.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.DiagnosisInfo;
import com.medical.record.dto.DiagnosisResponse;
import com.medical.record.entity.Patients;
import com.medical.record.entity.PredictionLog;
import com.medical.record.mapper.PredictionLogMapper;
import com.medical.record.service.IPredictionLogService;
import com.medical.record.util.PredictionResponseParser;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 预测日志服务实现类
 * 用于异步保存大模型预测日志到medical_prediction_db库
 */
@Slf4j
@Service
public class PredictionLogServiceImpl implements IPredictionLogService {

     private static final Logger logger = LoggerFactory.getLogger(PredictionLogServiceImpl.class);

    @Autowired
    private PredictionLogMapper predictionLogMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PredictionResponseParser predictionResponseParser;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Async("caseCodingTaskExecutor")
    @Override
    public void savePredictionLogAsync(Patients patient, CaseCoding caseCoding, String requestParams,
                                       String predictionResult, long durationMs, int status, String errorMessage) {
        try {
            if (predictionResult == null || predictionResult.isEmpty()) {
                log.warn("预测结果为空，跳过保存日志");
                return;
            }

            DiagnosisResponse response = predictionResponseParser.parse(predictionResult);
            if (response.getDiagnoses() == null) {
                log.warn("解析诊断结果为空，跳过保存日志");
                return;
            }

            int otherDiagnosisCount = 0;
            if (response.getDiagnoses().getOthers() != null) {
                otherDiagnosisCount = response.getDiagnoses().getOthers().size();
            }

            // 1. 保存主要诊断记录
            if (response.getDiagnoses().getMain() != null) {
                PredictionLog mainLog = createBasePredictionLog(patient, requestParams, predictionResult, 
                    durationMs, status, errorMessage, response.getDiagnoses().getMain(), otherDiagnosisCount, true);
                predictionLogMapper.insert(mainLog);
                log.info("主要诊断预测日志保存成功，syxh: {}, code: {}, name: {}", 
                    patient.getSyxh(), mainLog.getCode(), mainLog.getName());
            }

            // 2. 保存其他诊断记录（每条诊断一条记录）
            if (response.getDiagnoses().getOthers() != null && !response.getDiagnoses().getOthers().isEmpty()) {
                for (int i = 0; i < response.getDiagnoses().getOthers().size(); i++) {
                    var otherDiagnosis = response.getDiagnoses().getOthers().get(i);
                    // 其他诊断记录不保存 requestParams 和 responseResult，节省空间
                    PredictionLog otherLog = createBasePredictionLog(patient, null, null, 
                        durationMs, status, errorMessage, otherDiagnosis, otherDiagnosisCount, false);
                    predictionLogMapper.insert(otherLog);
                    log.info("其他诊断预测日志保存成功，syxh: {}, 序号: {}, code: {}, name: {}", 
                        patient.getSyxh(), i + 1, otherLog.getCode(), otherLog.getName());
                }
            }

            log.info("预测日志保存完成，syxh: {}, 主要诊断: 1条, 其他诊断: {}条, 总计: {}条", 
                patient.getSyxh(), otherDiagnosisCount, 1 + otherDiagnosisCount);

        } catch (Exception e) {
            log.error("保存预测日志失败，syxh: {}", patient.getSyxh(), e);
        }
    }

    /**
     * 创建基础预测日志对象
     * 
     * @param patient 患者信息
     * @param requestParams 请求参数（其他诊断可为null）
     * @param predictionResult 预测结果（其他诊断可为null）
     * @param durationMs 耗时
     * @param status 状态
     * @param errorMessage 错误信息
     * @param diagnosis 诊断信息
     * @param otherDiagnosisCount 其他诊断数量
     * @param isMain 是否为主要诊断
     * @return PredictionLog 对象
     */
    private PredictionLog createBasePredictionLog(Patients patient, String requestParams, String predictionResult,
                                                  long durationMs, int status, String errorMessage,
                                                  DiagnosisInfo diagnosis, int otherDiagnosisCount, boolean isMain) {
        PredictionLog predictionLog = new PredictionLog();

        // 患者基本信息
        predictionLog.setSyxh(patient.getSyxh());
        predictionLog.setBlh(patient.getBlh());
        predictionLog.setPatientName(patient.getHzxm());
        predictionLog.setSex(patient.getSex());
        predictionLog.setAge(patient.getXsnl());
        predictionLog.setRyksmc(patient.getRyksmc());
        predictionLog.setCyksmc(patient.getCyksmc());

        if (patient.getRyrq() != null && !patient.getRyrq().isEmpty()) {
            try {
                predictionLog.setRyrq(LocalDateTime.parse(parseOutHospTime(patient.getRyrq()).toString()));
            } catch (Exception e) {
                log.warn("解析入院日期失败: {}", patient.getRyrq());
            }
        }

        if (patient.getCyrq() != null && !patient.getCyrq().isEmpty()) {
            try {
                predictionLog.setCyrq(LocalDateTime.parse(parseOutHospTime(patient.getCyrq()).toString()));
            } catch (Exception e) {
                log.warn("解析出院日期失败: {}", patient.getCyrq());
            }
        }

        // 请求和响应信息
        predictionLog.setRequestTime(LocalDateTime.now());
        predictionLog.setResponseTime(LocalDateTime.now());
        predictionLog.setDurationMs(durationMs);
        predictionLog.setStatus(status);
        predictionLog.setErrorMessage(errorMessage);
        predictionLog.setModelVersion("v1.0");
        predictionLog.setApiVersion("v1.0");
        predictionLog.setTriggerType(3);

        // 只有主要诊断才保存 requestParams 和 responseResult
        if (isMain) {
            predictionLog.setRequestParams(requestParams);
            predictionLog.setRequestParamsLength(requestParams != null ? requestParams.length() : 0);
            predictionLog.setResponseResult(predictionResult);
            predictionLog.setResponseLength(predictionResult != null ? predictionResult.length() : 0);
        } else {
            predictionLog.setRequestParamsLength(0);
            predictionLog.setResponseLength(0);
        }

        // 设置主要诊断编码和名称（所有记录都设置）
        if (isMain) {
            predictionLog.setMainDiagnosisCode(diagnosis.getCode());
            predictionLog.setMainDiagnosisName(diagnosis.getName());
        }
        predictionLog.setOtherDiagnosisCount(otherDiagnosisCount);

        // 设置当前记录的诊断信息
        predictionLog.setCode(diagnosis.getCode());
        predictionLog.setName(diagnosis.getName());
        predictionLog.setWasMain(isMain);

        // 审计字段
        predictionLog.setCreateTime(LocalDateTime.now());
        predictionLog.setUpdateTime(LocalDateTime.now());

        return predictionLog;
    }

    /**
     * 解析出院时间字符串
     * 支持多种日期格式
     *
     * @param outHospTime 出院时间字符串
     * @return 解析后的LocalDateTime
     */
    private LocalDateTime parseOutHospTime(String outHospTime) {
        // 尝试常见的日期格式
        String[] patterns = {
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd HH:mm",
                "yyyy-MM-dd",
                "yyyy/MM/dd HH:mm:ss",
                "yyyy/MM/dd HH:mm",
                "yyyy/MM/dd",
                "yyyyMMddHHmmss",
                "yyyyMMddHH:mm:ss",
                "yyyyMMddHHmm",
                "yyyyMMdd"
        };

        for (String pattern : patterns) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                return LocalDateTime.parse(outHospTime.trim(), formatter);
            } catch (Exception e) {
                // 继续尝试下一个格式
            }
        }

        throw new IllegalArgumentException("无法解析出院时间: " + outHospTime);
    }

    
}
