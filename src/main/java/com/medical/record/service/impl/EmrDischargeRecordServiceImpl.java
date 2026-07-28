package com.medical.record.service.impl;

import com.medical.record.dto.*;
import com.medical.record.service.IEmrDischargeRecordService;
import com.medical.record.service.IEmrPredictionLogService;
import com.medical.record.service.IPatientService;
import com.medical.record.service.discharge.AuxiliaryExamResult;
import com.medical.record.service.discharge.DiagnosisFormatter;
import com.medical.record.service.discharge.DischargeMedicationFormatter;
import com.medical.record.service.discharge.EmrDischargeRecordGenerator;
import com.medical.record.service.discharge.ExamResultProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 电子病历出院记录信息服务实现类
 * <p>
 * 实现HIS系统与电子病历系统对接的出院记录信息查询功能
 * 对应接口：POST /api/v1/emr/discharge/record
 * <p>
 * 文档版本：v1.2
 * 最后更新：2026-03-27
 * 适用范围：医疗信息系统集成
 *
 * @author System
 * @version 1.0.0
 */
@Service
public class EmrDischargeRecordServiceImpl implements IEmrDischargeRecordService {

    private static final Logger logger = LoggerFactory.getLogger(EmrDischargeRecordServiceImpl.class);


    @Autowired
    private IEmrPredictionLogService emrPredictionLogService;

    /**
     * DLDM代码常量定义
     */
    private static final String DLDM_BRIEF_HISTORY = "DLDM.104";
    private static final String DLDM_AUXILIARY_EXAMS = "DLDM.441";
    private static final String DLDM_ADMISSION_DIAG = "DLDM.558";
    private static final String DLDM_TREATMENT_COURSE = "DLDM.368";
    private static final String DLDM_DISCHARGE_CONDITION = "DLDM.342";
    private static final String DLDM_DISCHARGE_SYMPTOMS_SIGNS = "DLDM.342.1";
    private static final String DLDM_DISCHARGE_ADVICE = "DLDM.581";

    /**
     * DLDM名称常量定义
     */
    private static final String NAME_BRIEF_HISTORY = "住院简要病史";
    private static final String NAME_AUXILIARY_EXAMS = "辅助检查";
    private static final String NAME_ADMISSION_DIAG = "入院诊断";
    private static final String NAME_TREATMENT_COURSE = "诊疗经过";
    private static final String NAME_DISCHARGE_CONDITION = "出院情况";
    private static final String NAME_DISCHARGE_SYMPTOMS_SIGNS = "出院时症状与体征";
    private static final String NAME_DISCHARGE_ADVICE = "出院医嘱";

    private final DiagnosisFormatter diagnosisFormatter;
    private final DischargeMedicationFormatter dischargeMedicationFormatter;
    private final ExamResultProcessor examResultProcessor;
    private final EmrDischargeRecordGenerator emrDischargeRecordGenerator;

    public EmrDischargeRecordServiceImpl(
            IPatientService patientService,
            LlmApiService llmApiService) {

        this.diagnosisFormatter = new DiagnosisFormatter();
        this.dischargeMedicationFormatter = new DischargeMedicationFormatter();
        this.examResultProcessor = new ExamResultProcessor();
        this.emrDischargeRecordGenerator = new EmrDischargeRecordGenerator(patientService, llmApiService);
        logger.info("EmrDischargeRecordServiceImpl 初始化完成");

    }

