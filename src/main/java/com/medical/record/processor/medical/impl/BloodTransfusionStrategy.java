package com.medical.record.processor.medical.impl;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.EmrRecord;
import com.medical.record.enums.RecordType;
import com.medical.record.processor.medical.EmrRecordProcessorStrategy;
import com.medical.record.service.FilterRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 输血记录处理器策略
 * 保留"文档内容"
 */
@Component
public class BloodTransfusionStrategy implements EmrRecordProcessorStrategy {

    private static final String RECORD_TYPE_BLOOD_TRANSFUSION = "输血记录";
    private static final String DOCUMENT_CONTENT_PREFIX = "文档内容";
    private final FilterRecordService filterRecordService;

    @Autowired
    public BloodTransfusionStrategy(FilterRecordService filterRecordService) {
        this.filterRecordService = filterRecordService;
    }

    @Override
    public boolean matches(EmrRecord record) {
        return record.getMbkmc() != null && record.getMbkmc().contains(RECORD_TYPE_BLOOD_TRANSFUSION);
    }

    @Override
    public boolean shouldFilter(EmrRecord record) {
        return filterRecordService.shouldFilter(RecordType.BLOOD_TRANSFUSION, record.getWjjgmc());
    }

    @Override
    public void addToCaseItem(CaseCoding caseItem, EmrRecord record) {
        Map<String, String> bloodTransfusionRecord = caseItem.getBloodTransfusionRecord();
        if (bloodTransfusionRecord == null) {
            bloodTransfusionRecord = new java.util.HashMap<>();
            caseItem.setBloodTransfusionRecord(bloodTransfusionRecord);
        }
        
        String key = record.getWjjgmc();
        String value = record.getWbnr();
        
        addRecordToMap(bloodTransfusionRecord, key, value);
    }

    @Override
    public String getRecordTypeName() {
        return "输血记录";
    }

    /**
     * 添加记录到Map，处理键冲突
     */
    private void addRecordToMap(Map<String, String> map, String key, String value) {
        if (!map.containsKey(key)) {
            map.put(key, value);
        } else {
            String uniqueKey = generateUniqueKey(key);
            map.put(uniqueKey, value);
        }
    }

    /**
     * 生成唯一键
     */
    private String generateUniqueKey(String originalKey) {
        return originalKey + "_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }
}
