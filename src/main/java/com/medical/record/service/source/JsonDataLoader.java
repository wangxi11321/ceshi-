package com.medical.record.service.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;

@Component
public class JsonDataLoader {

    private static final Logger log = LoggerFactory.getLogger(JsonDataLoader.class);

    @Value("${patient.data.file:medical-records-2024-02.json}")
    private String dataFilePath;

    private ObjectMapper objectMapper;
    private JsonNode patientDataRoot;

    @PostConstruct
    public void init() {
        this.objectMapper = new ObjectMapper();
        loadPatientData();
    }

    private void loadPatientData() {
        try {
            File dataFile = new File(dataFilePath);
            if (!dataFile.exists()) {
                log.warn("患者数据文件不存在: {}", dataFilePath);
                patientDataRoot = null;
                return;
            }
            patientDataRoot = objectMapper.readTree(dataFile);
            log.info("成功加载患者数据文件，共 {} 条记录", patientDataRoot.size());
        } catch (IOException e) {
            log.error("加载患者数据文件失败: {}", e.getMessage());
            patientDataRoot = null;
        }
    }

    public JsonNode getPatientDataRoot() {
        return patientDataRoot;
    }

    public boolean isDataLoaded() {
        return patientDataRoot != null;
    }

    public int getDataSize() {
        return patientDataRoot != null ? patientDataRoot.size() : 0;
    }

    public void reloadData() {
        log.info("重新加载患者数据文件...");
        loadPatientData();
    }
}