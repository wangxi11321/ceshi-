package com.medical.record.service.impl;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * 日期范围计算器
 * 负责计算日期和月份范围
 * 
 * @author System
 * @version 1.0.0
 */
@Component
public class DateRangeCalculator {
    
    /**
     * 计算月份范围
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 月份列表
     */
    public List<YearMonth> calculateMonthRange(LocalDate startDate, LocalDate endDate) {
        List<YearMonth> months = new ArrayList<>();
        YearMonth current = YearMonth.from(startDate);
        YearMonth end = YearMonth.from(endDate);
        
        while (!current.isAfter(end)) {
            months.add(current);
            current = current.plusMonths(1);
        }
        
        return months;
    }
    
    /**
     * 计算日期范围
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 日期列表
     */
    public List<LocalDate> calculateDateRange(LocalDate startDate, LocalDate endDate) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate current = startDate;
        
        while (!current.isAfter(endDate)) {
            dates.add(current);
            current = current.plusDays(1);
        }
        
        return dates;
    }
    
    /**
     * 验证日期范围是否有效
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 是否有效
     */
    public boolean isValidDateRange(LocalDate startDate, LocalDate endDate) {
        return !startDate.isAfter(endDate);
    }
}
