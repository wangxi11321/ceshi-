package com.medical.record.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 医疗记录JSON数据源配置类
 * 用于读取application.yml中的medical.record.json配置
 */
@Configuration
@ConfigurationProperties(prefix = "medical.record.json")
public class MedicalRecordJsonConfig {

    private String filePath;

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}