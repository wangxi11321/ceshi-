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
 * 24小时内入院死亡记录处理器策略
 * 排除"出院医嘱："、"医师签名："、"文档内容"、"上级医师签名："
 */
@Component
public class DeathWithin24hStrategy implements EmrRecordProcessorStrategy {

    private static final String RECORD_TYPE_DEATH_WITHIN_24H = "24小时内入院死亡记录";
    //private static final String EXCLUDE_KEY_1 = "出院医嘱：";
    private static final String EXCLUDE_KEY_2 = "医师签名：";
    private static final String EXCLUDE_KEY_3 = "文档内容";
    private static final String EXCLUDE_KEY_4 = "上级医师签名：";
    private final FilterRecordService filterRecordService;

    @Autowired
    public DeathWithin24hStrategy(FilterRecordService filterRecordService) {
        this.filterRecordService = filterRecordService;
    }

    @Override
    public boolean matches(EmrRecord record) {
        return record.getMbkmc() != null && record.getMbkmc().contains(RECORD_TYPE_DEATH_WITHIN_24H);
    }

    @Override
    public boolean shouldFilter(EmrRecord record) {
        return filterRecordService.shouldFilter(RecordType.DEATH_WITHIN_24H, record.getWjjgmc());
    }

    @Override
    public void addToCaseItem(CaseCoding caseItem, EmrRecord record) {
        Map<String, String> deathWithin24hRecord = caseItem.getDeathWithin24hRecord();
        if (deathWithin24hRecord == null) {
            deathWithin24hRecord = new java.util.HashMap<>();
            caseItem.setDeathWithin24hRecord(deathWithin24hRecord);
        }

        String key = record.getWjjgmc();
        String value = record.getWbnr();

        if (key != null && !shouldExclude(key)) {
            addRecordToMap(deathWithin24hRecord, key, value);
        }
    }

    @Override
    public String getRecordTypeName() {
        return "24小时内入院死亡记录";
    }

    /**
     * 判断是否需要排除该字段
     * @param key 字段名
     * @return true表示需要排除，false表示不排除
     */
    private boolean shouldExclude(String key) {
        return  key.contains(EXCLUDE_KEY_2) ||
               key.contains(EXCLUDE_KEY_3) || key.contains(EXCLUDE_KEY_4);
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
