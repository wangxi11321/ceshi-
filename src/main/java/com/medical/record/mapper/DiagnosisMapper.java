package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.MainCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 诊断信息 Mapper接口
 * 对应C#中的DiagnosisQuery查询
 * 
 * @author System
 * @version 1.0.0
 */
@Mapper
@DS("baDb")
public interface DiagnosisMapper {

    /**
     * 根据患者ID列表查询诊断信息
     * 
     * @param patIdList 患者ID列表
     * @return 诊断信息列表
     */
    List<MainCode> selectDiagnosisByPatIdList(@Param("patIdList") List<String> patIdList);
}