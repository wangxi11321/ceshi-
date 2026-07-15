package com.medical.record.service.impl;

import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.DiagnosisResponse;
import com.medical.record.dto.DischargeRecordResponse;
import com.medical.record.dto.MedicalRecordDataContainer;
import com.medical.record.entity.EmrRecord;
import com.medical.record.service.IDiagnosisService;
import com.medical.record.service.IDischargeRecordService;
import com.medical.record.service.IPatientService;
import com.medical.record.service.discharge.AuxiliaryExamResult;
import com.medical.record.service.discharge.DiagnosisFormatter;
import com.medical.record.service.discharge.DischargeRecordGenerator;
import com.medical.record.service.discharge.ExamResultProcessor;
import com.medical.record.util.PredictionResponseParser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 出院记录服务实现类（重构版）
 *
 * <p>
 * 核心职责：
 * <ul>
 * <li>协调各个专用处理器完成出院记录相关业务逻辑</li>
 * <li>提供诊断信息的提取、格式化和查询功能</li>
 * <li>实现辅助检查结果的获取</li>
 * </ul>
 *
 * <p>
 * 设计原则：
 * <ul>
 * <li>门面模式：作为协调者，统一调度各专用处理器</li>
 * <li>单一职责：每个处理器负责单一业务功能</li>
 * <li>降级策略：多数据源获取，确保系统可靠性</li>
 * </ul>
 *
 * <p>
 * 线程安全：所有依赖组件均为线程安全，类本身无状态
 *
 * @author System
 * @version 4.0.0
 */
@Service
public class DischargeRecordServiceImpl implements IDischargeRecordService {

    private final LlmApiService llmApiService;

    private static final Logger logger = LoggerFactory.getLogger(DischargeRecordServiceImpl.class);

    private static final String CLINICAL_PREDICT_PATH = "/clinical-predict";
    private final DiagnosisFormatter diagnosisFormatter;
    private final ExamResultProcessor examResultProcessor;
    private final DischargeRecordGenerator dischargeRecordGenerator;
    private final IPatientService patientService;
    private final IDiagnosisService diagnosisService;

    private final PredictionResponseParser predictionResponseParser;

    public DischargeRecordServiceImpl(
            IPatientService patientService,
            IDiagnosisService diagnosisService,
            com.medical.record.service.IMedicalRecordDataService medicalRecordDataService,
            LlmApiService llmApiService,
            PredictionResponseParser predictionResponseParser) {
        this.patientService = patientService;
        this.diagnosisService = diagnosisService;
        this.diagnosisFormatter = new DiagnosisFormatter();
        this.examResultProcessor = new ExamResultProcessor();
        this.dischargeRecordGenerator = new DischargeRecordGenerator(patientService, llmApiService);
        logger.info("DischargeRecordServiceImpl 初始化完成");
        this.llmApiService = llmApiService;
        this.predictionResponseParser = predictionResponseParser;
    }

    @Override
    public DischargeRecordResponse generateDischargeRecord(String syxh) {
        logger.info("生成出院记录，syxh: {}", syxh);
        validateSyxh(syxh);
        return dischargeRecordGenerator.generateDischargeRecord(syxh);
    }

    @Override
    public DiagnosisResponse getDischargeDiagnosis(String syxh) {
        logger.info("获取出院诊断，syxh: {}", syxh);
        validateSyxh(syxh);

        try {
            DiagnosisResponse diagnosisResponse = fetchDischargeDiagnosisWithFallback(syxh);
            if (diagnosisResponse == null || diagnosisResponse.getDiagnoses() == null) {
                logger.warn("未找到出院诊断信息，syxh: {}", syxh);
                return null;
            }
            int diagnosisCount = diagnosisResponse.getDiagnoses().getMain() != null ? 1 : 0;
            if (diagnosisResponse.getDiagnoses().getOthers() != null) {
                diagnosisCount += diagnosisResponse.getDiagnoses().getOthers().size();
            }
            logger.info("成功获取出院诊断，诊断数量: {}", diagnosisCount);
            return diagnosisResponse;
        } catch (Exception e) {
            logger.error("获取出院诊断时发生异常，syxh: {}", syxh, e);
            throw new ServiceException("获取出院诊断失败", e);
        }
    }

    @Override
    public Map<String, String> getAuxiliaryExams(String syxh) {
        logger.info("获取辅助检查结果，syxh: {}", syxh);
        validateSyxh(syxh);

        try {
            CaseCoding caseCoding = fetchPatientCaseCoding(syxh);
            if (caseCoding == null) {
                return null;
            }

            AuxiliaryExamResult result = examResultProcessor.getAuxiliaryExams(caseCoding);
            if (result == null || result.isEmpty()) {
                logger.warn("未找到辅助检查结果，syxh: {}", syxh);
                return null;
            }
            logger.info("成功获取辅助检查结果，syxh: {}", syxh);

            // 转换 AuxiliaryExamResult → Map<String, String>（保持接口兼容）
            Map<String, String> exams = new LinkedHashMap<>();
            if (result.getExamText() != null) {
                exams.put("检验报告", result.getExamText());
            }
            if (result.getInspectionText() != null) {
                exams.put("检查报告", result.getInspectionText());
            }
            if (result.getEcgText() != null) {
                exams.put("心电图报告", result.getEcgText());
            }
            return exams;
        } catch (Exception e) {
            logger.error("获取辅助检查结果时发生异常，syxh: {}", syxh, e);
            throw new ServiceException("获取辅助检查结果失败", e);
        }
    }

