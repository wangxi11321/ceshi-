package com.medical.record.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.DiagnosisResponse;
import com.medical.record.dto.DischargeRecordResponse;
import com.medical.record.entity.EmrPredictionLog;
import com.medical.record.mapper.EmrPredictionLogMapper;
import com.medical.record.service.IEmrPredictionLogService;
import com.medical.record.util.PredictionResponseParser;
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
@Service
public class EmrPredictionLogServiceImpl implements IEmrPredictionLogService {

    private static final Logger log = LoggerFactory.getLogger(EmrPredictionLogServiceImpl.class);

    @Autowired
    private EmrPredictionLogMapper emrPredictionLogMapper;

    @Autowired
    private PredictionResponseParser predictionResponseParser;

    @Async("caseCodingTaskExecutor")
    @Override
    public void savePredictionLogAsync(String syxh, CaseCoding caseCoding,
                                       String predictionResult, Double durationMs, int status, String errorMessage) {
        try {



            int otherDiagnosisCount = 0;

                EmrPredictionLog mainLog = createBasePredictionLog(syxh,caseCoding,
                    durationMs, status, errorMessage);
                mainLog.setResponseResult(predictionResult);
                emrPredictionLogMapper.insert(mainLog);
                log.info("主要诊断预测日志保存成功，syxh: {}",
                        syxh);


            log.info("预测日志保存完成，syxh: {}, 主要诊断: 1条, 其他诊断: {}条, 总计: {}条",
                    syxh, otherDiagnosisCount, 1 + otherDiagnosisCount);

        } catch (Exception e) {
            log.error("保存预测日志失败，syxh: {}", syxh, e);
        }
    }

    /**
     * 创建基础预测日志对象
     *
     * @param syxh 患者信息
     * @param durationMs 耗时
     * @param status 状态
     * @param errorMessage 错误信息
     * @return PredictionLog 对象
     */
    private EmrPredictionLog createBasePredictionLog(String syxh,CaseCoding caseCoding,
                                                     Double durationMs, int status, String errorMessage) {
        EmrPredictionLog emrPredictionLog = new EmrPredictionLog();

        // 患者基本信息
        emrPredictionLog.setSyxh(syxh);
        emrPredictionLog.setBlh(caseCoding.getBlh());
        emrPredictionLog.setPatientName(caseCoding.getName());
        emrPredictionLog.setSex(caseCoding.getSex());
        emrPredictionLog.setAge(caseCoding.getXsnl());
        emrPredictionLog.setRyksmc(caseCoding.getRyksmc());
        emrPredictionLog.setCyksmc(caseCoding.getCyksmc());

        if (caseCoding.getRyrq() != null && !caseCoding.getRyrq().isEmpty()) {
            try {
                emrPredictionLog.setRyrq(LocalDateTime.parse(parseOutHospTime(caseCoding.getRyrq()).toString()));
            } catch (Exception e) {
                log.warn("解析入院日期失败: {}", caseCoding.getRyrq());
            }
        }

        if (caseCoding.getOutHospTime() != null && !caseCoding.getOutHospTime().isEmpty()) {
            try {
                emrPredictionLog.setCyrq(LocalDateTime.parse(parseOutHospTime(caseCoding.getOutHospTime()).toString()));
            } catch (Exception e) {
                log.warn("解析出院日期失败: {}", caseCoding.getOutHospTime());
            }
        }

        // 响应信息
        emrPredictionLog.setResponseTime(LocalDateTime.now());
        emrPredictionLog.setDurationMs(durationMs);
        emrPredictionLog.setStatus(status);
        emrPredictionLog.setErrorMessage(errorMessage);
        emrPredictionLog.setModelVersion("v1.0");
        emrPredictionLog.setApiVersion("v1.0");
        emrPredictionLog.setTriggerType(3);



        // 审计字段
        emrPredictionLog.setCreateTime(LocalDateTime.now());
        emrPredictionLog.setUpdateTime(LocalDateTime.now());

        return emrPredictionLog;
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
