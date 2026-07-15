package com.medical.record.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Python服务API配置类
 * 用于配置Python服务接口相关参数
 */
@Configuration
@ConfigurationProperties(prefix = "python.api")
public class PythonApiConfig {
    
    /**
     * Python服务基础URL
     */
    private String baseUrl = "http://125.122.96.245:8000";
    
    /**
     * 预测编码接口路径
     */
    private String predictionPath = "/predict";
    
    /**
     * 请求超时时间（毫秒）
     */
    private int timeout = 60000;
    
    /**
     * 最大重试次数
     */
    private int maxRetries = 3;
    
    /**
     * 重试间隔时间（毫秒）
     */
    private long retryInterval = 2000;
    
    /**
     * 批处理大小
     */
    private int batchSize = 10;
    
    /**
     * 是否包含出院诊断信息
     */
    private boolean includeDischargeDiagnosis = true;
    
    /**
     * 推理温度，值越低随机性越低
     */
    private double temperature = 0.1;
    
    /**
     * 输入的最大token数限制
     */
    private int maxTokens = 7900;

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getPredictionPath() {
        return predictionPath;
    }

    public void setPredictionPath(String predictionPath) {
        this.predictionPath = predictionPath;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public long getRetryInterval() {
        return retryInterval;
    }

    public void setRetryInterval(long retryInterval) {
        this.retryInterval = retryInterval;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public boolean isIncludeDischargeDiagnosis() {
        return includeDischargeDiagnosis;
    }

    public void setIncludeDischargeDiagnosis(boolean includeDischargeDiagnosis) {
        this.includeDischargeDiagnosis = includeDischargeDiagnosis;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(int maxTokens) {
        this.maxTokens = maxTokens;
    }
}