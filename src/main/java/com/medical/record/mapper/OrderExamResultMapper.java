package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.OrderExamResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * HIS检验报告 Mapper接口 (orderDb/THIS4)
 * 从 ZY_BRSYK + VW_YS_REPORT + VW_SF_YJJGK + SF_YS_REPORT_CLASS 联合查询 LIS 检验报告
 *
 * @author System
 * @version 1.0.0
 */
@Mapper
@DS("orderDb")
public interface OrderExamResultMapper {

    /**
     * 根据首页序号列表查询检验报告
     *
     * @param syxhList 首页序号列表
     * @return 检验报告列表
     */
    List<OrderExamResult> selectOrderExamResultsBySyxhList(@Param("syxhList") List<String> syxhList);
}
