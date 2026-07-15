package com.medical.record.processor.medical.impl;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.EmrRecord;
import com.medical.record.enums.RecordType;
import com.medical.record.processor.medical.EmrRecordProcessorStrategy;
import com.medical.record.service.FilterRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.HashMap;
import java.util.function.Function;

/**
 * 出院记录处理器策略
 */
@Component
public class OutHospitalRecordStrategy implements EmrRecordProcessorStrategy {

    private static final String RECORD_TYPE_OUT = "出院记录";
    private static final String RECORD_TYPE_DEATH = "死亡记录";
    private final FilterRecordService filterRecordService;

    // 键模式处理规则注册表
    private final Map<String, Function<String, String>> keyPatternProcessors = new HashMap<>();

    @Autowired
    public OutHospitalRecordStrategy(FilterRecordService filterRecordService) {
        this.filterRecordService = filterRecordService;
        initializeKeyPatternProcessors();
    }

    /**
     * 初始化键模式处理器
     */
    private void initializeKeyPatternProcessors() {
        // 出院医嘱的特殊处理：删除"随诊安排"及其后的文字
        keyPatternProcessors.put("出院医嘱", this::processDischargeInstructions);

        // 未来可以在此添加其他键模式的处理器...
        // keyPatternProcessors.put("其他关键词", this::processOtherPattern);
    }

    @Override
    public boolean matches(EmrRecord record) {
        if (record.getMbkmc() == null) {
            return false;
        }
        return record.getMbkmc().contains(RECORD_TYPE_OUT) ||
               record.getMbkmc().contains(RECORD_TYPE_DEATH);
    }

    @Override
    public boolean shouldFilter(EmrRecord record) {
        return filterRecordService.shouldFilter(RecordType.OUT_HOSPITAL, record.getWjjgmc());
    }

    @Override
    public void addToCaseItem(CaseCoding caseItem, EmrRecord record) {
        Map<String, String> outHospRecord = caseItem.getOutHospRecord();
        if (outHospRecord == null) {
            outHospRecord = new java.util.HashMap<>();
            caseItem.setOutHospRecord(outHospRecord);
        }

        // 处理后的值
        String processedValue = processValueByKey(record.getWjjgmc(), record.getWbnr());
        addRecordToMap(outHospRecord, record.getWjjgmc(), processedValue);
    }

    @Override
    public String getRecordTypeName() {
        return "出院记录";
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
     * 根据键模式处理值
     */
    private String processValueByKey(String key, String value) {
        if (key == null || value == null) return value;

        // 检查是否有匹配的键模式处理器
        for (Map.Entry<String, Function<String, String>> entry : keyPatternProcessors.entrySet()) {
            if (key.contains(entry.getKey())) {
                return entry.getValue().apply(value);
            }
        }

        return value; // 没有匹配的处理器，返回原值
    }

    /**
     * 出院医嘱值处理器：删除"随诊安排"及其后的文字
     */
    private String processDischargeInstructions(String value) {
        if (value == null) return null;
        // First check for "【随诊安排】", if not found then check for "随诊安排"
        int index = value.indexOf("【随诊安排】");
        if (index == -1) {
            index = value.indexOf("随诊安排");
        }
        return index >= 0 ? value.substring(0, index) : value;
    }

    /**
     * 生成唯一键
     */
    private String generateUniqueKey(String originalKey) {
        return originalKey + "_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }
}
