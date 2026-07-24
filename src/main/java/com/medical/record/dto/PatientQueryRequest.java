package com.medical.record.dto;

import java.util.List;

public class PatientQueryRequest {
    
    private Integer pageNum = 1;
    private Integer pageSize = 20;
    private String syxh;
    private String blh;
    private String name;
    private String gender;
    private String department;
    private String diagnosisKeyword;
    private Integer ageMin;
    private Integer ageMax;
    private String sortField = "admissionDate";
    private String sortOrder = "desc";

    public Integer getPageNum() { return pageNum; }
    public void setPageNum(Integer pageNum) { this.pageNum = pageNum; }
    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }
    public String getSyxh() { return syxh; }
    public void setSyxh(String syxh) { this.syxh = syxh; }
    public String getBlh() { return blh; }
    public void setBlh(String blh) { this.blh = blh; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getDiagnosisKeyword() { return diagnosisKeyword; }
    public void setDiagnosisKeyword(String diagnosisKeyword) { this.diagnosisKeyword = diagnosisKeyword; }
    public Integer getAgeMin() { return ageMin; }
    public void setAgeMin(Integer ageMin) { this.ageMin = ageMin; }
    public Integer getAgeMax() { return ageMax; }
    public void setAgeMax(Integer ageMax) { this.ageMax = ageMax; }
    public String getSortField() { return sortField; }
    public void setSortField(String sortField) { this.sortField = sortField; }
    public String getSortOrder() { return sortOrder; }
    public void setSortOrder(String sortOrder) { this.sortOrder = sortOrder; }

    public int getValidPageNum() {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    public int getValidPageSize() {
        if (pageSize == null || pageSize < 1) {
            return 20;
        }
        return Math.min(pageSize, 100);
    }

    public boolean hasValidFilter() {
        return syxh != null || blh != null || name != null || gender != null
                || department != null || diagnosisKeyword != null
                || ageMin != null || ageMax != null;
    }

    public String getSortColumn() {
        return switch (sortField) {
            case "admissionDate" -> "ryrq";
            case "dischargeDate" -> "cyrq";
            case "name" -> "hzxm";
            default -> "ryrq";
        };
    }

    public String getOrderByClause() {
        String column = getSortColumn();
        String order = "desc".equalsIgnoreCase(sortOrder) ? "DESC" : "ASC";
        return column + " " + order;
    }
}