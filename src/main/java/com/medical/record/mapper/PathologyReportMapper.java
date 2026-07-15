package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.RisResults;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 病理报告 Mapper接口
 * 对应C#中的PathologyReportQuery查询
 * 
 * @author System
 * @version 1.0.0
 */
@Mapper
@DS("reportDb")
public interface PathologyReportMapper {

    /**
     * 根据患者ID列表查询病理报告
     * 
     * @param patIdList 患者ID列表
     * @return 病理报告列表
     */
    List<RisResults> selectPathologyReportsByPatIdList(@Param("patIdList") List<String> patIdList);
}