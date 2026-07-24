package com.medical.record.dto;

import java.util.Map;

public class SearchPatientPageRequest {

    private Integer pageNum = 1;
    private Integer pageSize = 20;
    private Map<String, String> params;

    public Integer getPageNum() { return pageNum; }
    public void setPageNum(Integer pageNum) { this.pageNum = pageNum; }
    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }
    public Map<String, String> getParams() { return params; }
    public void setParams(Map<String, String> params) { this.params = params; }

    public int getValidPageNum() {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    public int getValidPageSize() {
        if (pageSize == null || pageSize < 1) {
            return 20;
        }
        return Math.min(pageSize, 100);
    }

    public int getStartIndex() {
        return (getValidPageNum() - 1) * getValidPageSize();
    }

    public int getEndIndex(int total) {
        return Math.min(getStartIndex() + getValidPageSize(), total);
    }
}