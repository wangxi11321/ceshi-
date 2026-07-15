package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.record.entity.PredictionLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS("aiDb")
public interface PredictionLogMapper extends BaseMapper<PredictionLog> {
}
