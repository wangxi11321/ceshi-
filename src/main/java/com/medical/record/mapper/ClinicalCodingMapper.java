package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.ClinicalCoding;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 临床编码 Mapper接口
 * 对应临床编码SQL查询
 * 
 * @author System
 * @version 1.0.0
 */
@Mapper
@DS("orderDb")
public interface ClinicalCodingMapper {

    /**
     * 根据患者ID列表查询临床编码信息
     * 
     * @param patIdList 患者ID列表
     * @return 临床编码信息列表
     */
    List<ClinicalCoding> selectClinicalCodingByPatIdList(@Param("patIdList") List<String> patIdList);
}
