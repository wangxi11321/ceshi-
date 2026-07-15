package com.medical.record.service;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.*;

import java.util.List;

/**
 * 数据处理服务接口
 * 负责处理医疗记录数据的转换和整合
 */
public interface IDataProcessingService {

    /**
     * 将患者列表转换为CaseCoding列表
     * @param patients 患者列表
     * @return CaseCoding列表
     */
    List<CaseCoding> convertToCaseCoding(List<com.medical.record.entity.Patients> patients);

    /**
     * 处理病例数据
     * @param caseCodingList 病例编码列表
     * @param emrRecords 电子病历记录列表
     * @param diagCodes 诊断编码列表
     * @param procedures 手术操作列表
     * @param medicalOrders 医嘱列表
     * @param risResults 检查结果列表
     * @param pathologyResults 病理结果列表
     * @param examResults 检验结果项列表
     * @param uncategorizedSurgeries 未归档手术记录列表
     * @param ecgResults 心电图结果列表
     * @param unregisteredProcedures 未登记手术操作列表
     */
    void processCaseData(List<CaseCoding> caseCodingList, List<EmrRecord> emrRecords,
                        List<MainCode> diagCodes, List<Procedures> procedures,
                        List<TempMedicalOrders> medicalOrders, List<RisResults> risResults,
                        List<RisResults> pathologyResults, List<ExamResult> examResults,
                        List<UncategorizedSurgeries> uncategorizedSurgeries, List<EcgResult> ecgResults,
                        List<Procedures> unregisteredProcedures);
}
