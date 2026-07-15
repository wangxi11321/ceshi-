package com.medical.record.service;

import com.medical.record.dto.DiagnosisResponse;
import com.medical.record.dto.DischargeRecordResponse;
import com.medical.record.dto.MedicalRecordDataContainer;

import java.util.Map;

/**
 * 出院记录服务接口
 * 提供出院记录相关的业务处理功能
 * 
 * @author System
 * @version 1.0.0
 */
public interface IDischargeRecordService {

   
    /**
     * 根据首页序号生成出院记录
     * 实现数据查询优先级逻辑：优先从JSON数据源查询，若不存在则查询数据库
     * 
     * @param syxh 首页序号
     * @return 出院记录响应对象
     */
    DischargeRecordResponse generateDischargeRecord(String syxh);

    /**
     * 获取出院诊断信息
     * 根据首页序号获取患者的出院诊断信息
     * 
     * @param syxh 首页序号
     * @return 出院诊断信息响应对象
     */
    DiagnosisResponse getDischargeDiagnosis(String syxh);

    /**
     * 获取辅助检查结果
     * 根据首页序号获取患者的辅助检查结果
     * 包括检验结果和检查结果
     * 
     * @param syxh 首页序号
     * @return 辅助检查结果映射（键为检查类型和名称，值为检查结果）
     */
    Map<String, String> getAuxiliaryExams(String syxh);

    /**
     * 获取入院诊断信息
     * 根据首页序号获取患者的入院诊断信息
     * 
     * @param syxh 首页序号
     * @return 入院诊断信息（格式化为字符串）
     */
    String getAdmissionDiagnosis(String syxh);

    /**
     * 从医疗记录容器中提取入院诊断信息
     * 支持多种格式的入院诊断表述
     * 
     * @param container 医疗记录数据容器
     * @return 提取的入院诊断字符串
     */
    String extractAdmissionDiagnosis(MedicalRecordDataContainer container);

    /**
     * 从文本中提取诊断信息
     * 支持多种格式的诊断表述
     * 
     * @param text 文本内容
     * @return 提取的诊断字符串
     */
    String extractDiagnosisFromText(String text);

    /**
     * 格式化诊断项
     * 将诊断内容中的序号项提取并格式化
     * 
     * @param diagnosisContent 诊断内容
     * @return 格式化后的诊断字符串
     */
    String formatDiagnosisItems(String diagnosisContent);

    /**
     * 清理诊断文本
     * 移除多余的空格、特殊字符等
     * 
     * @param text 原始文本
     * @return 清理后的文本
     */
    String cleanDiagnosisText(String text);

    /**
     * 计算诊断项数量
     * 
     * @param diagnosis 诊断字符串
     * @return 诊断项数量
     */
    int countDiagnosisItems(String diagnosis);

    /**
     * 格式化诊断响应为字符串
     * 
     * @param diagnosisResponse 诊断响应对象
     * @return 格式化后的诊断字符串
     */
    String formatDiagnosis(DiagnosisResponse diagnosisResponse);
}
