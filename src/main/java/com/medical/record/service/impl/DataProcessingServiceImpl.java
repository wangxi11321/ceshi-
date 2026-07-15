package com.medical.record.service.impl;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.*;
import com.medical.record.processor.batch.BatchProcessingManager;
import com.medical.record.processor.converter.PatientDataConverter;
import com.medical.record.service.IDataProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 数据处理服务实现类（重构版）
 * 负责协调各个组件完成医疗记录数据的转换和整合
 *
 * 重构说明：
 * 1. 拆分职责，每个组件负责单一职责
 * 2. 使用依赖注入管理组件协作
 * 3. 提高代码可维护性和可测试性
 * 4. 保留原有的高性能和线程安全特性
 */
@Service
public class DataProcessingServiceImpl implements IDataProcessingService {

    private static final Logger logger = LoggerFactory.getLogger(DataProcessingServiceImpl.class);

    @Autowired
    private PatientDataConverter patientDataConverter;

    @Autowired
    private BatchProcessingManager batchProcessingManager;

    /**
     * 将患者列表转换为CaseCoding列表
     * 委托给PatientDataConverter处理
     *
     * @param patients 患者列表
     * @return CaseCoding列表
     */
    @Override
    public List<CaseCoding> convertToCaseCoding(List<Patients> patients) {
        logger.info("开始转换患者数据为CaseCoding对象");

        List<CaseCoding> result = patientDataConverter.convertToCaseCoding(patients);

        logger.info("成功转换{}个患者数据为CaseCoding对象", result.size());
        return result;
    }

    /**
     * 处理病例数据
     * 委托给BatchProcessingManager处理，实现高效并行处理
     *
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
    @Override
    public void processCaseData(List<CaseCoding> caseCodingList, List<EmrRecord> emrRecords,
                               List<MainCode> diagCodes, List<Procedures> procedures,
                               List<TempMedicalOrders> medicalOrders, List<RisResults> risResults,
                               List<RisResults> pathologyResults, List<ExamResult> examResults,
                               List<UncategorizedSurgeries> uncategorizedSurgeries, List<EcgResult> ecgResults,
                               List<Procedures> unregisteredProcedures) {

        logger.info("开始处理{}个病例的数据", caseCodingList.size());

        // 委托给批处理管理器，它负责协调所有组件完成并行处理
        batchProcessingManager.processBatchData(
                caseCodingList, emrRecords, diagCodes, procedures,
                medicalOrders, risResults, pathologyResults, examResults, uncategorizedSurgeries, ecgResults, unregisteredProcedures);

        logger.info("完成{}个病例的数据处理", caseCodingList.size());
    }


}