    @Override
    public DischargeRecordDetailResponse getDischargeRecordDetail(DischargeRecordRequest request) {
        String syxh = request.getSyxh();
        String templateId = request.getTemplateId();

        logger.info("[{}] 开始获取出院记录详细信息，templateId: {}", syxh, templateId);
        long serviceStartTime = System.currentTimeMillis();

        //根据首页序号获取患者信息
        CaseCodingAndRecord caseCodingAndRecord = emrDischargeRecordGenerator.generateDischargeRecord(syxh);
        CaseCoding caseCoding = caseCodingAndRecord.getCaseCoding();
        DischargeRecordResponse dischargeRecordResponse = caseCodingAndRecord.getDischargeRecordResponse();
        if (dischargeRecordResponse == null || caseCoding == null) return null;
        emrPredictionLogService.savePredictionLogAsync(syxh, caseCoding,
                dischargeRecordResponse.toString(), dischargeRecordResponse.getTimeCost(), 0, dischargeRecordResponse.getError());

        // 查询各项出院记录信息
        logger.info("[{}] 开始查询住院简要病史", syxh);
        String briefHistoryContent = getBriefHistory(syxh,dischargeRecordResponse);
        logger.info("[{}] 住院简要病史查询完成，内容长度: {}", syxh,
                briefHistoryContent != null ? briefHistoryContent.length() : 0);

        logger.info("[{}] 开始查询辅助检查结果", syxh);
        String auxiliaryExamsContent = getAuxiliaryExams(syxh,caseCoding);
        logger.info("[{}] 辅助检查结果查询完成，内容长度: {}", syxh,
                auxiliaryExamsContent != null ? auxiliaryExamsContent.length() : 0);

        logger.info("[{}] 开始查询入院诊断", syxh);
        String admissionDiagnosis = getAdmissionDiag(syxh,caseCoding);
        logger.info("[{}] 入院诊断查询完成，内容长度: {}", syxh,
                admissionDiagnosis != null ? admissionDiagnosis.length() : 0);

        logger.info("[{}] 开始查询诊疗经过", syxh);
        String treatmentCourse = getTreatmentCourse(syxh,dischargeRecordResponse);
        logger.info("[{}] 诊疗经过查询完成，内容长度: {}", syxh,
                treatmentCourse != null ? treatmentCourse.length() : 0);

        logger.info("[{}] 开始查询出院情况", syxh);
        String dischargeCondition = getDischargeCondition(syxh,dischargeRecordResponse);
        logger.info("[{}] 出院情况查询完成，内容长度: {}", syxh,
                dischargeCondition != null ? dischargeCondition.length() : 0);

        logger.info("[{}] 开始查询出院时症状与体征", syxh);
        String dischargeSymptomsSigns = getDischargeSymptomsSigns(syxh,dischargeRecordResponse);
        logger.info("[{}] 出院时症状与体征查询完成，内容长度: {}", syxh,
                dischargeSymptomsSigns != null ? dischargeSymptomsSigns.length() : 0);

        logger.info("[{}] 开始查询出院医嘱", syxh);
        String dischargeMedication = dischargeMedicationFormatter.format(caseCoding.getTempMedicalOrders());
        String dischargeAdvice = mergeDischargeMedicationAndAdvice(
                dischargeMedication,
                getDischargeAdvice(syxh,dischargeRecordResponse));
        logger.info("[{}] 出院医嘱查询完成，内容长度: {}", syxh,
                dischargeAdvice != null ? dischargeAdvice.length() : 0);

        // 如果所有内容都为空，则认为记录不存在
        if (isAllEmpty(briefHistoryContent, admissionDiagnosis, treatmentCourse,
                dischargeCondition, dischargeAdvice)) {
            logger.warn("[{}] 所有字段内容为空，判定记录不存在", syxh);
            return null;
        }

        // 组装响应对象
        logger.info("[{}] 开始组装响应对象", syxh);
        DischargeRecordDetailResponse response = new DischargeRecordDetailResponse();
        response.setTemplate_id(templateId);
        response.setSyxh(syxh);

        // 设置各字段（使用DLDM代码标识结构）
        response.setBrief_history(createDldmField(DLDM_BRIEF_HISTORY, NAME_BRIEF_HISTORY, briefHistoryContent));
        response.setAuxiliary_exams(createDldmField(DLDM_AUXILIARY_EXAMS, NAME_AUXILIARY_EXAMS, auxiliaryExamsContent));
        response.setAdmission_diag(createDldmField(DLDM_ADMISSION_DIAG, NAME_ADMISSION_DIAG, admissionDiagnosis));
        response.setTreatment_course(createDldmField(DLDM_TREATMENT_COURSE, NAME_TREATMENT_COURSE, treatmentCourse));
        response.setDischarge_condition(createDldmField(DLDM_DISCHARGE_CONDITION, NAME_DISCHARGE_CONDITION, dischargeCondition));
        response.setDischarge_symptoms_signs(createDldmField(DLDM_DISCHARGE_SYMPTOMS_SIGNS, NAME_DISCHARGE_SYMPTOMS_SIGNS, dischargeSymptomsSigns));
        response.setDischarge_advice(createDldmField(DLDM_DISCHARGE_ADVICE, NAME_DISCHARGE_ADVICE, dischargeAdvice));

        long serviceDuration = System.currentTimeMillis() - serviceStartTime;
        logger.info("[{}] 成功组装出院记录响应，耗时: {}ms，字段状态 - 简要病史:{}, 辅助检查:{}, 入院诊断:{}, 诊疗经过:{}, 出院情况:{}, 症状体征:{}, 出院医嘱:{}",
                syxh, serviceDuration,
                briefHistoryContent != null ? "有" : "无",
                auxiliaryExamsContent != null ? "有" : "无",
                admissionDiagnosis != null ? "有" : "无",
                treatmentCourse != null ? "有" : "无",
                dischargeCondition != null ? "有" : "无",
                dischargeSymptomsSigns != null ? "有" : "无",
                dischargeAdvice != null ? "有" : "无");

        return response;
    }

    @Override
    public String getBriefHistory(String syxh,DischargeRecordResponse dischargeRecordResponse) {
        logger.info("[{}] 获取住院简要病史开始", syxh);
        String briefHistory = dischargeRecordResponse.getBriefHistory();
        if (briefHistory != null && briefHistory.contains("住院天数")) {
            int start = briefHistory.indexOf("住院天数");
            int end = briefHistory.indexOf("天\n", start);
            if (end > start) {
                briefHistory = briefHistory.substring(0, start) + briefHistory.substring(end + 2);
            }
        }
        return briefHistory;
    }

