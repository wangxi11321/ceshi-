package com.medical.record.service.impl;

import com.google.common.collect.Lists;
import com.medical.record.dto.MedicalRecordDataContainer;
import com.medical.record.entity.*;
import com.medical.record.mapper.*;
import com.medical.record.util.ExamResultConverter;
import com.medical.record.service.IMedicalRecordDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 医疗记录数据获取服务实现类
 * 负责统一获取患者的各类医疗记录数据
 *
 * 设计说明：
 * 1. 使用并行处理提高大数据集查询效率
 * 2. 实现异步编程模型，提高系统响应性
 * 3. 增强错误处理和日志记录
 * 4. 使用线程池管理并发任务
 *
 * @author System
 * @version 1.0.0
 */
@Service
public class MedicalRecordDataServiceImpl implements IMedicalRecordDataService {

    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordDataServiceImpl.class);

    @Autowired
    private DiagnosisMapper diagnosisMapper;

    @Autowired
    private ProcedureMapper procedureMapper;

    @Autowired
    private EmrRecordMapper emrRecordMapper;

    @Autowired
    private MedicalOrderMapper medicalOrderMapper;

    @Autowired
    private RisReportMapper risReportMapper;

    @Autowired
    private PathologyReportMapper pathologyReportMapper;

    @Autowired
    private ExamResultMapper examResultMapper;

    @Autowired
    private OrderExamResultMapper orderExamResultMapper;

    @Autowired
    private UncategorizedSurgeriesMapper UncategorizedSurgeriesMapper;

    @Autowired
    private EcgResultMapper ecgResultMapper;

    @Autowired
    @Qualifier("caseCodingTaskExecutor")
    private Executor executor;

    private final AtomicInteger activeTaskCount = new AtomicInteger(0);

    @Override
    public CompletableFuture<MedicalRecordDataContainer> getMedicalRecordDataAsync(String syxh) {
        logger.info("开始异步获取单个患者医疗记录数据，syxh: {}", syxh);

        return CompletableFuture.supplyAsync(() -> getMedicalRecordData(syxh), executor);
    }

    @Override
    public CompletableFuture<MedicalRecordDataContainer> getMedicalRecordDataAsync(List<Patients> patients) {
        logger.info("开始异步获取多个患者医疗记录数据，患者数量: {}", patients.size());

        return CompletableFuture.supplyAsync(() -> getMedicalRecordData(patients), executor);
    }

    @Override
    public CompletableFuture<MedicalRecordDataContainer> getMedicalRecordDataAsync(
            List<Patients> patients,
            String startDate,
            String endDate) {

        logger.info("开始异步获取多个患者医疗记录数据（带日期范围），患者数量: {}, 日期范围: {} - {}",
                patients.size(), startDate, endDate);

        return CompletableFuture.supplyAsync(() -> getMedicalRecordData(patients, startDate, endDate), executor);
    }

    @Override
    public MedicalRecordDataContainer getMedicalRecordData(String syxh) {
        logger.info("开始获取单个患者医疗记录数据，syxh: {}", syxh);

        List<String> patientIds = List.of(syxh);
        MedicalRecordDataContainer container = fetchAllMedicalRecords(patientIds, null, null);

        logger.info("成功获取单个患者医疗记录数据，syxh: {}, 总记录数: {}", syxh, container.getTotalCount());
        return container;
    }

    @Override
    public MedicalRecordDataContainer getMedicalRecordData(List<Patients> patients) {
        logger.info("开始获取多个患者医疗记录数据，患者数量: {}", patients.size());

        MedicalRecordDataContainer container = new MedicalRecordDataContainer();

        if (patients == null || patients.isEmpty()) {
            logger.warn("患者列表为空");
            return container;
        }

        List<String> patientIds = patients.stream()
                .map(Patients::getSyxh)
                .collect(Collectors.toList());

        int batchSize = 20;
        List<List<String>> partitions = Lists.partition(patientIds, batchSize);
        logger.info("将患者ID分成{}批处理，每批最多{}个", partitions.size(), batchSize);

        for (List<String> batchIds : partitions) {
            MedicalRecordDataContainer batchContainer = fetchAllMedicalRecords(batchIds, null, null);
            // 手动合并数据
            container.getDiagnosisList().addAll(batchContainer.getDiagnosisList());
            container.getProceduresList().addAll(batchContainer.getProceduresList());
            container.getEmrRecordsList().addAll(batchContainer.getEmrRecordsList());
            container.getMedicalOrdersList().addAll(batchContainer.getMedicalOrdersList());
            container.getRisReportsList().addAll(batchContainer.getRisReportsList());
            container.getPathologyReportsList().addAll(batchContainer.getPathologyReportsList());
            container.getExamResultsList().addAll(batchContainer.getExamResultsList());
            container.getEcgResultsList().addAll(batchContainer.getEcgResultsList());
            container.getUnregisteredProceduresList().addAll(batchContainer.getUnregisteredProceduresList());
        }

        logger.info("成功获取多个患者医疗记录数据，患者数量: {}, 总记录数: {}", patients.size(), container.getTotalCount());
        return container;
    }

    @Override
    public MedicalRecordDataContainer getMedicalRecordData(
            List<Patients> patients,
            String startDate,
            String endDate) {

        logger.info("开始获取多个患者医疗记录数据（带日期范围），患者数量: {}, 日期范围: {} - {}",
                patients.size(), startDate, endDate);

        MedicalRecordDataContainer container = new MedicalRecordDataContainer();

        if (patients == null || patients.isEmpty()) {
            logger.warn("患者列表为空");
            return container;
        }

        Set<String> patientIds = patients.stream()
                .map(Patients::getSyxh)
                .collect(Collectors.toSet());

        int batchSize = 15;
        List<List<String>> partitions = Lists.partition(new ArrayList<>(patientIds), batchSize);
        logger.info("将患者ID分成{}批处理，每批最多{}个", partitions.size(), batchSize);

        for (List<String> batchIds : partitions) {
            MedicalRecordDataContainer batchContainer = fetchAllMedicalRecords(batchIds, startDate, endDate);
            // 手动合并数据
            container.getDiagnosisList().addAll(batchContainer.getDiagnosisList());
            container.getProceduresList().addAll(batchContainer.getProceduresList());
            container.getEmrRecordsList().addAll(batchContainer.getEmrRecordsList());
            container.getMedicalOrdersList().addAll(batchContainer.getMedicalOrdersList());
            container.getRisReportsList().addAll(batchContainer.getRisReportsList());
            container.getPathologyReportsList().addAll(batchContainer.getPathologyReportsList());
            container.getExamResultsList().addAll(batchContainer.getExamResultsList());
            container.getUncategorizedSurgeriesList().addAll(batchContainer.getUncategorizedSurgeriesList());
            container.getEcgResultsList().addAll(batchContainer.getEcgResultsList());
            container.getUnregisteredProceduresList().addAll(batchContainer.getUnregisteredProceduresList());
        }

        logger.info("成功获取多个患者医疗记录数据（带日期范围），患者数量: {}, 总记录数: {}",
                patients.size(), container.getTotalCount());

        return container;
    }

    /**
     * 并行获取所有医疗记录数据
     *
     * @param patientIds 患者ID列表
     * @param startDate 开始日期（可为null）
     * @param endDate 结束日期（可为null）
     * @return 医疗记录数据容器
     */
    private MedicalRecordDataContainer fetchAllMedicalRecords(
            List<String> patientIds,
            String startDate,
            String endDate) {

        MedicalRecordDataContainer container = new MedicalRecordDataContainer();

        try {
            CompletableFuture<List<MainCode>> diagnosisFuture = getDiagnosisInfoAsync(patientIds);
            CompletableFuture<List<Procedures>> procedureFuture = getProcedureInfoAsync(patientIds);
            CompletableFuture<List<EmrRecord>> emrRecordFuture = getEmrRecordsAsync(patientIds, startDate, endDate);
            CompletableFuture<List<TempMedicalOrders>> medicalOrderFuture = getMedicalOrdersAsync(patientIds);
            CompletableFuture<List<RisResults>> risReportFuture = getRisReportsAsync(patientIds);
            CompletableFuture<List<RisResults>> pathologyReportFuture = getPathologyReportsAsync(patientIds);
            CompletableFuture<List<ExamResult>> examResultFuture = getExamResultsAsync(patientIds);
            CompletableFuture<List<UncategorizedSurgeries>> uncategorizedSurgeriesFuture = getUncategorizedSurgeriesAsync(patientIds);
            CompletableFuture<List<EcgResult>> ecgResultFuture = getEcgResultsAsync(patientIds);
            CompletableFuture<List<Procedures>> unregisteredProcedureFuture = getUnregisteredProceduresAsync(patientIds);

            CompletableFuture.allOf(
                    diagnosisFuture,
                    procedureFuture,
                    emrRecordFuture,
                    medicalOrderFuture,
                    risReportFuture,
                    pathologyReportFuture,
                    uncategorizedSurgeriesFuture,
                    examResultFuture,
                    ecgResultFuture,
                    unregisteredProcedureFuture
            ).join();

            container.setDiagnosisList(diagnosisFuture.join());
            container.setProceduresList(procedureFuture.join());
            container.setEmrRecordsList(emrRecordFuture.join());
            container.setMedicalOrdersList(medicalOrderFuture.join());
            container.setRisReportsList(risReportFuture.join());
            container.setPathologyReportsList(pathologyReportFuture.join());
            container.setUncategorizedSurgeriesList(uncategorizedSurgeriesFuture.join());
            container.setExamResultsList(examResultFuture.join());
            container.setEcgResultsList(ecgResultFuture.join());
            container.setUnregisteredProceduresList(unregisteredProcedureFuture.join());

        } catch (Exception e) {
            logger.error("并行获取医疗记录数据时发生异常，患者数量: {}", patientIds.size(), e);
        }

        return container;
    }



    private CompletableFuture<List<UncategorizedSurgeries>> getUncategorizedSurgeriesAsync(List<String> patientIds) {

        return CompletableFuture.supplyAsync(() -> {
            try {
                activeTaskCount.incrementAndGet();
                logger.debug("开始获取未分类手术信息，患者数量: {}", patientIds.size());

                List<UncategorizedSurgeries> uncategorizedSurgeries = UncategorizedSurgeriesMapper.getUncategorizedSurgeries(patientIds);
                logger.debug("完成获取未分类手术信息，手术数量: {}", uncategorizedSurgeries.size());

                return uncategorizedSurgeries;
            } catch (Exception e) {
                logger.error("获取未分类手术信息时发生异常", e);
                handleExceptionAsync(e, "getUncategorizedSurgeriesAsync");
                return new ArrayList<>();
            } finally {
                activeTaskCount.decrementAndGet();
            }
        }, executor);

    }


    private CompletableFuture<List<MainCode>> getDiagnosisInfoAsync(List<String> patientIds) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                activeTaskCount.incrementAndGet();
                logger.debug("开始获取诊断信息，患者数量: {}", patientIds.size());

                List<MainCode> diagnosisInfo = diagnosisMapper.selectDiagnosisByPatIdList(patientIds);
                logger.debug("完成获取诊断信息，诊断数量: {}", diagnosisInfo.size());

                return diagnosisInfo;
            } catch (Exception e) {
                logger.error("获取诊断信息时发生异常", e);
                handleExceptionAsync(e, "getDiagnosisInfoAsync");
                return new ArrayList<>();
            } finally {
                activeTaskCount.decrementAndGet();
            }
        }, executor);
    }

    private CompletableFuture<List<Procedures>> getProcedureInfoAsync(List<String> patientIds) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                activeTaskCount.incrementAndGet();
                logger.debug("开始获取手术操作信息，患者数量: {}", patientIds.size());

                List<Procedures> procedureInfo = procedureMapper.selectProceduresByPatIdList(patientIds);
                logger.debug("完成获取手术操作信息，手术数量: {}", procedureInfo.size());

                return procedureInfo;
            } catch (Exception e) {
                logger.error("获取手术操作信息时发生异常", e);
                handleExceptionAsync(e, "getProcedureInfoAsync");
                return new ArrayList<>();
            } finally {
                activeTaskCount.decrementAndGet();
            }
        }, executor);
    }

    private CompletableFuture<List<EmrRecord>> getEmrRecordsAsync(
            List<String> patientIds,
            String startDate,
            String endDate) {

        return CompletableFuture.supplyAsync(() -> {
            try {
                activeTaskCount.incrementAndGet();
                logger.debug("开始获取电子病历记录，患者数量: {}, 日期范围: {} - {}",
                        patientIds.size(), startDate, endDate);

                List<EmrRecord> emrRecords = emrRecordMapper.selectEmrRecordsByPatIdList(patientIds);
                List<EmrRecord> binaryEmrRecords = emrRecordMapper.selectTransferAndInvasiveRecordsByPatIdList(patientIds);
                logger.debug("完成获取电子病历记录，记录数量: {}，转入、转出和有创操作诊疗记录数量: {}", emrRecords.size(), binaryEmrRecords.size());
                emrRecords.addAll(binaryEmrRecords);
                logger.debug("完成获取转入、转出和有创操作诊疗记录，记录数量: {}", binaryEmrRecords.size());
                return emrRecords;
            } catch (Exception e) {
                logger.error("获取电子病历记录时发生异常", e);
                handleExceptionAsync(e, "getEmrRecordsAsync");
                return new ArrayList<>();
            } finally {
                activeTaskCount.decrementAndGet();
            }
        }, executor);
    }

    private CompletableFuture<List<TempMedicalOrders>> getMedicalOrdersAsync(List<String> patientIds) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                activeTaskCount.incrementAndGet();
                logger.debug("开始获取医嘱信息，患者数量: {}", patientIds.size());

                List<TempMedicalOrders> medicalOrders = medicalOrderMapper.selectMedicalOrdersBySyxhList(patientIds);
                logger.debug("完成获取医嘱信息，医嘱数量: {}", medicalOrders.size());

                return medicalOrders;
            } catch (Exception e) {
                logger.error("获取医嘱信息时发生异常", e);
                handleExceptionAsync(e, "getMedicalOrdersAsync");
                return new ArrayList<>();
            } finally {
                activeTaskCount.decrementAndGet();
            }
        }, executor);
    }

    private CompletableFuture<List<RisResults>> getRisReportsAsync(List<String> patientIds) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                activeTaskCount.incrementAndGet();
                logger.debug("开始获取检查报告，患者数量: {}", patientIds.size());

                List<RisResults> risReports = risReportMapper.selectRisReportsByPatIdList(patientIds);
                logger.debug("完成获取检查报告，报告数量: {}", risReports.size());

                return risReports;
            } catch (Exception e) {
                logger.error("获取检查报告时发生异常", e);
                handleExceptionAsync(e, "getRisReportsAsync");
                return new ArrayList<>();
            } finally {
                activeTaskCount.decrementAndGet();
            }
        }, executor);
    }

    private CompletableFuture<List<RisResults>> getPathologyReportsAsync(List<String> patientIds) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                activeTaskCount.incrementAndGet();
                logger.debug("开始获取病理报告，患者数量: {}", patientIds.size());

                List<RisResults> pathologyReports = pathologyReportMapper.selectPathologyReportsByPatIdList(patientIds);
                logger.debug("完成获取病理报告，报告数量: {}", pathologyReports.size());

                return pathologyReports;
            } catch (Exception e) {
                logger.error("获取病理报告时发生异常", e);
                handleExceptionAsync(e, "getPathologyReportsAsync");
                return new ArrayList<>();
            } finally {
                activeTaskCount.decrementAndGet();
            }
        }, executor);
    }

    /**
     * 异步获取检验结果项
     * 从 orderDb (THIS4) 通过 HIS 视图查询 LIS 检验报告：
     *   ZY_BRSYK + VW_YS_REPORT + VW_SF_YJJGK + SF_YS_REPORT_CLASS
     * 替换原有的 examDb (LCIS2015) 直查方式
     */
    private CompletableFuture<List<ExamResult>> getExamResultsAsync(List<String> patientIds) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                activeTaskCount.incrementAndGet();
                logger.debug("开始获取检验结果项（orderDb），患者数量: {}", patientIds.size());
                List<ExamResult> allExamResults = new ArrayList<>();
                if (patientIds.isEmpty()) {
                    logger.debug("患者ID列表为空");
                    return allExamResults;
                }
                int batchSize = 20;
                List<List<String>> partition = Lists.partition(patientIds, batchSize);
                for (List<String> batchIds : partition) {
                    List<OrderExamResult> orderExamResults = orderExamResultMapper.selectOrderExamResultsBySyxhList(batchIds);
                    if (orderExamResults != null && !orderExamResults.isEmpty()) {
                        List<ExamResult> examResults = ExamResultConverter.convertOrderExamResultsToExamResults(orderExamResults);
                        allExamResults.addAll(examResults);
                    }
                }
                logger.debug("完成获取检验结果项（orderDb），结果数量: {}", allExamResults.size());
                return allExamResults;
            } catch (Exception e) {
                logger.error("获取检验结果项（orderDb）时发生异常，尝试回退到examDb: {}", e.getMessage());
                // 如果 orderDb 查询异常，回退到原有的 examDb 查询
                return getExamResultsFromExamDbFallback(patientIds);
            } finally {
                activeTaskCount.decrementAndGet();
            }
        }, executor);
    }

    /**
     * 回退方案：从 examDb 获取检验结果（保留原有的 LIS 直查逻辑作为降级）
     */
    private List<ExamResult> getExamResultsFromExamDbFallback(List<String> patientIds) {
        try {
            logger.debug("开始从examDb获取检验结果项（回退），患者数量: {}", patientIds.size());
            List<ExamResult> allExamResults = new ArrayList<>();
            if (patientIds.isEmpty()) {
                return allExamResults;
            }
            int batchSize = 20;
            List<List<String>> partition = Lists.partition(patientIds, batchSize);
            for (List<String> batchIds : partition) {
                List<ExamResult> examResults = examResultMapper.selectExamResultsByPatIdList(batchIds);
                allExamResults.addAll(examResults);
            }
            logger.debug("完成从examDb获取检验结果项（回退），结果数量: {}", allExamResults.size());
            return allExamResults;
        } catch (Exception ex) {
            logger.error("从examDb获取检验结果项（回退）也发生异常", ex);
            return new ArrayList<>();
        }
    }

    private void handleExceptionAsync(Exception exception, String context) {
        CompletableFuture.runAsync(() -> {
            logger.error("在{}过程中发生异常: {}", context, exception.getMessage(), exception);
        }, executor);
    }

    private CompletableFuture<List<EcgResult>> getEcgResultsAsync(List<String> patientIds) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                activeTaskCount.incrementAndGet();
                logger.debug("开始获取心电图结果，患者数量: {}", patientIds.size());
                
                List<EcgResult> allEcgResults = new ArrayList<>();
                if (patientIds.isEmpty()) {
                    logger.debug("患者ID列表为空");
                    return allEcgResults;
                }
                
                int batchSize = 20;
                List<List<String>> partition = Lists.partition(patientIds, batchSize);
                for (List<String> batchIds : partition) {
                    List<EcgResult> ecgResults = ecgResultMapper.selectEcgResultsByPatIdList(batchIds);
                    allEcgResults.addAll(ecgResults);
                }
                
                logger.debug("完成获取心电图结果，结果数量: {}", allEcgResults.size());
                return allEcgResults;
            } catch (Exception e) {
                logger.error("获取心电图结果时发生异常", e);
                handleExceptionAsync(e, "getEcgResultsAsync");
                return new ArrayList<>();
            } finally {
                activeTaskCount.decrementAndGet();
            }
        }, executor);
    }

    private CompletableFuture<List<Procedures>> getUnregisteredProceduresAsync(List<String> patientIds) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                activeTaskCount.incrementAndGet();
                logger.debug("开始获取未登记手术信息，患者数量: {}", patientIds.size());

                List<Procedures> unregisteredProcedures = procedureMapper.selectUnregisteredProceduresByPatIdList(patientIds);
                logger.debug("完成获取未登记手术信息，手术数量: {}", unregisteredProcedures.size());

                return unregisteredProcedures;
            } catch (Exception e) {
                logger.error("获取未登记手术信息时发生异常", e);
                handleExceptionAsync(e, "getUnregisteredProceduresAsync");
                return new ArrayList<>();
            } finally {
                activeTaskCount.decrementAndGet();
            }
        }, executor);
    }
}
