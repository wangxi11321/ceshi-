package com.medical.record.common;

import java.util.List;

/**
 * 分页查询结果封装类
 * 提供标准化的分页数据结构
 * 
 * 设计说明：
 * 1. 统一分页响应格式，便于前端处理分页逻辑
 * 2. 包含完整的分页元数据（总数、页码、页大小等）
 * 3. 支持泛型，适配各种数据类型
 * 
 * @param <T> 数据项类型
 * @author System
 * @version 1.0.0
 */
public class PageResult<T> {
    
    /**
     * 当前页码（从1开始）
     */
    private int pageNum;
    
    /**
     * 每页大小
     */
    private int pageSize;
    
    /**
     * 总记录数
     */
    private long total;
    
    /**
     * 总页数
     */
    private int pages;
    
    /**
     * 当前页数据列表
     */
    private List<T> list;
    
    /**
     * 是否有下一页
     */
    private boolean hasNextPage;
    
    /**
     * 是否有上一页
     */
    private boolean hasPreviousPage;
    
    /**
     * 是否为第一页
     */
    private boolean isFirstPage;
    
    /**
     * 是否为最后一页
     */
    private boolean isLastPage;

    public PageResult() {
    }

    public PageResult(int pageNum, int pageSize, long total, List<T> list) {
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        this.list = list;
        this.pages = (int) Math.ceil((double) total / pageSize);
        this.hasNextPage = pageNum < pages;
        this.hasPreviousPage = pageNum > 1;
        this.isFirstPage = pageNum == 1;
        this.isLastPage = pageNum == pages || pages == 0;
    }

    /**
     * 创建分页结果
     */
    public static <T> PageResult<T> of(int pageNum, int pageSize, long total, List<T> list) {
        return new PageResult<>(pageNum, pageSize, total, list);
    }

    /**
     * 创建空分页结果
     */
    public static <T> PageResult<T> empty(int pageNum, int pageSize) {
        return new PageResult<>(pageNum, pageSize, 0, java.util.Collections.emptyList());
    }

    // Getters and Setters
    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        this.pages = pages;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public boolean isHasNextPage() {
        return hasNextPage;
    }

    public void setHasNextPage(boolean hasNextPage) {
        this.hasNextPage = hasNextPage;
    }

    public boolean isHasPreviousPage() {
        return hasPreviousPage;
    }

    public void setHasPreviousPage(boolean hasPreviousPage) {
        this.hasPreviousPage = hasPreviousPage;
    }

    public boolean isFirstPage() {
        return isFirstPage;
    }

    public void setFirstPage(boolean firstPage) {
        isFirstPage = firstPage;
    }

    public boolean isLastPage() {
        return isLastPage;
    }

    public void setLastPage(boolean lastPage) {
        isLastPage = lastPage;
    }
}
