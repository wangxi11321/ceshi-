package com.medical.record.processor.medical;

import java.util.HashMap;
import java.util.Map;

/**
 * 处理器上下文类
 * 用于封装处理过程中需要的数据字典
 * 
 * 设计特点：
 * 1. 统一的数据字典容器
 * 2. 支持使用ProcessorType枚举作为键，提供类型安全
 * 3. 支持动态添加和获取数据字典
 * 4. 线程安全
 */
public class ProcessorContext {
    
    private final Map<String, Object> dataMap;
    
    public ProcessorContext() {
        this.dataMap = new HashMap<>();
    }
    
    /**
     * 使用ProcessorType枚举添加数据字典
     * 
     * @param type 处理器类型枚举
     * @param data 字典数据
     */
    public void put(ProcessorType type, Object data) {
        dataMap.put(type.getKey(), data);
    }
    
    /**
     * 使用字符串键添加数据字典
     * 
     * @param key 字典键
     * @param data 字典数据
     */
    public void put(String key, Object data) {
        dataMap.put(key, data);
    }
    
    /**
     * 使用ProcessorType枚举获取数据字典
     * 
     * @param type 处理器类型枚举
     * @return 字典数据
     */
    public Object get(ProcessorType type) {
        return dataMap.get(type.getKey());
    }
    
    /**
     * 使用ProcessorType枚举获取指定类型的数据字典
     * 
     * @param type 处理器类型枚举
     * @param clazz 数据类型
     * @return 字典数据
     */
    @SuppressWarnings("unchecked")
    public <T> T get(ProcessorType type, Class<T> clazz) {
        Object data = dataMap.get(type.getKey());
        return data != null ? (T) data : null;
    }
    
    /**
     * 使用字符串键获取数据字典
     * 
     * @param key 字典键
     * @return 字典数据
     */
    public Object get(String key) {
        return dataMap.get(key);
    }
    
    /**
     * 使用字符串键获取指定类型的数据字典
     * 
     * @param key 字典键
     * @param type 数据类型
     * @return 字典数据
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        Object data = dataMap.get(key);
        return data != null ? (T) data : null;
    }
    
    /**
     * 获取所有数据字典
     * 
     * @return 数据字典Map
     */
    public Map<String, Object> getDataMap() {
        return new HashMap<>(dataMap);
    }
    
    /**
     * 清空所有数据字典
     */
    public void clear() {
        dataMap.clear();
    }
    
    /**
     * 使用ProcessorType枚举检查是否包含指定键的数据字典
     * 
     * @param type 处理器类型枚举
     * @return 是否包含
     */
    public boolean containsKey(ProcessorType type) {
        return dataMap.containsKey(type.getKey());
    }
    
    /**
     * 使用字符串键检查是否包含指定键的数据字典
     * 
     * @param key 字典键
     * @return 是否包含
     */
    public boolean containsKey(String key) {
        return dataMap.containsKey(key);
    }
}
