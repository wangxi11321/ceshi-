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
 * 阴道分娩记录单处理器策略
 * 保留"产后诊断："的具体文本内容
 */
@Component
public class VaginalDeliveryStrategy implements EmrRecordProcessorStrategy {

    private static final String RECORD_TYPE_VAGINAL_DELIVERY = "阴道分娩记录单";
    private static final String FILTER_KEY = "产后诊断：";
    private final FilterRecordService filterRecordService;

    @Autowired
    public VaginalDeliveryStrategy(FilterRecordService filterRecordService) {
        this.filterRecordService = filterRecordService;
    }

    @Override
    public boolean matches(EmrRecord record) {
        return record.getMbkmc() != null && record.getMbkmc().contains(RECORD_TYPE_VAGINAL_DELIVERY);
    }

    @Override
    public boolean shouldFilter(EmrRecord record) {
        return filterRecordService.shouldFilter(RecordType.VAGINAL_DELIVERY, record.getWjjgmc());
    }

    @Override
    public void addToCaseItem(CaseCoding caseItem, EmrRecord record) {
        Map<String, String> vaginalDeliveryRecord = caseItem.getVaginalDeliveryRecord();
        if (vaginalDeliveryRecord == null) {
            vaginalDeliveryRecord = new java.util.HashMap<>();
            caseItem.setVaginalDeliveryRecord(vaginalDeliveryRecord);
        }
        
        String key = record.getWjjgmc();
        String value = record.getWbnr();
        
        if (key != null && key.contains(FILTER_KEY)) {
            vaginalDeliveryRecord.put(key, value);
        }
    }

    @Override
    public String getRecordTypeName() {
        return "阴道分娩记录单";
    }
}
