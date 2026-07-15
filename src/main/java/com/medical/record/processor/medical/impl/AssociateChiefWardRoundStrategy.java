package com.medical.record.processor.medical.impl;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.EmrRecord;
import com.medical.record.enums.RecordType;
import com.medical.record.processor.medical.EmrRecordProcessorStrategy;
import com.medical.record.service.FilterRecordService;
import com.medical.record.utils.StrUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 副主任医师查房记录处理器策略
 * 保留"诊疗计划"，内容保留"查房启示："后面的内容
 */
@Component
public class AssociateChiefWardRoundStrategy implements EmrRecordProcessorStrategy {

    private static final String RECORD_TYPE_ASSOCIATE_CHIEF_WARD_ROUND = "副主任医师查房记录";
    private static final String FILTER_KEY = "文档内容";
    private static final String WARD_ROUND_INSIGHT_PREFIX = "查房启示：";
    private final FilterRecordService filterRecordService;

    @Autowired
    public AssociateChiefWardRoundStrategy(FilterRecordService filterRecordService) {
        this.filterRecordService = filterRecordService;
    }

    @Override
    public boolean matches(EmrRecord record) {
        return record.getMbkmc() != null && record.getMbkmc().contains(RECORD_TYPE_ASSOCIATE_CHIEF_WARD_ROUND);
    }

    @Override
    public boolean shouldFilter(EmrRecord record) {
        return filterRecordService.shouldFilter(RecordType.ASSOCIATE_CHIEF_WARD_ROUND, record.getWjjgmc());
    }

    @Override
    public void addToCaseItem(CaseCoding caseItem, EmrRecord record) {
        Map<String, String> associateChiefWardRoundRecord = caseItem.getAssociateChiefWardRoundRecord();
        if (associateChiefWardRoundRecord == null) {
            associateChiefWardRoundRecord = new java.util.HashMap<>();
            caseItem.setAssociateChiefWardRoundRecord(associateChiefWardRoundRecord);
        }
        
        String key = record.getWjjgmc();
        String value = record.getWbnr();
        
        if (FILTER_KEY.equals(key)) {
            String var1= StrUtils.removeBeforeKeywords(value,"主任医师");
            associateChiefWardRoundRecord.put(FILTER_KEY, StrUtils.removeFourChineseCharsAfterKeyword(var1,"医师签名"));
        } 
        // else if (key != null && key.contains(WARD_ROUND_INSIGHT_PREFIX)) {
        //     String extractedContent = extractContentAfterPrefix(value, WARD_ROUND_INSIGHT_PREFIX);
        //     associateChiefWardRoundRecord.put(key, extractedContent);
        // }
    }

    @Override
    public String getRecordTypeName() {
        return "副主任医师查房记录";
    }

    /**
     * 提取指定前缀后面的内容
     * @param content 原始内容
     * @param prefix 前缀
     * @return 前缀后面的内容，如果没有前缀则返回原始内容
     */
    private String extractContentAfterPrefix(String content, String prefix) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        
        int index = content.indexOf(prefix);
        if (index != -1) {
            return content.substring(index + prefix.length()).trim();
        }
        
        return content;
    }
}
