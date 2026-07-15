package com.medical.record.service.impl;

import com.medical.record.client.PredictionRequestBuilder;
import com.medical.record.client.PythonApiClient;
import com.medical.record.client.RetryExecutor;
import com.medical.record.config.PythonApiConfig;
import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.PredictRequest;
import com.medical.record.exception.PythonServiceException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
/**
 * Python服务API服务类
 * 负责与Python服务交互，获取医疗记录的预测编码
 */
@Service
public class LlmApiService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LlmApiService.class);
    /**
     * Python API配置.
     */
    @Autowired
    private PythonApiConfig pythonApiConfig;

    /**
     * Python API客户端.
     */
    @Autowired
    private PythonApiClient pythonApiClient;

    /**
     * 重试执行器.
     */
    @Autowired
    private RetryExecutor retryExecutor;

    /**
     * 请求构建器.
     */
    @Autowired
    private PredictionRequestBuilder requestBuilder;


    /**
     * 调用Python服务API获取医疗记录的预测编码
     *
     * @param medicalRecord 医疗记录JSON字符串
     * @return 预测编码结果JSON字符串
     * @throws Exception 调用API时可能出现的异常
     */
    public String getPredictionCoding(String medicalRecord) throws Exception {
        return getPredictionCoding(medicalRecord, null);
    }

    /**
     * 调用Python服务API获取医疗记录的预测编码
     *
     * @param medicalRecord 医疗记录JSON字符串
     * @param predictionPath 预测编码接口路径（可选，为null时使用配置文件中的路径）
     * @return 预测编码结果JSON字符串
     * @throws Exception 调用API时可能出现的异常
     */
    public String getPredictionCoding(String medicalRecord, String predictionPath) throws Exception {
        LOGGER.info("=== 开始调用Python服务API获取预测编码 ===");
        LOGGER.info("接收到的医疗记录: {}", medicalRecord);

        // 验证并获取预测路径
        String effectivePath = validatePredictionPath(predictionPath);
        LOGGER.info("Python API配置 - BaseURL: {}, PredictionPath: {}",
                pythonApiConfig.getBaseUrl(), effectivePath);

        try {
            // 构建请求体
            Map<String, Object> requestBody = requestBuilder.buildPredictionRequest(medicalRecord, pythonApiConfig);

            // 使用重试机制执行API调用
            String responseBody = retryExecutor.executeWithRetry(
                    pythonApiConfig,
                    () -> {
                        try {
                            return pythonApiClient.sendPostRequest(pythonApiConfig, requestBody, effectivePath);
                        } catch (Exception e) {
                            // 将所有异常包装为RuntimeException，以便重试机制处理
                            throw new RuntimeException("Python API调用失败", e);
                        }
                    },
                    "Python服务API调用");

            // 处理响应
            return  responseBody;
        } catch (PythonServiceException e) {
            // 重新抛出我们自定义的异常
            throw e;
        } catch (Exception e) {
            // 捕获其他异常并包装为PythonServiceException
            LOGGER.error("💥 Python服务API调用失败: {}", e.getMessage(), e);
            throw new PythonServiceException("Python服务API调用失败", e);
        }
    }

    /**
     * 调用Python服务API获取医疗记录的预测编码（使用CaseCoding对象）
     *
     * @param caseCoding 病例编码对象
     * @return 预测编码结果JSON字符串
     * @throws Exception 调用API时可能出现的异常
     */
    public String getPredictionCoding(CaseCoding caseCoding) throws Exception {
        return getPredictionCoding(caseCoding, null);
    }

    /**
     * 调用Python服务API获取医疗记录的预测编码（使用CaseCoding对象）
     *
     * @param caseCoding 病例编码对象
     * @param predictionPath 预测编码接口路径（可选，为null时使用配置文件中的路径）
     * @return 预测编码结果JSON字符串
     * @throws Exception 调用API时可能出现的异常
     */
    public String getPredictionCoding(CaseCoding caseCoding, String predictionPath) throws Exception {
        LOGGER.info("=== 开始调用Python服务API获取预测编码（使用CaseCoding对象） ===");
        LOGGER.info("接收到的病例编码: PatId={}, Xsnl={}, Sex={}",
                caseCoding.getPatId(), caseCoding.getXsnl(), caseCoding.getSex());

        // 验证并获取预测路径
        String effectivePath = validatePredictionPath(predictionPath);
        LOGGER.info("Python API配置 - BaseURL: {}, PredictionPath: {}",
                pythonApiConfig.getBaseUrl(), effectivePath);

        try {
            // 构建请求体（使用CaseCoding对象）
            PredictRequest predictRequest = requestBuilder.build2PredictionRequest(caseCoding, pythonApiConfig);


            // 使用重试机制执行API调用
            String responseBody = retryExecutor.executeWithRetry(
                    pythonApiConfig,
                    () -> {
                        try {
                            return pythonApiClient.send2PostRequest(pythonApiConfig, predictRequest, effectivePath);
                        } catch (Exception e) {
                            // 将所有异常包装为RuntimeException，以便重试机制处理
                            throw new RuntimeException("Python API调用失败", e);
                        }
                    },
                    "Python服务API调用");

            // 处理响应
            return responseBody;
        } catch (PythonServiceException e) {
            // 重新抛出我们自定义的异常
            throw e;
        } catch (Exception e) {
            // 捕获其他异常并包装为PythonServiceException
            LOGGER.error("💥 Python服务API调用失败: {}", e.getMessage(), e);
            throw new PythonServiceException("Python服务API调用失败", e);
        }
    }

    /**
     * 调用Python服务API获取医疗记录的预测编码（使用PredictRequest对象）
     *
     * @param predictRequest 预测请求对象
     * @return 预测编码结果JSON字符串
     * @throws Exception 调用API时可能出现的异常
     */
    public String getPredictionCoding(PredictRequest predictRequest) throws Exception {
        return getPredictionCoding(predictRequest, null);
    }

    /**
     * 调用Python服务API获取医疗记录的预测编码（使用PredictRequest对象）
     *
     * @param predictRequest 预测请求对象
     * @param predictionPath 预测编码接口路径（可选，为null时使用配置文件中的路径）
     * @return 预测编码结果JSON字符串
     * @throws Exception 调用API时可能出现的异常
     */
    public String getPredictionCoding(PredictRequest predictRequest, String predictionPath) throws Exception {
        LOGGER.info("=== 开始调用Python服务API获取预测编码（使用PredictRequest对象） ===");
        LOGGER.info("接收到的预测请求: PatId={}, IncludeDischargeDiagnosis={}, Temperature={}, MaxTokens={}",
                predictRequest.getCaseData() != null ? predictRequest.getCaseData().getPatId() : "null",
                predictRequest.isIncludeDischargeDiagnosis(),
                predictRequest.getTemperature(),
                predictRequest.getMaxTokens());

        // 验证并获取预测路径
        String effectivePath = validatePredictionPath(predictionPath);
        LOGGER.info("Python API配置 - BaseURL: {}, PredictionPath: {}",
                pythonApiConfig.getBaseUrl(), effectivePath);

        try {
            // 构建请求体（使用PredictRequest对象）
            Map<String, Object> requestBody = requestBuilder.buildPredictionRequest(predictRequest);

            // 使用重试机制执行API调用
            String responseBody = retryExecutor.executeWithRetry(
                    pythonApiConfig,
                    () -> {
                        try {
                            return pythonApiClient.sendPostRequest(pythonApiConfig, requestBody, effectivePath);
                        } catch (Exception e) {
                            // 将所有异常包装为RuntimeException，以便重试机制处理
                            throw new RuntimeException("Python API调用失败", e);
                        }
                    },
                    "Python服务API调用");

            // 处理响应
            return responseBody;
        } catch (PythonServiceException e) {
            // 重新抛出我们自定义的异常
            throw e;
        } catch (Exception e) {
            // 捕获其他异常并包装为PythonServiceException
            LOGGER.error("💥 Python服务API调用失败: {}", e.getMessage(), e);
            throw new PythonServiceException("Python服务API调用失败", e);
        }
    }

    /**
     * 验证并获取有效的预测编码接口路径
     *
     * @param predictionPath 预测编码接口路径（可选）
     * @return 有效的预测编码接口路径
     */
    private String validatePredictionPath(String predictionPath) {
        // 如果提供了预测路径，则验证并使用
        if (predictionPath != null && !predictionPath.trim().isEmpty()) {
            // 确保路径以斜杠开头
            if (!predictionPath.startsWith("/")) {
                predictionPath = "/" + predictionPath;
            }
            // 移除末尾的斜杠
            if (predictionPath.endsWith("/")) {
                predictionPath = predictionPath.substring(0, predictionPath.length() - 1);
            }
            return predictionPath;
        }
        // 否则使用配置文件中的路径
        return pythonApiConfig.getPredictionPath();
    }


}
