package com.medical.record.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 患者数据源配置类
 * 用于读取application.yml中的medical.record.patient配置
 * 支持多环境配置（dev、test、prod等）
 */
@Component
@ConfigurationProperties(prefix = "medical.record.patient")
public class PatientDataSourceConfig {

    /**
     * 数据源类型：json, database
     * json - 从JSON文件读取患者数据
     * database - 从数据库读取患者数据
     */
    private String dataSource = "json";

    /**
     * JSON数据源配置
     */
    private JsonConfig json = new JsonConfig();

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    public JsonConfig getJson() {
        return json;
    }

    public void setJson(JsonConfig json) {
        this.json = json;
    }

    /**
     * JSON数据源配置
     */
    public static class JsonConfig {
        /**
         * JSON文件路径
         */
        private String filePath;

        public String getFilePath() {
            return filePath;
        }

        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }
    }
}
