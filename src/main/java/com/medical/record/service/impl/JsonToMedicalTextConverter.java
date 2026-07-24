package com.medical.record.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * JSON数据到医疗文本转换器
 * 将selected_special_cases_2024.json中的JSON数据转换为医疗文本格式
 * 用于VLLMIntegrationService的buildMedicalTextQuery方法
 */
@Component
public class JsonToMedicalTextConverter {
    
    private static final Logger log = LoggerFactory.getLogger(JsonToMedicalTextConverter.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 将JSON节点转换为医疗文本
     * 适配buildMedicalTextQuery方法的输入格式
     */
    public String convertJsonToMedicalText(JsonNode jsonNode) {
        try {
            StringBuilder medicalText = new StringBuilder();
            
            // 1. 基本信息部分
            appendBasicInfo(medicalText, jsonNode);
            
            // 2. 诊断信息部分
            appendDiagnosisInfo(medicalText, jsonNode);
            
            // 3. 手术操作信息
            appendProcedureInfo(medicalText, jsonNode);
            
            // 4. 入院记录
            appendInHospRecord(medicalText, jsonNode);
            
            // 5. 出院记录
            appendOutHospRecord(medicalText, jsonNode);
            
            // 6. 手术记录
            appendOperationRecords(medicalText, jsonNode);
            
            // 7. 检查结果
            appendExaminationResults(medicalText, jsonNode);
            
            return medicalText.toString();
            
        } catch (Exception e) {
            log.error("转换JSON到医疗文本失败：{}", e.getMessage(), e);
            return null;
        }
    }
    
    
    // ===== JSON节点转换方法 =====
    
    private void appendBasicInfo(StringBuilder text, JsonNode jsonNode) {
        text.append("## 基本信息\n");
        List<String> basicParts = new ArrayList<>();
        
        if (jsonNode.has("Xsnl")) basicParts.add("年龄：" + jsonNode.get("Xsnl").asText());
        if (jsonNode.has("Sex")) basicParts.add("性别：" + jsonNode.get("Sex").asText().trim());
        if (jsonNode.has("Ryrq")) basicParts.add("入院时间：" + formatDateTime(jsonNode.get("Ryrq").asText()));
        if (jsonNode.has("OutHospTime")) basicParts.add("出院时间：" + formatDateTime(jsonNode.get("OutHospTime").asText()));
        if (jsonNode.has("Ryksmc")) basicParts.add("入院科室：" + jsonNode.get("Ryksmc").asText());
        if (jsonNode.has("Cyksmc")) basicParts.add("出院科室：" + jsonNode.get("Cyksmc").asText());
        
        if (!basicParts.isEmpty()) {
            text.append(String.join("；", basicParts)).append("。\n");
        }
    }
    
    private void appendDiagnosisInfo(StringBuilder text, JsonNode jsonNode) {
        if (jsonNode.has("Diagnoses")) {
            JsonNode diagnoses = jsonNode.get("Diagnoses");
            
            // 主要诊断
            if (diagnoses.has("Main")) {
                JsonNode mainDiag = diagnoses.get("Main");
                text.append("\n## 主要诊断\n");
                text.append("- 疾病名称：").append(mainDiag.get("Name").asText()).append("\n");
                text.append("- ICD-10编码：").append(mainDiag.get("Code").asText()).append("\n");
            }
            
            // 次要诊断
            if (diagnoses.has("Others") && diagnoses.get("Others").isArray() && diagnoses.get("Others").size() > 0) {
                text.append("\n## 次要诊断\n");
                for (JsonNode otherDiag : diagnoses.get("Others")) {
                    text.append("- ").append(otherDiag.get("Name").asText())
                        .append(" (").append(otherDiag.get("Code").asText()).append(")\n");
                }
            }
        }
    }
    
    private void appendProcedureInfo(StringBuilder text, JsonNode jsonNode) {
        if (jsonNode.has("Procedures") && jsonNode.get("Procedures").isArray() && jsonNode.get("Procedures").size() > 0) {
            text.append("\n## 手术操作\n");
            text.append("| 序号 | 操作名称 | 操作代码 | 日期 | 级别 |\n");
            text.append("|------|----------|----------|------|------|\n");
            
            int index = 1;
            for (JsonNode procedure : jsonNode.get("Procedures")) {
                text.append("| ").append(index++).append(" | ");
                text.append(procedure.get("Name").asText()).append(" | ");
                text.append(procedure.get("Code").asText()).append(" | ");
                text.append(formatDate(procedure.get("Date").asText())).append(" | ");
                text.append(procedure.get("Level").asText()).append(" |\n");
            }
        }
    }
    
    private void appendInHospRecord(StringBuilder text, JsonNode jsonNode) {
        if (jsonNode.has("InHospRecord")) {
            JsonNode inHospRecord = jsonNode.get("InHospRecord");
            text.append("\n## 入院记录\n");
            
            // 主诉
            if (inHospRecord.has("   主  诉：")) {
                text.append("主诉：").append(inHospRecord.get("   主  诉：").asText()).append("\n");
            }
            
            // 现病史
            if (inHospRecord.has("   现病史：")) {
                text.append("现病史：").append(inHospRecord.get("   现病史：").asText()).append("\n");
            }
            
            // 其他字段按顺序添加
            appendRecordFields(text, inHospRecord);
        }
    }
    
    private void appendOutHospRecord(StringBuilder text, JsonNode jsonNode) {
        if (jsonNode.has("OutHospRecord")) {
            JsonNode outHospRecord = jsonNode.get("OutHospRecord");
            text.append("\n## 出院记录\n");
            
            // 入院日期和出院日期
            if (outHospRecord.has("入院日期：")) {
                text.append("- 入院日期：").append(outHospRecord.get("入院日期：").asText()).append("\n");
            }
            if (outHospRecord.has("出院日期：")) {
                text.append("- 出院日期：").append(outHospRecord.get("出院日期：").asText()).append("\n");
            }
            
            // 住院天数
            if (outHospRecord.has("住院天数：")) {
                text.append("### 住院天数\n").append(outHospRecord.get("住院天数：").asText()).append("\n\n");
            }
            
            // 诊疗经过
            if (outHospRecord.has("诊疗经过：")) {
                text.append("### 诊疗经过\n").append(outHospRecord.get("诊疗经过：").asText()).append("\n\n");
            }
            
            // 出院情况
            if (outHospRecord.has("出院情况：")) {
                text.append("### 出院情况\n").append(outHospRecord.get("出院情况：").asText()).append("\n\n");
            }
            
            // 出院诊断
            if (outHospRecord.has("出院诊断：")) {
                text.append("### 出院诊断\n").append(outHospRecord.get("出院诊断：").asText()).append("\n");
            }
        }
    }
    
    private void appendOperationRecords(StringBuilder text, JsonNode jsonNode) {
        if (jsonNode.has("OperationRecords")) {
            JsonNode operationRecords = jsonNode.get("OperationRecords");
            text.append("\n## 手术记录\n");
            
            // 手术日期
            if (operationRecords.has("手术日期：")) {
                text.append("手术日期：").append(operationRecords.get("手术日期：").asText()).append("\n");
            }
            
            // 术前诊断
            if (operationRecords.has("术前诊断：")) {
                text.append("术前诊断：").append(operationRecords.get("术前诊断：").asText()).append("\n");
            }
            
            // 术后诊断
            if (operationRecords.has("术后诊断：")) {
                text.append("术后诊断：").append(operationRecords.get("术后诊断：").asText()).append("\n");
            }
            
            // 手术名称
            if (operationRecords.has("手术名称：")) {
                text.append("手术名称：").append(operationRecords.get("手术名称：").asText()).append("\n");
            }
            
            // 麻醉方式
            if (operationRecords.has("麻醉方式：")) {
                text.append("麻醉方式：").append(operationRecords.get("麻醉方式：").asText()).append("\n");
            }
            
            // 手术步骤
            if (operationRecords.has("手术步骤：")) {
                text.append("手术步骤：").append(operationRecords.get("手术步骤：").asText()).append("\n");
            }
        }
    }
    
    private void appendExaminationResults(StringBuilder text, JsonNode jsonNode) {
        // RIS检查结果
        if (jsonNode.has("RisResults") && jsonNode.get("RisResults").isArray() && jsonNode.get("RisResults").size() > 0) {
            text.append("\n## 检查结果\n");
            for (JsonNode result : jsonNode.get("RisResults")) {
                text.append("- ").append(result.get("ItemName").asText())
                    .append("：").append(result.get("ItemResult").asText()).append("\n");
            }
        }
        
        // 病理结果
        if (jsonNode.has("PathoogyResult") && jsonNode.get("PathoogyResult").isArray() && jsonNode.get("PathoogyResult").size() > 0) {
            text.append("\n## 病理结果\n");
            for (JsonNode result : jsonNode.get("PathoogyResult")) {
                text.append("- ").append(result.get("ItemName").asText())
                    .append("：").append(result.get("ItemResult").asText()).append("\n");
            }
        }
    }
    
    // ===== 辅助方法 =====
    
    private void appendRecordFields(StringBuilder text, JsonNode recordNode) {
        // 按重要程度排序的字段
        String[] importantFields = {"   主  诉：", "   现病史：", "   既往史：", "   过敏史：", "   个人史：", "   婚育史：", "   家族史："};
        
        for (String field : importantFields) {
            if (recordNode.has(field)) {
                String fieldName = field.replaceAll("\\s+", "").replace("：", "");
                text.append(fieldName).append("：").append(recordNode.get(field).asText()).append("\n");
            }
        }
        
        // 处理其他字段
        Iterator<Map.Entry<String, JsonNode>> fields = recordNode.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            String key = entry.getKey();
            
            // 跳过已处理的重要字段
            boolean isImportant = false;
            for (String importantField : importantFields) {
                if (key.equals(importantField)) {
                    isImportant = true;
                    break;
                }
            }
            
            if (!isImportant && !key.contains("体") && !key.contains("专")) {
                String cleanKey = key.replaceAll("\\s+", "").replace("：", "");
                text.append(cleanKey).append("：").append(entry.getValue().asText()).append("\n");
            }
        }
        
        // 体格检查和专科情况
        for (String specialField : new String[]{"体　格　检　查", "专　科　情　况"}) {
            if (recordNode.has(specialField)) {
                text.append("\n").append(specialField.replaceAll("\\s+", "")).append("\n");
                text.append(recordNode.get(specialField).asText()).append("\n");
            }
        }
    }
    
