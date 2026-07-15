package com.medical.record.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.medical.record.config.ScheduleConfig;
import com.medical.record.config.ThreadPoolManager;
import com.medical.record.convert.DiagnosesConverter;
import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.PredictionResponse;
import com.medical.record.entity.MedicalRecordPrediction;
import com.medical.record.mapper.MedicalRecordPredictionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 医疗记录处理服务类
 * 负责医疗记录的获取、批处理和保存逻辑
 */
@Service
public class MedicalRecordProcessor {

    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordProcessor.class);
    private static final String MODEL_VERSION = "v1.0";
    private static final String API_VERSION = "v1.0";
    private static final String SYSTEM_USER = "AI-SYSTEM";

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHH:mm:ss");

    @Autowired
    private com.medical.record.service.IMedicalRecordService medicalRecordService;

    @Autowired
    private LlmApiService llmApiService;

    @Autowired
    private MedicalRecordPredictionMapper predictionMapper;

    @Autowired
    private com.medical.record.service.PredictionResponseMapper predictionResponseMapper;

    @Autowired
    private TaskStatisticsService statisticsService;

    @Autowired
    private MedicalRecordValidator validator;

    @Autowired
    private ThreadPoolManager threadPoolManager;

    @Autowired
    private ScheduleConfig scheduleConfig;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 处理指定日期范围的医疗记录
     * 时间格式：yyyyMMddHH:mm（例如：2026010100:00）
     *
     * @param startDateStr 开始时间字符串
     * @param endDateStr 结束时间字符串
     */
    public void processMedicalRecordsByDateRange(String startDateStr, String endDateStr) {
        try {

            logger.info("获取日期范围: {} 到 {} 的医疗记录", startDateStr, endDateStr);

            // 获取医疗记录
            List<CaseCoding> medicalRecords = medicalRecordService.getMedicalRecordsByDateRange(
                    startDateStr, endDateStr);

            if (medicalRecords.isEmpty()) {
                logger.info("没有新的医疗记录，跳过处理");
                return;
            }

            logger.info("获取到 {} 条医疗记录，开始处理", medicalRecords.size());
            statisticsService.setTotalRecords(medicalRecords.size());

            // 使用批处理提高效率
            processRecordsInBatches(medicalRecords);

        } catch (Exception e) {
            logger.error("解析时间字符串失败: startDate={}, endDate={}", startDateStr, endDateStr, e);
            throw new IllegalArgumentException("时间格式错误，请使用格式：yyyyMMddHH:mm（例如：2026010100:00）", e);
        }
    }

    /**
     * 分批处理记录
     *
     * @param records 医疗记录列表
     */
    public void processRecordsInBatches(List<CaseCoding> records) {
        // 动态调整批大小，考虑系统负载
        int batchSize = calculateOptimalBatchSize(records.size());
        logger.debug("使用批大小: {} 处理 {} 条记录", batchSize, records.size());

        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (int i = 0; i < records.size(); i += batchSize) {
            int end = Math.min(i + batchSize, records.size());
            List<CaseCoding> batch = records.subList(i, end);

            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                try {
                    processBatchRecords(batch);
                } catch (Exception e) {
                    logger.error("处理批次记录时发生异常", e);
                    // 更新失败计数
                    statisticsService.incrementFailedRecords(batch.size());
                }
            }, threadPoolManager.getBatchTaskExecutor());

            futures.add(future);
        }

        // 等待所有批次完成
        try {
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                    .orTimeout(scheduleConfig.getTimeoutMinutes(), java.util.concurrent.TimeUnit.MINUTES)
                    .join();
        } catch (Exception e) {
            logger.error("批处理任务执行失败", e);
        }
    }

    /**
     * 计算最优批大小
     *
     * @param totalRecords 总记录数
     * @return 最优批大小
     */
    private int calculateOptimalBatchSize(int totalRecords) {
        int configuredBatchSize = scheduleConfig.getBatchSize();

        // 如果记录数很少，使用较小的批大小
        if (totalRecords < 20) {
            return Math.min(configuredBatchSize, 10);
        }

        // 根据系统可用内存动态调整批大小
        Runtime runtime = Runtime.getRuntime();
        long freeMemory = runtime.freeMemory();
        long maxMemory = runtime.maxMemory();
        double memoryUsageRatio = (double) (maxMemory - freeMemory) / maxMemory;

        // 如果内存使用率超过70%，减小批大小
        if (memoryUsageRatio > 0.7) {
            return Math.max(configuredBatchSize / 2, 10);
        }

        return Math.min(configuredBatchSize, 10);
    }

    /**
     * 批量处理记录
     *
     * @param batch 待处理的记录批次
     */
    public void processBatchRecords(List<CaseCoding> batch) {
        logger.debug("开始处理批次，包含 {} 条记录", batch.size());

        // 收集需要处理的记录和对应的预测对象
        List<MedicalRecordPrediction> predictionsToSave = new ArrayList<>(batch.size());

        for (CaseCoding record : batch) {
            try {
                List<MedicalRecordPrediction> predictions = processSingleRecord(record);
                if (predictions != null && !predictions.isEmpty()) {
                    predictionsToSave.addAll(predictions);
                }
            } catch (Exception e) {
                logger.error("处理记录时发生异常，syxh: {}", record.getPatId(), e);
                statisticsService.incrementFailedRecords();

                // 创建失败记录并保存
                MedicalRecordPrediction failedPrediction = createFailedPrediction(record, System.currentTimeMillis(), e);
                predictionsToSave.add(failedPrediction);
            }
        }

        // 批量保存记录
        if (!predictionsToSave.isEmpty()) {
            List<List<MedicalRecordPrediction>> saveBaths = Lists.partition(predictionsToSave, 20);
            saveBaths.forEach(this::saveBatchPredictions);
        }

        logger.debug("批次处理完成，成功: {}, 失败: {}",
                predictionsToSave.stream().mapToInt(p -> p.getPredictionStatus() == 2 ? 1 : 0).sum(),
                predictionsToSave.stream().mapToInt(p -> p.getPredictionStatus() == 3 ? 1 : 0).sum());
    }

    /**
     * 处理单条记录
     *
     * @param record 医疗记录
     * @return 预测结果对象列表，包含主要诊断和其他诊断，如果记录被跳过则返回空列表
     */
    public List<MedicalRecordPrediction> processSingleRecord(CaseCoding record) {
        long recordStartTime = System.currentTimeMillis();
        String syxh = record.getPatId();

        // 验证记录有效性
        if (!validator.isValidRecord(record)) {
            logger.warn("记录无效，跳过处理，syxh: {}", syxh);
            statisticsService.incrementSkippedRecords();
            return new ArrayList<>();
        }

        // 检查预测记录是否已存在
        // if (validator.isPredictionRecordExists(syxh)) {
        //     logger.info("预测记录已存在，跳过处理，syxh: {}", syxh);
        //     statisticsService.incrementSkippedRecords();
        //     return new ArrayList<>();
        // }

        // 创建基础预测对象
        MedicalRecordPrediction prediction = createBasePrediction(record, syxh, System.currentTimeMillis());
        List<MedicalRecordPrediction> allPredictions = new ArrayList<>();

        try {
            // 将记录转换为JSON字符串
            String recordJson = objectMapper.writeValueAsString(record);
            prediction.setRawData(recordJson);

            // 解析响应JSON
            PredictionResponse response = null;
            // 调用大模型API获取预测结果
//            try {
                String responseJson = llmApiService.getPredictionCoding(record);
                prediction.setPredictionResult(responseJson);
                response = objectMapper.readValue(responseJson, PredictionResponse.class);
//            } catch (Exception e) {
//                // TODO 正式上线后删除
//                logger.error("调用大模型API失败，syxh: {}", syxh, e);
//                response = new PredictionResponse();
//                PredictionResponse.Diagnoses diagnoses = DiagnosesConverter.convertToDiagnoses(record.getDiagnoses());
//                response.setDiagnoses(diagnoses);
//            }

            // 使用映射器将主要诊断响应映射到预测对象
            predictionResponseMapper.mapToMedicalRecordPrediction(prediction, response);
            prediction.setPredictionStatus(2); // 成功状态

            // 添加主要诊断到结果列表
            allPredictions.add(prediction);

            // 处理其他诊断
            List<MedicalRecordPrediction> otherDiagnoses = predictionResponseMapper.mapOtherDiagnoses(prediction, response);
            allPredictions.addAll(otherDiagnoses);

            statisticsService.incrementSuccessfulRecords();

        } catch (Exception e) {
            logger.error("调用大模型API失败，syxh: {}", syxh, e);
            prediction.setPredictionStatus(3); // 失败状态
            prediction.setFailureReason("调用大模型API失败: " + e.getMessage());

            // 即使失败也添加到结果列表，以便保存
            allPredictions.add(prediction);
            statisticsService.incrementFailedRecords();
        }

        // 设置预测耗时
        int duration = (int) (System.currentTimeMillis() - recordStartTime);
        for (MedicalRecordPrediction pred : allPredictions) {
            pred.setPredictionDuration(duration);
        }

        return allPredictions;
    }

    /**
     * 创建基础预测对象
     *
     * @param record         医疗记录
     * @param syxh           首页序号
     * @param batchStartTime 批次开始时间
     * @return 基础预测对象
     */
    private MedicalRecordPrediction createBasePrediction(CaseCoding record, String syxh, long batchStartTime) {
        MedicalRecordPrediction prediction = new MedicalRecordPrediction();
        LocalDateTime now = LocalDateTime.now();

        prediction.setSyxh(syxh);
        // 设置病案号
        prediction.setBah(record.getBlh());

        // 设置出院日期
        if (record.getOutHospTime() != null && !record.getOutHospTime().trim().isEmpty()) {
            try {
                // 尝试解析出院时间字符串为LocalDateTime
                // 支持多种日期格式
                LocalDateTime cyrq = parseOutHospTime(record.getOutHospTime());
                prediction.setCyrq(cyrq);
            } catch (Exception e) {
                logger.warn("解析出院日期失败，syxh: {}, outHospTime: {}", syxh, record.getOutHospTime(), e);
            }
        }

        // 设置系统标识为sys系统
        prediction.setSysFlag(1);
        // 设置预测触发方式为定时任务
        prediction.setTriggerType(1);
        // 设置模型版本和API版本
        prediction.setModelVersion(MODEL_VERSION);
        prediction.setApiVersion(API_VERSION);
        // 设置是否引用为否
        prediction.setIsReference(0);
        // 设置审核状态为待审核
        prediction.setReviewStatus(0);
        // 设置时间戳和创建者
        prediction.setCreateTime(now);
        prediction.setUpdateTime(now);
        prediction.setCreateBy(SYSTEM_USER);
        prediction.setUpdateBy(SYSTEM_USER);

        return prediction;
    }

    /**
     * 解析出院时间字符串
     * 支持多种日期格式
     *
     * @param outHospTime 出院时间字符串
     * @return 解析后的LocalDateTime
     */
    private LocalDateTime parseOutHospTime(String outHospTime) {
        // 尝试常见的日期格式
        String[] patterns = {
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd",
            "yyyy/MM/dd HH:mm:ss",
            "yyyy/MM/dd HH:mm",
            "yyyy/MM/dd",
            "yyyyMMddHHmmss",
             "yyyyMMddHH:mm:ss",
            "yyyyMMddHHmm",
            "yyyyMMdd"
        };

        for (String pattern : patterns) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                return LocalDateTime.parse(outHospTime.trim(), formatter);
            } catch (Exception e) {
                // 继续尝试下一个格式
            }
        }

        throw new IllegalArgumentException("无法解析出院时间: " + outHospTime);
    }

    /**
     * 创建失败的预测对象
     *
     * @param record         医疗记录
     * @param batchStartTime 批次开始时间
     * @param e              异常信息
     * @return 失败的预测对象
     */
    private MedicalRecordPrediction createFailedPrediction(CaseCoding record, long batchStartTime, Exception e) {
        MedicalRecordPrediction failedPrediction = createBasePrediction(record, record.getPatId(), System.currentTimeMillis());

        try {
            // 尝试获取原始数据
            String recordJson = objectMapper.writeValueAsString(record);
            failedPrediction.setRawData(recordJson);
        } catch (Exception jsonException) {
            logger.warn("将记录转换为JSON时发生异常", jsonException);
            failedPrediction.setRawData("{\"error\":\"无法转换记录为JSON\"}");
        }

        failedPrediction.setPredictionStatus(3); // 失败状态
        failedPrediction.setFailureReason("处理记录时发生异常: " + e.getMessage());
        failedPrediction.setPredictionDuration((int) (System.currentTimeMillis() - batchStartTime));

        return failedPrediction;
    }

    /**
     * 批量保存预测记录
     *
     * @param predictionsToSave 待保存的预测记录列表
     */
    private void saveBatchPredictions(List<MedicalRecordPrediction> predictionsToSave) {
        try {
            int saveCount = predictionMapper.batchInsertIgnore(predictionsToSave);
            logger.debug("批量保存了 {} 条预测记录", saveCount);
        } catch (Exception e) {
            logger.error("批量保存预测记录失败", e);
            // 标记所有记录为失败
            statisticsService.incrementFailedRecords(predictionsToSave.size());
            statisticsService.incrementSuccessfulRecords(
                    -predictionsToSave.stream().mapToInt(p -> p.getPredictionStatus() == 2 ? 1 : 0).sum());
        }
    }
}