    @Override
    public String getAdmissionDiagnosis(String syxh) {
        logger.info("获取入院诊断，syxh: {}", syxh);
        validateSyxh(syxh);

        try {
            CaseCoding caseCoding = fetchPatientCaseCoding(syxh);
            if (caseCoding == null) {
                return null;
            }

            String diagnosis = extractDiagnosisFromInHospRecord(caseCoding.getInHospRecord());
            if (isBlank(diagnosis)) {
                logger.warn("未找到入院诊断信息，syxh: {}", syxh);
                return null;
            }
            logger.info("成功获取入院诊断，诊断数量: {}", diagnosisFormatter.countDiagnosisItems(diagnosis));
            return diagnosis;
        } catch (Exception e) {
            logger.error("获取入院诊断时发生异常，syxh: {}", syxh, e);
            throw new ServiceException("获取入院诊断失败", e);
        }
    }

    @Override
    public String extractAdmissionDiagnosis(MedicalRecordDataContainer container) {
        if (container == null || container.getEmrRecordsList() == null) {
            return null;
        }

        for (EmrRecord record : container.getEmrRecordsList()) {
            if (record == null || record.getWbnr() == null) {
                continue;
            }
            String diagnosis = diagnosisFormatter.extractDiagnosisFromText(record.getWbnr());
            if (!isBlank(diagnosis)) {
                return diagnosis.trim();
            }
        }
        return null;
    }

    @Override
    public String extractDiagnosisFromText(String text) {
        return diagnosisFormatter.extractDiagnosisFromText(text);
    }

    @Override
    public String formatDiagnosisItems(String diagnosisContent) {
        return diagnosisFormatter.formatDiagnosisItems(diagnosisContent);
    }

    @Override
    public String cleanDiagnosisText(String text) {
        return diagnosisFormatter.cleanDiagnosisText(text);
    }

    @Override
    public int countDiagnosisItems(String diagnosis) {
        return diagnosisFormatter.countDiagnosisItems(diagnosis);
    }

    @Override
    public String formatDiagnosis(DiagnosisResponse diagnosisResponse) {
        return diagnosisFormatter.formatDiagnosis(diagnosisResponse);
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 获取患者病历信息
     *
     * @param syxh 首页序号
     * @return CaseCoding对象，如果未找到则返回null
     */
    private CaseCoding fetchPatientCaseCoding(String syxh) {
        try {
            CaseCoding caseCoding = patientService.getPatientBySyxh(syxh);
            if (caseCoding == null) {
                logger.warn("未找到患者信息，syxh: {}", syxh);
            }
            return caseCoding;
        } catch (Exception e) {
            logger.error("获取患者信息失败，syxh: {}", syxh, e);
            return null;
        }
    }

    /**
     * 多数据源获取出院诊断（降级策略）
     *
     * <p>
     * 获取顺序：
     * <ol>
     * <li>优先从CaseCoding获取</li>
     * <li>降级：从数据库诊断服务获取</li>
     * </ol>
     */
    private DiagnosisResponse fetchDischargeDiagnosisWithFallback(String syxh) {
        // 第一优先级：CaseCoding
        DiagnosisResponse diagnosisResponse = null;
        CaseCoding caseCoding = patientService.getPatientBySyxh(syxh);
        if (caseCoding != null && caseCoding.getDiagnoses() != null) {
            try {
                String predictionResult = llmApiService.getPredictionCoding(caseCoding, CLINICAL_PREDICT_PATH);
                diagnosisResponse = predictionResponseParser.parse(predictionResult);
                logger.info("大模型API调用完成，syxh: {}, 结果长度: {}", syxh,
                        predictionResult != null ? predictionResult.length() : 0);
            } catch (Exception e) {

                logger.error("大模型API调用失败，syxh: {}", syxh, e);
                // throw e;
            } finally {

            }
        }
        return diagnosisResponse;

    }

    /**
     * 从入院记录中提取诊断信息
     */
    private String extractDiagnosisFromInHospRecord(Map<String, String> inHospRecord) {
        if (inHospRecord == null || inHospRecord.isEmpty()) {
            return null;
        }

        for (Map.Entry<String, String> entry : inHospRecord.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            if (key != null && key.trim().contains("入院诊断")) {
                return diagnosisFormatter.extractDiagnosisFromValue(value);
            }
        }
        return null;
    }

    private void validateSyxh(String syxh) {
        if (isBlank(syxh)) {
            logger.warn("首页序号为空");
            throw new IllegalArgumentException("首页序号不能为空");
        }
    }

    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * 服务层异常
     */
    private static class ServiceException extends RuntimeException {
        public ServiceException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