    private String formatDateTime(String dateTimeStr) {
        try {
            // 处理格式：2024071509:34:00 -> 2024-07-15 09:34:00
            if (dateTimeStr.length() >= 14) {
                return dateTimeStr.substring(0, 4) + "-" + 
                       dateTimeStr.substring(4, 6) + "-" + 
                       dateTimeStr.substring(6, 8) + " " +
                       dateTimeStr.substring(8, 10) + ":" +
                       dateTimeStr.substring(10, 12) + ":" +
                       dateTimeStr.substring(12, 14);
            }
        } catch (Exception e) {
            log.warn("日期时间格式化失败：{}", dateTimeStr);
        }
        return dateTimeStr;
    }
    
    private String formatDate(String dateStr) {
        try {
            // 处理格式：07/16/2024 18:09:35 -> 2024-07-16 18:09:35
            if (dateStr.contains("/")) {
                String[] parts = dateStr.split(" ");
                if (parts.length >= 1) {
                    String[] dateParts = parts[0].split("/");
                    if (dateParts.length == 3) {
                        return dateParts[2] + "-" + dateParts[0] + "-" + dateParts[1] + 
                               (parts.length > 1 ? " " + parts[1] : "");
                    }
                }
            }
        } catch (Exception e) {
            log.warn("日期格式化失败：{}", dateStr);
        }
        return dateStr;
    }
}