package com.medical.record.dto;

import lombok.Data;

import java.util.Map;

/**
 * 患者分页搜索请求DTO
 * 支持多条件组合查询和分页参数
 */
@Data
public class SearchPatientPageRequest {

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
     * 搜索参数
     * 支持的参数：syxh(首页序号)、blh(病案号)、name(姓名)、dischargeDate(出院时间)
     */
    private Map<String, String> params;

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
     * 获取分页起始索引（用于内存分页）
     */
    public int getStartIndex() {
        return (getValidPageNum() - 1) * getValidPageSize();
    }

    /**
     * 获取分页结束索引（用于内存分页）
     */
    public int getEndIndex(int total) {
        return Math.min(getStartIndex() + getValidPageSize(), total);
    }
}
