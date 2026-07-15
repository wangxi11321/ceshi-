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
 * 危急值记录处理器策略
 * 去除"医师签名："及其后面的内容
 */
@Component
public class CriticalValueRecordStrategy implements EmrRecordProcessorStrategy {

    private static final String RECORD_TYPE_CRITICAL_VALUE = "危急值记录";
    private static final String DOCTOR_SIGNATURE_PREFIX = "医师签名：";
    private final FilterRecordService filterRecordService;

    @Autowired
    public CriticalValueRecordStrategy(FilterRecordService filterRecordService) {
        this.filterRecordService = filterRecordService;
    }

    @Override
    public boolean matches(EmrRecord record) {
        return record.getMbkmc() != null && record.getMbkmc().contains(RECORD_TYPE_CRITICAL_VALUE);
    }

    @Override
    public boolean shouldFilter(EmrRecord record) {
        return filterRecordService.shouldFilter(RecordType.CRITICAL_VALUE, record.getWjjgmc());
    }

    @Override
    public void addToCaseItem(CaseCoding caseItem, EmrRecord record) {
        Map<String, String> criticalValueRecord = caseItem.getCriticalValueRecord();
        if (criticalValueRecord == null) {
            criticalValueRecord = new java.util.HashMap<>();
            caseItem.setCriticalValueRecord(criticalValueRecord);
        }
        
        String key = record.getWjjgmc();
        String value = record.getWbnr();
        
        if (value != null && value.contains(DOCTOR_SIGNATURE_PREFIX)) {
            value = removeDoctorSignature(value);
        }
        
        addRecordToMap(criticalValueRecord, key, value);
    }

    @Override
    public String getRecordTypeName() {
        return "危急值记录";
    }

    /**
     * 去除"医师签名："及其后面的内容
     * @param content 原始内容
     * @return 去除医师签名后的内容
     */
    private String removeDoctorSignature(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        
        int index = content.indexOf(DOCTOR_SIGNATURE_PREFIX);
        if (index != -1) {
            return content.substring(0, index).trim();
        }
        
        return content;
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
