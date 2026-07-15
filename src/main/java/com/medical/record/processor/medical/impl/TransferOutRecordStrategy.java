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
 * 转出记录处理器策略
 */
@Component
public class TransferOutRecordStrategy implements EmrRecordProcessorStrategy {

    private static final String RECORD_TYPE_TRANSFER_OUT = "转出记录";
    private final FilterRecordService filterRecordService;

    @Autowired
    public TransferOutRecordStrategy(FilterRecordService filterRecordService) {
        this.filterRecordService = filterRecordService;
    }

    @Override
    public boolean matches(EmrRecord record) {
        return record.getMbkmc() != null && record.getMbkmc().contains(RECORD_TYPE_TRANSFER_OUT);
    }

    @Override
    public boolean shouldFilter(EmrRecord record) {
        return filterRecordService.shouldFilter(RecordType.TRANSFER_OUT, record.getWjjgmc());
    }

    @Override
    public void addToCaseItem(CaseCoding caseItem, EmrRecord record) {
        Map<String, String> transferOutRecord = caseItem.getTransferOutRecord();
        if (transferOutRecord == null) {
            transferOutRecord = new java.util.HashMap<>();
            caseItem.setTransferOutRecord(transferOutRecord);
        }
        addRecordToMap(transferOutRecord, record.getWjjgmc(), record.getWbnr());
    }

    @Override
    public String getRecordTypeName() {
        return "转出记录";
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
