package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.record.entity.MedicalRecordPrediction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 医疗记录预测编码Mapper接口
 * 用于操作medical_record_prediction表
 */
@Mapper
@DS("aiDb")
public interface MedicalRecordPredictionMapper extends BaseMapper<MedicalRecordPrediction> {

    /**
     * 根据syxh查询预测记录
     *
     * @param syxh 首页序号
     * @return 预测记录
     */
    MedicalRecordPrediction selectBySyxh(@Param("syxh") String syxh);

    /**
     * 批量插入预测记录（忽略重复）
     *
     * @param records 预测记录列表
     * @return 影响的行数
     */
    int batchInsertIgnore(@Param("records") List<MedicalRecordPrediction> records);


    /**
     * 查询已存在的数据
     * @param syxhList
     * @return
     */
    List<String> selectExistingSyxhByList(@Param("syxhList") List<String> syxhList);

    /**
     * 根据syxh列表查询AI预测结果（flag=0主要诊断）
     *
     * @param syxhList syxh列表
     * @return AI预测记录列表
     */
    List<MedicalRecordPrediction> selectAiPredictionBySyxhList(@Param("syxhList") List<String> syxhList);

    /**
     * 根据出院日期范围查询AI预测结果（flag=0主要诊断）
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return AI预测记录列表
     */
    List<MedicalRecordPrediction> selectAiPredictionByCyrqRange(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);
}
