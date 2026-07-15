package com.medical.record.service;

import com.medical.record.enums.RecordType;
import com.medical.record.filter.RecordFilterFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 记录过滤服务类
 * 提供统一的记录过滤接口，委托给RecordFilterFactory处理
 * 对应C#版本的FilterRecord类
 */
@Service
public class FilterRecordService {
    
    private static final Logger logger = LoggerFactory.getLogger(FilterRecordService.class);
    
    private final RecordFilterFactory filterFactory;
    
    @Autowired
    public FilterRecordService(RecordFilterFactory filterFactory) {
        this.filterFactory = filterFactory;
    }
    
    
    /**
     * 通用过滤方法，根据记录类型判断是否应该过滤
     * @param recordType 记录类型
     * @param recordName 记录名称
     * @return true表示应该过滤，false表示不过滤
     */
    public boolean shouldFilter(RecordType recordType, String recordName) {
        return filterFactory.shouldFilter(recordType, recordName);
    }
    
    /**
     * 获取指定记录类型的过滤条件列表
     * @param recordType 记录类型
     * @return 过滤条件列表
     */
    public List<String> getFilters(RecordType recordType) {
        return filterFactory.getFilters(recordType);
    }
    
  
    
    /**
     * 为指定记录类型添加过滤条件
     * @param recordType 记录类型
     * @param filter 过滤条件
     */
    public void addFilter(RecordType recordType, String filter) {
        filterFactory.addFilter(recordType, filter);
    }
    
    /**
     * 从指定记录类型移除过滤条件
     * @param recordType 记录类型
     * @param filter 过滤条件
     */
    public void removeFilter(RecordType recordType, String filter) {
        filterFactory.removeFilter(recordType, filter);
    }
    
    /**
     * 清空指定记录类型的所有过滤条件
     * @param recordType 记录类型
     */
    public void clearFilters(RecordType recordType) {
        filterFactory.clearFilters(recordType);
    }
}
