package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.ExamResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 检验结果项 Mapper接口
 * 对应ExamResult表
 * 
 * @author System
 * @version 1.0.0
 */
@Mapper
@DS("examDb")
public interface ExamResultMapper {

    /**
     * 根据患者ID列表查询检验结果项
     * 
     * @param patIdList 患者ID列表
     * @return 检验结果项列表
     */
    List<ExamResult> selectExamResultsByPatIdList(@Param("patIdList") List<String> patIdList);
}
