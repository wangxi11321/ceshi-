package com.medical.record.filter;

import com.medical.record.enums.RecordType;

/**
 * 记录过滤器接口
 * 定义记录过滤的标准规范
 */
public interface RecordFilter {
    
    /**
     * 获取记录类型
     * @return 记录类型枚举
     */
    RecordType getRecordType();
    
    /**
     * 判断是否应该过滤该记录
     * @param recordName 记录名称
     * @return true表示应该过滤，false表示不过滤
     */
    boolean shouldFilter(String recordName);
    
    /**
     * 获取过滤器列表
     * @return 过滤条件列表
     */
    java.util.List<String> getFilters();
    
    /**
     * 添加过滤条件
     * @param filter 过滤条件
     */
    void addFilter(String filter);
    
    /**
     * 移除过滤条件
     * @param filter 过滤条件
     */
    void removeFilter(String filter);
    
    /**
     * 清空所有过滤条件
     */
    void clearFilters();
}
