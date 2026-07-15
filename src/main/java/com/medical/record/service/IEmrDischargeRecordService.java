package com.medical.record.service;

import com.medical.record.dto.*;

/**
 * 电子病历出院记录信息服务接口
 * <p>
 * 提供HIS系统与电子病历系统对接的出院记录信息查询功能
 * 对应接口：POST /api/v1/emr/discharge/record
 * <p>
 * 文档版本：v1.2
 * 最后更新：2026-03-27
 * 适用范围：医疗信息系统集成
 *
 * @author System
 * @version 1.0.0
 */
public interface IEmrDischargeRecordService {

    /**
     * 获取出院记录详细信息
     * <p>
     * 根据模板ID和首页序号查询完整的出院记录信息
     * 各字段通过DLDM代码标识，便于前端动态渲染和国际化处理
     * <p>
     * 注意：患者基本信息、住院信息、医护人员信息已通过其他系统维护，本接口不再重复返回
     *
     * @param request 出院记录请求DTO，包含template_id和syxh
     * @return 出院记录详细信息响应DTO，若未找到则返回null
     */
    DischargeRecordDetailResponse getDischargeRecordDetail(DischargeRecordRequest request);

    /**
     * 获取住院简要病史
     * <p>
     * 根据首页序号获取患者的住院简要病史信息
     * DLDM代码：DLDM.104
     *
     * @param syxh 首页序号
     * @return 住院简要病史内容
     */
    String getBriefHistory(String syxh,DischargeRecordResponse dischargeRecordResponse);

    /**
     * 获取辅助检查结果
     * <p>
     * 根据首页序号获取患者的辅助检查结果
     * 包括检验结果和检查结果
     * DLDM代码：DLDM.441
     *
     * @param syxh 首页序号
     * @return 辅助检查结果内容
     */
    String getAuxiliaryExams(String syxh,CaseCoding caseCoding);

    /**
     * 获取入院诊断
     * <p>
     * 根据首页序号获取患者的入院诊断信息
     * DLDM代码：DLDM.558
     *
     * @param syxh 首页序号
     * @return 入院诊断内容
     */
    String getAdmissionDiag(String syxh,CaseCoding caseCoding);

    /**
     * 获取诊疗经过
     * <p>
     * 根据首页序号获取患者的诊疗经过信息
     * DLDM代码：DLDM.368
     *
     * @param syxh 首页序号
     * @return 诊疗经过内容
     */
    String getTreatmentCourse(String syxh,DischargeRecordResponse dischargeRecordResponse);

    /**
     * 获取出院情况
     * <p>
     * 根据首页序号获取患者的出院情况信息
     * DLDM代码：DLDM.342
     *
     * @param syxh 首页序号
     * @return 出院情况内容
     */
    String getDischargeCondition(String syxh,DischargeRecordResponse dischargeRecordResponse);

    /**
     * 获取出院时症状与体征
     * <p>
     * 根据首页序号获取患者出院时的症状与体征信息
     * DLDM代码：DLDM.342.1
     *
     * @param syxh 首页序号
     * @return 出院时症状与体征内容
     */
    String getDischargeSymptomsSigns(String syxh,DischargeRecordResponse dischargeRecordResponse);

    /**
     * 获取出院医嘱
     * <p>
     * 根据首页序号获取患者的出院医嘱信息
     * DLDM代码：DLDM.581
     *
     * @param syxh 首页序号
     * @return 出院医嘱内容
     */
    String getDischargeAdvice(String syxh,DischargeRecordResponse dischargeRecordResponse);
}
