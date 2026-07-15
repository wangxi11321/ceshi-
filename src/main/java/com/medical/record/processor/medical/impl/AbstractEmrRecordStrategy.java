package com.medical.record.processor.medical.impl;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.EmrRecord;
import com.medical.record.processor.medical.EmrRecordProcessorStrategy;

import java.util.Map;

/**
 * 电子病历记录处理器策略抽象基类
 * 提供通用的记录添加和键冲突处理逻辑
 */
public abstract class AbstractEmrRecordStrategy implements EmrRecordProcessorStrategy {

    /**
     * 添加记录到Map，处理键冲突
     * 
     * @param map 目标Map
     * @param key 键
     * @param value 值
     */
    protected void addRecordToMap(Map<String, String> map, String key, String value) {
        if (!map.containsKey(key)) {
            map.put(key, value);
        } else {
            String uniqueKey = generateUniqueKey(key);
            map.put(uniqueKey, value);
        }
    }

    /**
     * 生成唯一键
     * 
     * @param originalKey 原始键
     * @return 唯一键
     */
    protected String generateUniqueKey(String originalKey) {
        return originalKey + "_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }
}
