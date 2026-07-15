package com.medical.record.service;

import com.medical.record.entity.CodingCompareResult;

import com.medical.record.entity.TripleCodingCompareResult;
import java.util.List;

/**
 * 编码对比服务接口
 * 负责临床编码和AI编码的对比分析
 * 
 * @author System
 * @version 1.0.0
 */
public interface ICodingCompareService {

    /**
     * 对比临床编码和AI编码
     * 对比条件：
     * 1. syxh一致
     * 2. 临床编码zdlx=0与AI编码IcdeType=31
     * 3. 比较临床编码zddm和AI编码IcdeCode_yy1
     * 
     * @param patIdList 患者ID列表
     * @return 对比结果列表
     */
    List<CodingCompareResult> compareCoding(List<String> patIdList);

    /**
     * 导出对比结果到Excel文件
     * 
     * @param patIdList 患者ID列表
     * @param filePath 导出文件路径
     * @return 导出文件路径
     */
    String exportCompareResultToExcel(List<String> patIdList, String filePath);
    /**
     * 按照出院日期范围对比临床编码和AI编码
     * 先从[u_medcardV10].[dbo].[vw_icde_yy]视图查处syxh，然后进行对比
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 对比结果列表
     */
    List<CodingCompareResult> compareCodingByCyrqRange(String startDate, String endDate);

    /**
     * 按照出院日期范围对比并导出到Excel
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param filePath 导出文件路径
     * @return 导出文件路径
     */
    String exportCompareResultByCyrqRange(String startDate, String endDate, String filePath);


    /**
     * 三方编码对比
     * 对比AI预测(flag=0)、临床医生填写(zdlx=0)、人工审核(flag=31)三方编码
     *
     * @param patIdList 患者ID列表
     * @return 三方对比结果列表
     */
    List<TripleCodingCompareResult> compareTripleCoding(List<String> patIdList);

    /**
     * 导出三方对比结果到Excel
     *
     * @param patIdList 患者ID列表
     * @param filePath 导出文件路径
     * @return 导出文件路径
     */
    String exportTripleCodingCompareResult(List<String> patIdList, String filePath);

    /**
     * 按照出院日期范围三方编码对比
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 三方对比结果列表
     */
    List<TripleCodingCompareResult> compareTripleCodingByCyrqRange(String startDate, String endDate);

    /**
     * 按照出院日期范围导出三方对比结果到Excel
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param filePath 导出文件路径
     * @return 导出文件路径
     */
    String exportTripleCodingCompareResultByCyrqRange(String startDate, String endDate, String filePath);

}
