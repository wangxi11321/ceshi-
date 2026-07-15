package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.Procedures;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 手术操作信息 Mapper接口
 * 对应C#中的ProcedureQuery查询
 * 
 * @author System
 * @version 1.0.0
 */
@Mapper
@DS("baDb")
public interface ProcedureMapper {

    /**
     * 根据患者ID列表查询手术操作信息
     * 
     * @param patIdList 患者ID列表
     * @return 手术操作信息列表
     */
    List<Procedures> selectProceduresByPatIdList(@Param("patIdList") List<String> patIdList);

    /**
     * 根据患者ID列表查询未登记的手术操作信息
     * 
     * @param patIdList 患者ID列表
     * @return 未登记的手术操作信息列表
     */
    List<Procedures> selectUnregisteredProceduresByPatIdList(@Param("patIdList") List<String> patIdList);
}