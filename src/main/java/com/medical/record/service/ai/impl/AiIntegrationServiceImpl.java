package com.medical.record.service.ai.impl;

import com.medical.record.dto.ai.AiServiceRequest;
import com.medical.record.dto.ai.AiServiceResponse;
import com.medical.record.service.ai.AiIntegrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

/**
 * AI集成服务实现类
 * 实现与AI服务的交互，包含超时处理和错误恢复
 *
 * 设计说明：
 * 1. 使用线程池处理AI请求，避免阻塞主线程
 * 2. 实现超时机制，防止长时间等待
 * 3. 提供错误恢复策略
 *
 * @author System
 * @version 1.0.0
 */
@Service
public class AiIntegrationServiceImpl implements AiIntegrationService {

    private static final Logger logger = LoggerFactory.getLogger(AiIntegrationServiceImpl.class);

    @Value("${ai.service.url:http://localhost:5000}")
    private String aiServiceUrl;

    @Value("${ai.service.timeout:30000}")
    private int defaultTimeoutMs;

    @Value("${ai.service.retry.max-attempts:3}")
    private int maxRetryAttempts;

    private final RestTemplate restTemplate;
    private final ExecutorService executorService;

    @Autowired
    public AiIntegrationServiceImpl() {
        this.restTemplate = new RestTemplate();
        // 创建线程池处理AI请求
        this.executorService = Executors.newFixedThreadPool(10);
    }

    @Override
    public AiServiceResponse analyze(AiServiceRequest request) {
        String requestId = request.getRequestId() != null ? request.getRequestId() : UUID.randomUUID().toString();
        logger.info("[{}] 开始AI分析请求", requestId);

        Instant start = Instant.now();

        try {
            // 使用CompletableFuture实现超时控制
            CompletableFuture<AiServiceResponse> future = CompletableFuture.supplyAsync(() -> {
                return callAiService(request);
            }, executorService);

            // 设置超时
            int timeout = request.getTimeoutMs() != null ? request.getTimeoutMs() : defaultTimeoutMs;
            AiServiceResponse response = future.get(timeout, TimeUnit.MILLISECONDS);

            // 计算处理时间
            long processingTime = Duration.between(start, Instant.now()).toMillis();
            response.setProcessingTimeMs(processingTime);

            logger.info("[{}] AI分析完成，耗时{}ms", requestId, processingTime);
            return response;

        } catch (TimeoutException e) {
            logger.error("[{}] AI服务请求超时", requestId);
            return AiServiceResponse.timeout(requestId);
        } catch (Exception e) {
            logger.error("[{}] AI服务请求异常: {}", requestId, e.getMessage(), e);
            return createErrorResponse(requestId, 500, "AI服务调用失败: " + e.getMessage());
        }
    }

    @Override
    public AiServiceResponse getDiagnosisSuggestion(AiServiceRequest request) {
        request.setRequestType("diagnosis");
        return analyze(request);
    }

    @Override
    public AiServiceResponse analyzeTrend(AiServiceRequest request) {
        request.setRequestType("trend_analysis");
        return analyze(request);
    }

    @Override
    public AiServiceResponse detectAnomaly(AiServiceRequest request) {
        request.setRequestType("anomaly_detection");
        return analyze(request);
    }

    @Override
    public AiServiceResponse assessRisk(AiServiceRequest request) {
        request.setRequestType("risk_assessment");
        return analyze(request);
    }

    @Override
    public AiServiceResponse getTreatmentRecommendation(AiServiceRequest request) {
        request.setRequestType("treatment_recommendation");
        return analyze(request);
    }

    @Override
    public boolean isServiceHealthy() {
        try {
            String healthUrl = aiServiceUrl + "/health";
            ResponseEntity<String> response = restTemplate.getForEntity(healthUrl, String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            logger.warn("AI服务健康检查失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public String getServiceVersion() {
        try {
            String versionUrl = aiServiceUrl + "/version";
            ResponseEntity<String> response = restTemplate.getForEntity(versionUrl, String.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            logger.warn("获取AI服务版本失败: {}", e.getMessage());
        }
        return "unknown";
    }

    /**
     * 调用AI服务
     */
    private AiServiceResponse callAiService(AiServiceRequest request) {
        String requestId = request.getRequestId();

        try {
            String url = aiServiceUrl + "/api/analyze";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<AiServiceRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<AiServiceResponse> response = restTemplate.postForEntity(
                    url, entity, AiServiceResponse.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                AiServiceResponse result = response.getBody();
                result.setRequestId(requestId);
                return result;
            } else {
                logger.error("[{}] AI服务返回非成功状态码: {}", requestId, response.getStatusCode());
                return createErrorResponse(requestId, response.getStatusCode().value(), "AI服务返回错误");
            }

        } catch (ResourceAccessException e) {
            logger.error("[{}] 无法连接到AI服务: {}", requestId, e.getMessage());
            return createErrorResponse(requestId, 503, "AI服务不可用，请检查服务状态");
        } catch (Exception e) {
            logger.error("[{}] 调用AI服务时发生异常: {}", requestId, e.getMessage(), e);
            return createErrorResponse(requestId, 500, "AI服务调用异常: " + e.getMessage());
        }
    }

    /**
     * 创建错误响应
     */
    private AiServiceResponse createErrorResponse(String requestId, int code, String message) {
        AiServiceResponse.RecoverySuggestion recovery = new AiServiceResponse.RecoverySuggestion();
        recovery.setType("error");
        recovery.setMessage(message);
        recovery.setRetryable(code == 503 || code == 500);
        recovery.setRetryDelayMs(3000);
        recovery.setActions(List.of("检查AI服务状态", "稍后重试", "联系管理员"));

        return AiServiceResponse.error(requestId, code, message, recovery);
    }
}
