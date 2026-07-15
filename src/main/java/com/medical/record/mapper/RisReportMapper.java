package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.RisResults;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 检查检验报告 Mapper接口
 * 对应C#中的RisReportQuery查询
 * 
 * @author System
 * @version 1.0.0
 */
@Mapper
@DS("reportDb")
public interface RisReportMapper {

    /**
     * 根据患者ID列表查询检查检验报告
     * 
     * @param patIdList 患者ID列表
     * @return 检查检验报告列表
     */
    List<RisResults> selectRisReportsByPatIdList(@Param("patIdList") List<String> patIdList);
}