package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.Patients;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 患者信息 Mapper接口
 * 对应C#中的PatientQuery查询
 *
 * @author System
 * @version 1.0.0
 */
//@Mapper
//@DS("mainDb")
public interface PatientMapper {

    /**
     * 根据患者ID列表查询患者信息
     *
     * @param patidList 患者ID列表
     * @return 患者信息列表
     */
    List<Patients> selectPatientsByPatIdList(@Param("patIdList") List<String> patidList);

    /**
     * 多条件查询患者信息（支持分页）
     * 支持的参数：syxh(首页序号)、blh(病案号)、name(姓名)、department(科室)
     *
     * @param params 查询参数Map
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 患者信息列表
     */
    List<Patients> selectPatientsByParams(@Param("params") Map<String, String> params, @Param("pageNum") int pageNum, @Param("pageSize") int pageSize);

    /**
     * 查询所有患者信息
     *
     * @return 所有患者信息列表
     */
    List<Patients> selectAllPatients();

    /**
     * 多条件查询患者总数
     * 支持的参数：syxh(首页序号)、blh(病案号)、name(姓名)、department(科室)
     *
     * @param params 查询参数Map
     * @return 符合条件的患者总数
     */
    int countPatientsByParams(@Param("params") Map<String, String> params);
}