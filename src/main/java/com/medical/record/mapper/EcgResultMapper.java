package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.EcgResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 心电图结果 Mapper接口
 * 
 * @author 系统生成
 * @version 1.0.0
 */
@Mapper
@DS("ecgDb")
public interface EcgResultMapper {

    /**
     * 根据患者ID列表查询心电图结果
     * 
     * @param patIdList 患者ID列表
     * @return 心电图结果列表
     */
    List<EcgResult> selectEcgResultsByPatIdList(@Param("patIdList") List<String> patIdList);
}
