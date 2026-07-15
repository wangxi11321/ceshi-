package com.medical.record.service.impl;

import com.google.common.collect.Lists;
import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.BaId;
import com.medical.record.entity.Patients;
import com.medical.record.mapper.BaIdMapper;
import com.medical.record.mapper.MedicalRecordPredictionMapper;
import com.medical.record.mapper.PatientMapper;
import com.medical.record.service.IDataProcessingService;
import com.medical.record.service.IMedicalRecordQueryService;
import com.medical.record.service.IMedicalRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医疗记录查询服务实现类
 * 负责医疗记录数据的查询、整合和处理
 * <p>
 * 优化说明：
 * 1. 使用并行处理提高大数据集查询效率
 * 2. 实现异步编程模型，提高系统响应性
 * 3. 增强错误处理和日志记录
 * 4. 添加输入验证和数据过滤
 * 5. 使用线程池管理并发任务
 */
@Service
public class MedicalRecordServiceImpl implements IMedicalRecordService {
    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordServiceImpl.class);

    @Autowired
    private IMedicalRecordQueryService medicalRecordQueryService;
    @Autowired
    private IDataProcessingService dataProcessingService;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private BaIdMapper baIdMapper;

    @Autowired
    private MedicalRecordPredictionMapper medicalRecordPredictionMapper;

    @Override
    public List<CaseCoding> getMedicalRecordsByDateRange(String startDate, String endDate) {

        logger.info("接收到获取医疗记录请求，日期范围: {} - {}", startDate, endDate);

        try {
            // 查询指定日期范围内的患者
            List<BaId> baIds = baIdMapper.selectBaIdByTimeRange(
                    startDate, endDate);

            logger.info("查询到{}个患者记录", baIds.size());
            Set<String> syxhs =
                    baIds.stream().map(BaId::getSyxh).collect(java.util.stream.Collectors.toSet());

            if ( syxhs.isEmpty()) {
                throw  new RuntimeException("未查询到医疗记录");
            }
            Set<String> notExistSyxhList = notExistSyxhList(new ArrayList<>(syxhs));

            if ( notExistSyxhList.isEmpty()) {

                logger.info("记录已经获预测完成");
                return Collections.emptyList();
            }
            List<Patients> patients = patientMapper.selectPatientsByPatIdList(new ArrayList<>(notExistSyxhList));

            // 分批处理医疗记录数据，每批50条
            return processMedicalRecordsInBatches(
                    patients,
                    startDate.toString(),
                    endDate.toString(),
                    50);

        } catch (Exception e) {
            logger.error("获取医疗记录时发生异常", e);
            return new ArrayList<>();
        }
    }


    /**
     * 分批处理医疗记录数据
     * 使用Guava的Lists.partition方法进行分批
     *
     * @param patients 患者列表
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param batchSize 批次大小
     * @return 处理后的病例编码列表
     */
    private List<CaseCoding> processMedicalRecordsInBatches(
            List<Patients> patients,
            String startDate,
            String endDate,
            int batchSize) {

        logger.info("开始分批处理医疗记录数据，患者总数: {}, 批次大小: {}", patients.size(), batchSize);

        // 使用Guava的Lists.partition方法进行分批
        List<List<Patients>> patientBatches = Lists.partition(patients, batchSize);
        int totalBatches = patientBatches.size();

        logger.info("患者数据已分为 {} 个批次", totalBatches);

        List<CaseCoding> allResults = new ArrayList<>();

        // 逐批处理
        for (int i = 0; i < patientBatches.size(); i++) {
            List<Patients> batchPatients = patientBatches.get(i);
            int currentBatch = i + 1;

            logger.info("处理第 {}/{} 批次，患者数量: {}", currentBatch, totalBatches, batchPatients.size());

            try {
                // 处理当前批次的医疗记录数据
                List<CaseCoding> batchResults = medicalRecordQueryService.processMedicalRecords(
                        batchPatients,
                        startDate,
                        endDate,
                        dataProcessingService).join();

                if (batchResults != null && !batchResults.isEmpty()) {
                    allResults.addAll(batchResults);
                    logger.info("第 {} 批次处理完成，生成 {} 条病例编码", currentBatch, batchResults.size());
                } else {
                    logger.warn("第 {} 批次处理完成，但没有生成病例编码", currentBatch);
                }

            } catch (Exception e) {
                logger.error("处理第 {} 批次时发生异常", currentBatch, e);
                // 继续处理下一批次，不中断整个处理流程
            }
        }

        logger.info("所有批次处理完成，共生成 {} 条病例编码", allResults.size());
        return allResults;
    }

    private Set<String> notExistSyxhList(List<String> syxhList) {

        List<String> strings = medicalRecordPredictionMapper.selectExistingSyxhByList(syxhList);
        if(strings==null||strings.isEmpty()){
            return new HashSet<>(syxhList);
        }

        Set<String> existList = new HashSet<>(strings);

        return syxhList.stream().filter(syxh -> !existList.contains(syxh)).collect(Collectors.toSet());

    }


}
