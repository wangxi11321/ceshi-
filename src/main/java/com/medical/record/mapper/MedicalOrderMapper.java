package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.TempMedicalOrders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 医嘱信息 Mapper接口
 * 对应C#中的MedicalOrderQuery查询
 * 
 * @author System
 * @version 1.0.0
 */
@Mapper
@DS("orderDb")
public interface MedicalOrderMapper {

    /**
     * 根据患者ID列表查询医嘱信息
     * 
     * @param syxhList 患者ID列表
     * @return 医嘱信息列表
     */
    List<TempMedicalOrders> selectMedicalOrdersBySyxhList(@Param("syxhList") List<String> syxhList);
}