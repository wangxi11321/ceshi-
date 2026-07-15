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
 * 日间手术24小时入出院记录处理器策略
 * 排除"出院医嘱："、"医师签名："、"文档内容"
 */
@Component
public class DaySurgery24hStrategy implements EmrRecordProcessorStrategy {

    private static final String RECORD_TYPE_DAY_SURGERY_24H = "日间手术24小时入出院记录";
   // private static final String EXCLUDE_KEY_1 = "出院医嘱：";
    private static final String EXCLUDE_KEY_2 = "医师签名：";
    private static final String EXCLUDE_KEY_3 = "文档内容";
    private final FilterRecordService filterRecordService;

    @Autowired
    public DaySurgery24hStrategy(FilterRecordService filterRecordService) {
        this.filterRecordService = filterRecordService;
    }

    @Override
    public boolean matches(EmrRecord record) {
        return record.getMbkmc() != null && record.getMbkmc().contains(RECORD_TYPE_DAY_SURGERY_24H);
    }

    @Override
    public boolean shouldFilter(EmrRecord record) {
        return filterRecordService.shouldFilter(RecordType.DAY_SURGERY_24H, record.getWjjgmc());
    }

    @Override
    public void addToCaseItem(CaseCoding caseItem, EmrRecord record) {
        Map<String, String> daySurgery24hRecord = caseItem.getDaySurgery24hRecord();
        if (daySurgery24hRecord == null) {
            daySurgery24hRecord = new java.util.HashMap<>();
            caseItem.setDaySurgery24hRecord(daySurgery24hRecord);
        }

        String key = record.getWjjgmc();
        String value = record.getWbnr();

        if (key != null && !shouldExclude(key)) {
            addRecordToMap(daySurgery24hRecord, key, value);
        }
    }

    @Override
    public String getRecordTypeName() {
        return "日间手术24小时入出院记录";
    }

    /**
     * 判断是否需要排除该字段
     * @param key 字段名
     * @return true表示需要排除，false表示不排除
     */
    private boolean shouldExclude(String key) {
        return  key.contains(EXCLUDE_KEY_2) || key.contains(EXCLUDE_KEY_3);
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
