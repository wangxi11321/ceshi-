package com.medical.record.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.medical.record.dto.CaseCoding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 导出文件写入器
 * 负责将医疗记录数据写入JSON文件
 * 
 * @author System
 * @version 1.0.0
 */
@Component
public class ExportFileWriter {
    
    private static final Logger logger = LoggerFactory.getLogger(ExportFileWriter.class);
    
    @Value("${medical.record.export.path:./export}")
    private String exportPath;
    
    private final ObjectMapper objectMapper;
    
    public ExportFileWriter() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }
    
    /**
     * 创建导出目录
     */
    public void createExportDirectory() {
        try {
            Path path = Paths.get(exportPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                logger.info("创建导出目录: {}", exportPath);
            }
        } catch (IOException e) {
            logger.error("创建导出目录失败: {}", exportPath, e);
            throw new RuntimeException("创建导出目录失败", e);
        }
    }
    
    /**
     * 追加写入JSON文件
     * 用于流式写入，每处理完一批数据就立即写入
     * 
     * @param filePath 文件路径
     * @param data 数据列表
     * @param isFirstBatch 是否是第一批数据
     * @param isLastBatch 是否是最后一批数据
     * @return 写入的记录数
     * @throws IOException IO异常
     */
    public int appendToJsonFile(String filePath, java.util.List<CaseCoding> data, 
                                boolean isFirstBatch, boolean isLastBatch) throws IOException {
        File file = new File(filePath);
        boolean fileExists = file.exists();
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            if (!fileExists || isFirstBatch) {
                writer.write("[\n");
            }
            
            for (int i = 0; i < data.size(); i++) {
                String json = objectMapper.writeValueAsString(data.get(i));
                
                if (!fileExists && !isFirstBatch && i == 0) {
                    writer.write(",\n");
                }
                
                writer.write(json);
                
                if (i < data.size() - 1 || !isLastBatch) {
                    writer.write(",\n");
                }
            }
            
            if (isLastBatch) {
                writer.write("\n]");
            }
        }
        
        return data.size();
    }
    
    /**
     * 保存数据到JSON文件
     * 一次性写入所有数据
     * 
     * @param data 数据列表
     * @param filePath 文件路径
     * @throws IOException IO异常
     */
    public void saveToJsonFile(java.util.List<CaseCoding> data, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(objectMapper.writeValueAsString(data));
        }
    }
}
