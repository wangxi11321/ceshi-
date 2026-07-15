package com.medical.record.service.discharge;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.CaseCodingAndRecord;
import com.medical.record.dto.DischargeRecordResponse;

import com.medical.record.service.IPatientService;
import com.medical.record.service.impl.LlmApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 出院记录生成器
 * 负责调用Python服务生成出院记录
 *
 * @author System
 * @version 1.0.0
 */
public class EmrDischargeRecordGenerator {

    private static final Logger logger = LoggerFactory.getLogger(EmrDischargeRecordGenerator.class);

    private static final String GENERATE_ENDPOINT = "/generate-discharge-record";

    private final IPatientService patientService;
    private final LlmApiService llmApiService;
    private final ObjectMapper objectMapper;

    /**
     * 构造函数
     *
     * @param patientService 患者服务
     * @param llmApiService  LLM API服务
     */
    public EmrDischargeRecordGenerator(IPatientService patientService, LlmApiService llmApiService) {
        this.patientService = patientService;
        this.llmApiService = llmApiService;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 根据首页序号生成出院记录
     *
     * @param syxh 首页序号
     * @return 出院记录响应对象
     */
    public CaseCodingAndRecord generateDischargeRecord(String syxh) {
        logger.info("开始根据首页序号生成出院记录，syxh: {}", syxh);

        // 参数验证
        validateSyxh(syxh);

        try {
            // 步骤1：从数据源获取患者信息
            CaseCoding caseCoding = fetchPatientData(syxh);

            // 步骤2：调用Python服务生成出院记录
            DischargeRecordResponse response = callPythonService(caseCoding, syxh);

            // 步骤3：验证并返回响应
            validateAndLogResponse(response, syxh);

            //集成返回
            CaseCodingAndRecord caseCodingAndRecord = new CaseCodingAndRecord();
            caseCodingAndRecord.setCaseCoding(caseCoding);
            caseCodingAndRecord.setDischargeRecordResponse(response);
            return caseCodingAndRecord;

        } catch (IllegalArgumentException e) {
            logger.error("参数验证失败，syxh: {}", syxh, e);
            throw e;
        } catch (Exception e) {
            logger.error("生成出院记录时发生异常，syxh: {}", syxh, e);
            throw new RuntimeException("生成出院记录失败：" + e.getMessage(), e);
        }
    }

    /**
     * 从数据源获取患者信息
     * 优先从JSON数据源查询，若不存在则抛出异常
     *
     * @param syxh 首页序号
     * @return 患者病历编码信息
     * @throws RuntimeException 如果未找到患者数据
     */
    private CaseCoding fetchPatientData(String syxh) {
        logger.info("尝试从数据源查询患者数据，syxh: {}", syxh);
        CaseCoding caseCoding = patientService.getPatientBySyxh(syxh);

        if (caseCoding == null) {
            logger.warn("数据源中未找到患者数据，syxh: {}", syxh);
            throw new RuntimeException("未找到患者数据，syxh: " + syxh);
        }

        return caseCoding;
    }

    /**
     * 调用Python服务生成出院记录
     *
     * @param caseCoding 病历编码信息
     * @param syxh       首页序号
     * @return Python服务响应JSON字符串
     * @throws RuntimeException 如果调用失败或响应为空
     */
    private DischargeRecordResponse callPythonService(CaseCoding caseCoding, String syxh) {
        logger.info("开始调用Python服务生成出院记录");

        try {
            String responseJson = llmApiService.getPredictionCoding(caseCoding, GENERATE_ENDPOINT);

            if (isBlank(responseJson)) {
                logger.error("Python服务返回空响应，syxh: {}", syxh);
                throw new RuntimeException("Python服务返回空响应");
            }

            logger.info("开始解析Python服务响应");
            return parsePythonResponse(responseJson, syxh);

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            logger.error("调用Python服务失败，syxh: {}", syxh, e);
            throw new RuntimeException("调用Python服务失败：" + e.getMessage(), e);
        }
    }

    /**
     * 解析Python服务返回的JSON响应
     *
     * @param responseJson 响应JSON字符串
     * @param syxh         首页序号
     * @return 解析后的出院记录响应对象
     * @throws RuntimeException 如果解析失败
     */
    private DischargeRecordResponse parsePythonResponse(String responseJson, String syxh) {
        try {
            DischargeRecordResponse response = objectMapper.readValue(responseJson, DischargeRecordResponse.class);

            if (response.getSuccess() == null || !response.getSuccess()) {
                String errorMsg = response.getError() != null ? response.getError() : "未知错误";
                logger.error("Python服务返回失败，syxh: {}, 错误信息: {}", syxh, errorMsg);
                throw new RuntimeException("生成出院记录失败：" + errorMsg);
            }

            return response;

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            logger.error("解析Python服务响应失败，syxh: {}", syxh, e);
            throw new RuntimeException("解析响应失败：" + e.getMessage(), e);
        }
    }

    /**
     * 验证并记录响应信息
     *
     * @param response 响应对象
     * @param syxh     首页序号
     */
    private void validateAndLogResponse(DischargeRecordResponse response, String syxh) {
        logger.info("成功生成出院记录，耗时: {}秒，syxh: {}", response.getTimeCost(), syxh);
    }

    /**
     * 验证首页序号参数
     *
     * @param syxh 首页序号
     * @throws IllegalArgumentException 如果参数为空
     */
    private void validateSyxh(String syxh) {
        if (syxh == null || syxh.trim().isEmpty()) {
            logger.warn("首页序号为空");
            throw new IllegalArgumentException("首页序号不能为空");
        }
    }

    /**
     * 判断字符串是否为空或仅包含空白字符
     *
     * @param str 待检查的字符串
     * @return true如果为空或仅包含空白字符
     */
    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
}
