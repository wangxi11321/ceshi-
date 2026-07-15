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
 * 抢救记录处理器策略
 * 保留"抢救措施："、"病情变化情况："、"注意事项："
 */
@Component
public class RescueRecordStrategy implements EmrRecordProcessorStrategy {

    private static final String RECORD_TYPE_RESCUE = "抢救记录";
    private static final String RESCUE_MEASURES_PREFIX = "抢救措施：";
    private static final String CONDITION_CHANGE_PREFIX = "病情变化情况：";
    private static final String PRECAUTIONS_PREFIX = "注意事项：";
    private final FilterRecordService filterRecordService;

    @Autowired
    public RescueRecordStrategy(FilterRecordService filterRecordService) {
        this.filterRecordService = filterRecordService;
    }

    @Override
    public boolean matches(EmrRecord record) {
        return record.getMbkmc() != null && record.getMbkmc().contains(RECORD_TYPE_RESCUE);
    }

    @Override
    public boolean shouldFilter(EmrRecord record) {
        return filterRecordService.shouldFilter(RecordType.RESCUE_RECORD, record.getWjjgmc());
    }

    @Override
    public void addToCaseItem(CaseCoding caseItem, EmrRecord record) {
        Map<String, String> rescueRecord = caseItem.getRescueRecord();
        if (rescueRecord == null) {
            rescueRecord = new java.util.HashMap<>();
            caseItem.setRescueRecord(rescueRecord);
        }
        
        String key = record.getWjjgmc();
        String value = record.getWbnr();
        
        if (value != null) {
            value = extractRequiredFields(value);
        }
        
        addRecordToMap(rescueRecord, key, value);
    }

    @Override
    public String getRecordTypeName() {
        return "抢救记录";
    }

    /**
     * 提取需要的字段：抢救措施、病情变化情况、注意事项
     * @param content 原始内容
     * @return 提取后的内容
     */
    private String extractRequiredFields(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        
        StringBuilder result = new StringBuilder();
        
        // 提取抢救措施
        String rescueMeasures = extractField(content, RESCUE_MEASURES_PREFIX);
        if (rescueMeasures != null && !rescueMeasures.isEmpty()) {
            result.append(RESCUE_MEASURES_PREFIX).append(rescueMeasures).append(" ");
        }
        
        // 提取病情变化情况
        String conditionChange = extractField(content, CONDITION_CHANGE_PREFIX);
        if (conditionChange != null && !conditionChange.isEmpty()) {
            result.append(CONDITION_CHANGE_PREFIX).append(conditionChange).append(" ");
        }
        
        // 提取注意事项
        String precautions = extractField(content, PRECAUTIONS_PREFIX);
        if (precautions != null && !precautions.isEmpty()) {
            result.append(PRECAUTIONS_PREFIX).append(precautions);
        }
        
        return result.toString().trim();
    }

    /**
     * 从内容中提取指定字段
     * @param content 原始内容
     * @param fieldPrefix 字段前缀
     * @return 字段内容
     */
    private String extractField(String content, String fieldPrefix) {
        int startIndex = content.indexOf(fieldPrefix);
        if (startIndex == -1) {
            return null;
        }
        
        startIndex += fieldPrefix.length();
        
        // 查找下一个字段的前缀作为结束位置
        int endIndex = content.length();
        String[] otherPrefixes = {RESCUE_MEASURES_PREFIX, CONDITION_CHANGE_PREFIX, PRECAUTIONS_PREFIX, "医师签名：", "参加抢救人员名单：", "抢救时间："};
        
        for (String prefix : otherPrefixes) {
            if (prefix.equals(fieldPrefix)) {
                continue;
            }
            int nextIndex = content.indexOf(prefix, startIndex);
            if (nextIndex != -1 && nextIndex < endIndex) {
                endIndex = nextIndex;
            }
        }
        
        return content.substring(startIndex, endIndex).trim();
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
