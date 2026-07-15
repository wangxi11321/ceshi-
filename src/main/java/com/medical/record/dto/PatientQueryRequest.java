package com.medical.record.dto;

import lombok.Data;

import java.util.List;

/**
 * 患者查询请求DTO
 * 支持分页、过滤、排序功能
 * 
 * 设计说明：
 * 1. 支持多条件组合查询
 * 2. 支持分页参数
 * 3. 支持排序参数
 * 4. 所有条件均为可选，提高查询灵活性
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class PatientQueryRequest {
    
    /**
     * 页码（从1开始）
     * 默认值为1
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     * 默认值为20，最大值为100
     */
    private Integer pageSize = 20;
    
    /**
     * 首页序号
     */
    private String syxh;
    
    /**
     * 病案号
     */
    private String blh;
    
    /**
     * 患者姓名（支持模糊查询）
     */
    private String name;
    
    /**
     * 性别（男/女）
     */
    private String gender;
    
    /**
     * 科室名称
     */
    private String department;
    
    /**
     * 诊断关键字（支持模糊查询）
     */
    private String diagnosisKeyword;
    
    /**
     * 年龄范围-最小值
     */
    private Integer ageMin;
    
    /**
     * 年龄范围-最大值
     */
    private Integer ageMax;
    
    /**
     * 排序字段
     * 支持：admissionDate（入院日期）、dischargeDate（出院日期）、name（姓名）
     */
    private String sortField = "admissionDate";
    
    /**
     * 排序方式
     * 可选值：asc（升序）、desc（降序）
     * 默认值为desc
     */
    private String sortOrder = "desc";
    
    /**
     * 获取有效的页码
     */
    public int getValidPageNum() {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }
    
    /**
     * 获取有效的每页大小
     */
    public int getValidPageSize() {
        if (pageSize == null || pageSize < 1) {
            return 20;
        }
        return Math.min(pageSize, 100); // 最大100条
    }
    
    /**
     * 检查是否有有效的过滤条件
     */
    public boolean hasValidFilter() {
        return syxh != null || blh != null || name != null || gender != null
                || department != null || diagnosisKeyword != null
                || ageMin != null || ageMax != null;
    }
    
    /**
     * 获取排序字段的数据库列名
     */
    public String getSortColumn() {
        return switch (sortField) {
            case "admissionDate" -> "ryrq";
            case "dischargeDate" -> "cyrq";
            case "name" -> "hzxm";
            default -> "ryrq";
        };
    }
    
    /**
     * 获取排序SQL片段
     */
    public String getOrderByClause() {
        String column = getSortColumn();
        String order = "desc".equalsIgnoreCase(sortOrder) ? "DESC" : "ASC";
        return column + " " + order;
    }
}
