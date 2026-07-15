package com.medical.record.service.source;

import com.medical.record.dto.CaseCoding;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 患者数据源策略接口
 * 应用策略模式：定义数据访问算法的接口，支持JSON文件和数据库两种数据源
 */
public interface PatientDataSourceStrategy {

    /**
     * 获取数据源类型标识
     * @return 数据源类型：json 或 database
     */
    String getSourceType();

    /**
     * 根据首页序号获取患者信息
     * @param syxh 首页序号
     * @return 患者信息
     */
    CaseCoding getPatientBySyxh(String syxh) throws IOException;

    /**
     * 多条件搜索患者信息
     * @param params 搜索参数
     * @return 患者信息
     */
    List<CaseCoding> searchPatientsByParams(Map<String, String> params) throws IOException;

    /**
     * 多条件搜索患者信息（支持分页）
     * @param params 搜索参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 患者信息
     */
    List<CaseCoding> searchPatientsByParams(Map<String, String> params, int pageNum, int pageSize) throws IOException;

    /**
     * 根据关键字搜索患者信息
     * @param keyword 搜索关键字
     * @return 患者信息
     */
    CaseCoding searchPatients(String keyword) throws IOException;

    /**
     * 获取所有患者信息
     * @return 所有患者信息
     */
    CaseCoding getAllPatients() throws IOException;

    /**
     * 获取所有患者信息列表
     * @return 所有患者信息列表
     */
    List<CaseCoding> getAllPatientsList() throws IOException;

    /**
     * 多条件搜索患者总数
     * @param params 搜索参数
     * @return 符合条件的患者总数
     */
    int countPatientsByParams(Map<String, String> params) throws IOException;
}
