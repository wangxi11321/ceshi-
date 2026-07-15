package com.medical.record.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.record.config.PythonApiConfig;
import com.medical.record.dto.PredictRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Python API HTTP客户端.
 * 负责处理与Python服务的HTTP通信
 */
@Component
public class PythonApiClient {

    /**
     * 日志记录器.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(
            PythonApiClient.class);

    /**
     * REST模板.
     */
    private final RestTemplate restTemplate;

    /**
     * JSON映射器.
     */
    private final ObjectMapper objectMapper;

    /**
     * 构造函数.
     */
    public PythonApiClient() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 发送POST请求到Python服务.
     *
     * @param config Python API配置
     * @param requestBody 请求体
     * @return 响应内容
     * @throws Exception 请求过程中可能出现的异常
     */
    public String sendPostRequest(final PythonApiConfig config,
                                  final Map<String, Object> requestBody) throws Exception {
        return sendPostRequest(config, requestBody, null);
    }

    /**
     * 发送POST请求到Python服务.
     *
     * @param config Python API配置
     * @param requestBody 请求体
     * @param predictionPath 预测编码接口路径（可选，为null时使用配置文件中的路径）
     * @return 响应内容
     * @throws Exception 请求过程中可能出现的异常
     */
    public String sendPostRequest(final PythonApiConfig config,
                                  final Map<String, Object> requestBody, 
                                  String predictionPath) throws Exception {
        // 构建请求头
        final HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        final HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        // 构建请求URL
        String effectivePath = predictionPath != null && !predictionPath.trim().isEmpty() ? 
            predictionPath : config.getPredictionPath();
        final String url = config.getBaseUrl() + effectivePath;

        try {
            LOGGER.debug("正在发送请求到URL: {}", url);
            LOGGER.debug("请求体: {}",
                    objectMapper.writeValueAsString(requestBody));

            final ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class);

            LOGGER.debug("收到响应，状态码: {}", response.getStatusCode());

            if (response.getStatusCode() == HttpStatus.OK) {
                LOGGER.info("✅ Python服务API调用成功");
                return response.getBody();
            } else {
                throw new Exception("Python服务API调用失败，状态码: "
                        + response.getStatusCode());
            }
        } catch (Exception e) {
            LOGGER.error("❌ Python服务API调用异常: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 发送POST请求到Python服务.
     *
     * @param config Python API配置
     * @param predictRequest 预测请求对象
     * @return 响应内容
     * @throws Exception 请求过程中可能出现的异常
     */
    public String send2PostRequest(final PythonApiConfig config,
                                   final PredictRequest predictRequest) throws Exception {
        return send2PostRequest(config, predictRequest, null);
    }

    /**
     * 发送POST请求到Python服务.
     *
     * @param config Python API配置
     * @param predictRequest 预测请求对象
     * @param predictionPath 预测编码接口路径（可选，为null时使用配置文件中的路径）
     * @return 响应内容
     * @throws Exception 请求过程中可能出现的异常
     */
    public String send2PostRequest(final PythonApiConfig config,
                                   final PredictRequest predictRequest, 
                                   String predictionPath) throws Exception {
        // 构建请求头
        final HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 构建请求URL
        String effectivePath = predictionPath != null && !predictionPath.trim().isEmpty() ? 
            predictionPath : config.getPredictionPath();
        final String url = config.getBaseUrl() + effectivePath;

        try {
            LOGGER.debug("正在发送请求到URL: {}", url);
            LOGGER.debug("请求体: {}",
                    objectMapper.writeValueAsString(predictRequest));

            final ResponseEntity<String> response = restTemplate.postForEntity(url, predictRequest, String.class);

            LOGGER.debug("收到响应，状态码: {}", response.getStatusCode());

            if (response.getStatusCode() == HttpStatus.OK) {
                LOGGER.info("✅ Python服务API调用成功");
                return response.getBody();
            } else {
                throw new Exception("Python服务API调用失败，状态码: "
                        + response.getStatusCode());
            }
        } catch (Exception e) {
            LOGGER.error("❌ Python服务API调用异常: {}", e.getMessage(), e);
            throw e;
        }
    }
}