    public String getAuxiliaryExams(String syxh,CaseCoding caseCoding) {
        logger.info("[{}] 获取辅助检查结果开始", syxh);

        try {
            AuxiliaryExamResult result = examResultProcessor.getAuxiliaryExams(caseCoding);

            if (result == null || result.isEmpty()) {
                logger.warn("[{}] 未找到辅助检查结果", syxh);
                return null;
            }
            logger.info("成功获取辅助检查结果 [{}] ", syxh);

            // 三种类型各自独立格式化，拼接输出
            StringBuilder examsStringBuilder = new StringBuilder();

            // 检验报告：换行分隔，每类报告一行
            if (result.getExamText() != null) {
                examsStringBuilder.append(result.getExamText());
            }

            // 检查报告（RIS）
            if (result.getInspectionText() != null) {
                if (!examsStringBuilder.isEmpty()) {
                    examsStringBuilder.append("\n");
                }
                examsStringBuilder.append(result.getInspectionText());
            }

            // 心电图报告
            if (result.getEcgText() != null) {
                if (!examsStringBuilder.isEmpty()) {
                    examsStringBuilder.append("\n");
                }
                examsStringBuilder.append(result.getEcgText());
            }

            String output = !examsStringBuilder.isEmpty() ? examsStringBuilder.toString() : null;
            logger.info("[{}] 辅助检查结果获取完成，内容长度: {}", syxh, output != null ? output.length() : 0);
            return output;
        } catch (Exception e) {
            logger.error("[{}] 获取辅助检查结果时发生异常: {}", syxh, e.getMessage(), e);
            return null;
        }
    }


    @Override
    public String getAdmissionDiag(String syxh,CaseCoding caseCoding) {
        logger.info("[{}] 获取入院诊断开始", syxh);

        try {
            if (caseCoding.getInHospRecord() == null) {
                logger.warn("[{}] 患者入院记录为空", syxh);
                return null;
            }

            // 从入院记录中提取入院诊断
            String result = extractContentFromInHospRecord(caseCoding.getInHospRecord());
            logger.info("[{}] 入院诊断获取完成，内容长度: {}", syxh, result != null ? result.length() : 0);
            return result;
        } catch (Exception e) {
            logger.error("[{}] 获取入院诊断时发生异常: {}", syxh, e.getMessage(), e);
            return null;
        }
    }

    @Override
    public String getTreatmentCourse(String syxh,DischargeRecordResponse dischargeRecordResponse) {
        logger.info("[{}] 获取诊疗经过开始", syxh);
        return dischargeRecordResponse.getTreatmentCourse();
    }

    @Override
    public String getDischargeCondition(String syxh,DischargeRecordResponse dischargeRecordResponse) {
        logger.info("[{}] 获取出院情况开始", syxh);
        return dischargeRecordResponse.getDischargeCondition();
    }

    @Override
    public String getDischargeSymptomsSigns(String syxh,DischargeRecordResponse dischargeRecordResponse) {
        logger.info("[{}] 获取出院时症状与体征开始", syxh);
        return dischargeRecordResponse.getDischargeSymptomsSigns();
    }

    @Override
    public String getDischargeAdvice(String syxh,DischargeRecordResponse dischargeRecordResponse) {
        logger.info("[{}] 获取出院医嘱开始", syxh);
        return dischargeRecordResponse.getDischargeInstructions();
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 创建DLDM字段对象
     *
     * @param dldm DLDM代码标识
     * @param dldmName 节点名称
     * @param content 字段实际内容
     * @return DldmField对象
     */
    private DldmField createDldmField(String dldm, String dldmName, String content) {
        DldmField field = new DldmField();
        field.setDldm(dldm);
        field.setDldm_name(dldmName);
        field.setContent(content != null ? content : "");
        return field;
    }

    /**
     * 医院病历模板已固定“出院带药”等标题，此处只合并标题下的实际内容。
     */
    private String mergeDischargeMedicationAndAdvice(String medication, String advice) {
        boolean hasMedication = medication != null && !medication.trim().isEmpty();
        boolean hasAdvice = advice != null && !advice.trim().isEmpty();
        if (!hasMedication) {
            return hasAdvice ? advice : null;
        }
        if (!hasAdvice) {
            return medication;
        }
        return medication + "\n" + advice;
    }

    /**
     * 从入院记录中提取指定内容
     *
     * @param inHospRecord 入院记录Map
     * @return 提取的内容
     */
    private String extractContentFromInHospRecord(Map<String, String> inHospRecord) {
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

    /**
     * 检查所有字符串是否都为空
     *
     * @param strings 待检查的字符串数组
     * @return 如果所有字符串都为空则返回true
     */
    private boolean isAllEmpty(String... strings) {
        for (String str : strings) {
            if (str != null && !str.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
