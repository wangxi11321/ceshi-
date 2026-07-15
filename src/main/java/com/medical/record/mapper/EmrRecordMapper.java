package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.EmrRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 电子病历记录 Mapper接口
 * 对应C#中的EmrRecordQuery查询
 * 
 * @author System
 * @version 1.0.0
 */
//@Mapper
//@DS("emrDb")
public interface EmrRecordMapper {

    /**
     * 根据患者ID列表查询电子病历记录
     * 
     * @param patIdList 患者ID列表
     * @return 电子病历记录列表
     */
    List<EmrRecord> selectEmrRecordsByPatIdList(@Param("patIdList") List<String> patIdList);

    /**
     * 根据患者ID列表查询转入、转出和有创操作诊疗记录
     * 
     * @param patIdList 患者ID列表
     * @return 电子病历记录列表
     */
    List<EmrRecord> selectTransferAndInvasiveRecordsByPatIdList(@Param("patIdList") List<String> patIdList);
}