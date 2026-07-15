package com.medical.record.filter.impl;

import com.medical.record.enums.RecordType;
import com.medical.record.filter.RecordFilter;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 默认记录过滤器实现
 * 提供基于字符串包含的过滤逻辑
 */
public class DefaultRecordFilter implements RecordFilter {
    
    private final RecordType recordType;
    private final List<String> filters;
    
    public DefaultRecordFilter(RecordType recordType) {
        this.recordType = recordType;
        this.filters = new CopyOnWriteArrayList<>(recordType.getDefaultFilters());
    }
    
    public DefaultRecordFilter(RecordType recordType, String filterConfig) {
        this.recordType = recordType;
        this.filters = new CopyOnWriteArrayList<>();
        if (StringUtils.hasText(filterConfig)) {
            Arrays.stream(filterConfig.split(","))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .forEach(filters::add);
        }
    }
    
    @Override
    public RecordType getRecordType() {
        return recordType;
    }
    
    @Override
    public boolean shouldFilter(String recordName) {
        if (recordName == null || recordName.isEmpty()) {
            return true;
        }
        
        boolean matchesFilter = filters.stream()
                .anyMatch(filter -> filter != null && !filter.isEmpty() && recordName.contains(filter));
        
        if (recordType.isReverseFilter()) {
            return !matchesFilter;
        } else {
            return matchesFilter;
        }
    }
    
    @Override
    public List<String> getFilters() {
        return new ArrayList<>(filters);
    }
    
    @Override
    public void addFilter(String filter) {
        if (StringUtils.hasText(filter) && !filters.contains(filter)) {
            filters.add(filter);
        }
    }
    
    @Override
    public void removeFilter(String filter) {
        filters.remove(filter);
    }
    
    @Override
    public void clearFilters() {
        filters.clear();
    }
    
    @Override
    public String toString() {
        return String.format("DefaultRecordFilter{type=%s, filters=%s}", 
                recordType.getDisplayName(), filters);
    }
}
