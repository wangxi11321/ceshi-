package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.AiCoding;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI编码 Mapper接口
 * 对应AI编码SQL查询
 * 
 * @author System
 * @version 1.0.0
 */
@Mapper
@DS("baDb")
public interface AiCodingMapper {

    /**
     * 根据患者ID列表查询AI编码信息
     * 
     * @param patIdList 患者ID列表
     * @return AI编码信息列表
     */
    List<AiCoding> selectAiCodingByPatIdList(@Param("patIdList") List<String> patIdList);
    /**
     * 根据出院日期范围查询首页序号列表
     * 从[u_medcardV10].[dbo].[vw_icde_yy]视图查询
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 首页序号列表
     */
    List<String> selectSyxhByCyrqRangeFromVwIcde(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
