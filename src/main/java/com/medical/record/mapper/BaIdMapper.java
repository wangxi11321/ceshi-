package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.BaId;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 病案ID Mapper接口
 * 对应C#中的BaIdQuery查询
 * 
 * @author System
 * @version 1.0.0
 */
@Mapper
@DS("baDb")
public interface BaIdMapper {

    /**
     * 查询病案登记信息
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 病案ID列表
     */
    List<BaId> selectBaIdByTimeRange(@Param("startTime") String startTime,
                                    @Param("endTime") String endTime);

}