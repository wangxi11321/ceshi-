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
 * 有创操作诊疗记录处理器策略
 */
@Component
public class InvasiveProcedureRecordStrategy implements EmrRecordProcessorStrategy {

    private static final String RECORD_TYPE_INVASIVE_PROCEDURE = "有创操作诊疗记录";
    private final FilterRecordService filterRecordService;

    @Autowired
    public InvasiveProcedureRecordStrategy(FilterRecordService filterRecordService) {
        this.filterRecordService = filterRecordService;
    }

    @Override
    public boolean matches(EmrRecord record) {
        return record.getMbkmc() != null && record.getMbkmc().contains(RECORD_TYPE_INVASIVE_PROCEDURE);
    }

    @Override
    public boolean shouldFilter(EmrRecord record) {
        return filterRecordService.shouldFilter(RecordType.INVASIVE_PROCEDURE, record.getWjjgmc());
    }

    @Override
    public void addToCaseItem(CaseCoding caseItem, EmrRecord record) {
        Map<String, String> invasiveProcedureRecord = caseItem.getInvasiveProcedureRecord();
        if (invasiveProcedureRecord == null) {
            invasiveProcedureRecord = new java.util.HashMap<>();
            caseItem.setInvasiveProcedureRecord(invasiveProcedureRecord);
        }
        addRecordToMap(invasiveProcedureRecord, record.getWjjgmc(), record.getWbnr());
    }

    @Override
    public String getRecordTypeName() {
        return "有创操作诊疗记录";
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
