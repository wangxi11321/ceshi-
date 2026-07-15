package com.medical.record.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.record.config.PythonApiConfig;
import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.PredictRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 请求构建器.
 * 负责构建发送给Python服务的请求体
 */
@Component
public class PredictionRequestBuilder {

    /**
     * 日志记录器.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(
            PredictionRequestBuilder.class);

    /**
     * JSON映射器.
     */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 构建预测请求体.
     *
     * @param medicalRecord 医疗记录JSON字符串
     * @param config Python API配置
     * @return 构建好的请求体Map
     * @throws Exception 解析JSON时可能出现的异常
     */
    public Map<String, Object> buildPredictionRequest(
            final String medicalRecord,
            final PythonApiConfig config) throws Exception {
        LOGGER.debug("开始构建预测请求体");

        // 解析医疗记录JSON为对象
        final JsonNode medicalRecordNode = objectMapper.readTree(medicalRecord);
        // 将JsonNode转换为Map<String, Object>类型
        final Map<String, Object> caseData = objectMapper.convertValue(
                medicalRecordNode,
                new com.fasterxml.jackson.core.type.TypeReference<
                        Map<String, Object>>() {
                });

        // 构建请求体 - 按照新的API格式
        final Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("case", caseData);
        requestBody.put("include_discharge_diagnosis",
                config.isIncludeDischargeDiagnosis());
        requestBody.put("temperature", config.getTemperature());
        requestBody.put("max_tokens", config.getMaxTokens());

        LOGGER.debug("预测请求体构建完成");
        return requestBody;
    }

    /**
     * 构建预测请求体（使用CaseCoding对象）.
     *
     * @param caseCoding 病例编码对象
     * @param config Python API配置
     * @return 构建好的请求体Map
     * @throws Exception 序列化时可能出现的异常
     */
    public Map<String, Object> buildPredictionRequest(
            final CaseCoding caseCoding,
            final PythonApiConfig config) throws Exception {
        LOGGER.debug("开始构建预测请求体（使用CaseCoding对象）");

        // 创建PredictRequest对象
        PredictRequest predictRequest = new PredictRequest();
        predictRequest.setCaseData(caseCoding);
        predictRequest.setIncludeDischargeDiagnosis(config.isIncludeDischargeDiagnosis());
        predictRequest.setTemperature(config.getTemperature());
        predictRequest.setMaxTokens(config.getMaxTokens());

        // 将PredictRequest对象转换为Map<String, Object>类型
        // 使用ObjectMapper的convertValue方法，会自动处理@JsonProperty注解
        final Map<String, Object> requestBody = objectMapper.convertValue(
                predictRequest,
                new com.fasterxml.jackson.core.type.TypeReference<
                        Map<String, Object>>() {
                });

        LOGGER.debug("预测请求体构建完成");
        return requestBody;
    }

    public PredictRequest build2PredictionRequest(final CaseCoding caseCoding,
            final PythonApiConfig config) throws Exception {
        LOGGER.debug("开始构建预测请求体（使用CaseCoding对象）");

        // 创建PredictRequest对象
        PredictRequest predictRequest = new PredictRequest();
        predictRequest.setCaseData(caseCoding);
        predictRequest.setIncludeDischargeDiagnosis(config.isIncludeDischargeDiagnosis());
        predictRequest.setTemperature(config.getTemperature());
        predictRequest.setMaxTokens(config.getMaxTokens());


        LOGGER.debug("预测请求体构建完成");
        return predictRequest;
    }

    /**
     * 构建预测请求体（使用PredictRequest对象）.
     *
     * @param predictRequest 预测请求对象
     * @return 构建好的请求体Map
     * @throws Exception 序列化时可能出现的异常
     */
    public Map<String, Object> buildPredictionRequest(
            final PredictRequest predictRequest) throws Exception {
        LOGGER.debug("开始构建预测请求体（使用PredictRequest对象）");

        // 将PredictRequest对象转换为Map<String, Object>类型
        // 使用ObjectMapper的convertValue方法，会自动处理@JsonProperty注解
        final Map<String, Object> requestBody = objectMapper.convertValue(
                predictRequest,
                new com.fasterxml.jackson.core.type.TypeReference<
                        Map<String, Object>>() {
                });

        LOGGER.debug("预测请求体构建完成");
        return requestBody;
    }
}