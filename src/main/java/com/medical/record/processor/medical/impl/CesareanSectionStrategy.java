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
 * 剖宫产记录单处理器策略
 * 保留"手术名称："和"术后诊断："的具体文本内容
 */
@Component
public class CesareanSectionStrategy implements EmrRecordProcessorStrategy {

    private static final String RECORD_TYPE_CESAREAN_SECTION = "剖宫产记录单";
    private static final String FILTER_KEY_1 = "手术名称：";
    private static final String FILTER_KEY_2 = "术后诊断：";
    private final FilterRecordService filterRecordService;

    @Autowired
    public CesareanSectionStrategy(FilterRecordService filterRecordService) {
        this.filterRecordService = filterRecordService;
    }

    @Override
    public boolean matches(EmrRecord record) {
        return record.getMbkmc() != null && record.getMbkmc().contains(RECORD_TYPE_CESAREAN_SECTION);
    }

    @Override
    public boolean shouldFilter(EmrRecord record) {
        return filterRecordService.shouldFilter(RecordType.CESAREAN_SECTION, record.getWjjgmc());
    }

    @Override
    public void addToCaseItem(CaseCoding caseItem, EmrRecord record) {
        Map<String, String> cesareanSectionRecord = caseItem.getCesareanSectionRecord();
        if (cesareanSectionRecord == null) {
            cesareanSectionRecord = new java.util.HashMap<>();
            caseItem.setCesareanSectionRecord(cesareanSectionRecord);
        }
        
        String key = record.getWjjgmc();
        String value = record.getWbnr();
        
        if (key != null && (key.contains(FILTER_KEY_1) || key.contains(FILTER_KEY_2))) {
            cesareanSectionRecord.put(key, value);
        }
    }

    @Override
    public String getRecordTypeName() {
        return "剖宫产记录单";
    }
}
