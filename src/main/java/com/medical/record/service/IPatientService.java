package com.medical.record.service;

import com.medical.record.common.PageResult;
import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.SearchPatientPageRequest;

import java.util.List;
import java.util.Map;

/**
 * 患者信息服务接口
 * 定义患者信息查询的标准操作
 *
 * 设计原则：
 * 1. 接口隔离原则：提供清晰的单一职责方法
 * 2. 依赖倒置原则：上层服务依赖抽象接口，不关心具体实现
 * 3. 开闭原则：通过策略模式支持扩展新的数据源，无需修改接口
 */
public interface IPatientService {

    /**
     * 根据首页序号获取患者信息
     * @param syxh 首页序号
     * @return 患者信息，未找到返回null
     */
    CaseCoding getPatientBySyxh(String syxh);

    /**
     * 多条件组合搜索患者信息
     * 支持的搜索条件：syxh(首页序号)、blh(病案号)、name(姓名)、dischargeDate(出院时间)
     * @param params 搜索参数Map，至少需要一个有效条件
     * @return 匹配的第一个患者信息，未找到返回null
     */
    List<CaseCoding> searchPatientsByParams(Map<String, String> params);

    /**
     * 根据关键字模糊搜索患者
     * 支持首页序号、病案号、姓名等字段的模糊匹配
     * @param keyword 搜索关键字
     * @return 匹配的第一个患者信息，未找到返回null
     */
    CaseCoding searchPatients(String keyword);

    /**
     * 获取所有患者信息
     * @return 所有患者信息列表，查询失败返回null
     */
    CaseCoding getAllPatients();

    /**
     * 获取所有患者信息列表
     * @return 所有患者信息列表
     */
    List<CaseCoding> getAllPatientsList();

    /**
     * 分页搜索患者信息
     * @param request 分页搜索请求，包含搜索参数和分页信息
     * @return 分页患者信息结果
     */
    PageResult<CaseCoding> searchPatientsByParamsPageable(SearchPatientPageRequest request);

    /**
     * 获取当前查询数据源类型
     * @return 数据源标识："json"或"database"
     */
    String getQuerySource();

    /**
     * 设置查询数据源
     * 切换后会自动清空缓存，确保数据一致性
     * @param source 数据源标识："json"或"database"
     */
    void setQuerySource(String source);
}
