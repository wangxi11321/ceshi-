package com.medical.record.service.impl;

import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.MedicalRecordDataContainer;
import com.medical.record.entity.Patients;
import com.medical.record.service.IDataProcessingService;
import com.medical.record.service.IMedicalRecordDataService;
import com.medical.record.service.IMedicalRecordQueryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 医疗记录查询服务实现类
 * 负责医疗记录数据的查询、整合和处理
 *
 * 优化说明：
 * 1. 使用并行处理提高大数据集查询效率
 * 2. 实现异步编程模型，提高系统响应性
 * 3. 增强错误处理和日志记录
 * 4. 添加输入验证和数据过滤
 * 5. 使用线程池管理并发任务
 */
@Service
public class MedicalRecordQueryServiceImpl implements IMedicalRecordQueryService {

    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordQueryServiceImpl.class);

    @Autowired
    private IMedicalRecordDataService medicalRecordDataService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 处理医疗记录数据
     *
     * @param patients 患者列表
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param dataProcessor 数据处理器
     * @return 处理后的病例编码列表
     */
    @Override
    public CompletableFuture<List<CaseCoding>> processMedicalRecords(
            List<Patients> patients,
            String startDate,
            String endDate,
            IDataProcessingService dataProcessor) {

        logger.info("开始处理医疗记录数据，患者数量: {}, 日期范围: {} - {}", patients.size(), startDate, endDate);

        // 验证输入参数
        if (!validateInputParameters(patients, startDate, endDate)) {
            logger.error("输入参数验证失败");
            return CompletableFuture.completedFuture(new ArrayList<>());
        }

        // 过滤有效患者数据
        List<Patients> validPatients = filterValidPatients(patients);
        logger.info("过滤后有效患者数量: {}", validPatients.size());

        if (validPatients.isEmpty()) {
            logger.warn("没有有效的患者数据");
            return CompletableFuture.completedFuture(new ArrayList<>());
        }

        // 转换为CaseCoding对象
        List<CaseCoding> caseCodingList = dataProcessor.convertToCaseCoding(validPatients);

        // 使用统一的数据获取服务并行获取各种医疗数据
        CompletableFuture<MedicalRecordDataContainer> dataFuture = medicalRecordDataService
                .getMedicalRecordDataAsync(validPatients, startDate, endDate)
                .exceptionally(ex -> {
                    logger.error("获取医疗记录数据失败", ex);
                    return new MedicalRecordDataContainer();
                });

        // 等待数据获取完成
        return dataFuture.thenApply(dataContainer -> {
            try {
                logger.info("并行查询完成，患者数: {}, 电子病历数: {}, 诊断数: {}, 手术数: {}, 医嘱数: {}, 检查报告数: {}, 病理报告数: {}, 检验结果项数: {}, 手术未归档数: {}, 心电图结果数: {}, 未登记手术数: {}",
                    validPatients.size(), dataContainer.getEmrRecordsList().size(), dataContainer.getDiagnosisList().size(),
                    dataContainer.getProceduresList().size(), dataContainer.getMedicalOrdersList().size(),
                    dataContainer.getRisReportsList().size(), dataContainer.getPathologyReportsList().size(),
                    dataContainer.getExamResultsList().size(), dataContainer.getUncategorizedSurgeriesList().size(),
                    dataContainer.getEcgResultsList().size(), dataContainer.getUnregisteredProceduresList().size());

                // 处理病例数据
                dataProcessor.processCaseData(
                    caseCodingList,
                    dataContainer.getEmrRecordsList(),
                    dataContainer.getDiagnosisList(),
                    dataContainer.getProceduresList(),
                    dataContainer.getMedicalOrdersList(),
                    dataContainer.getRisReportsList(),
                    dataContainer.getPathologyReportsList(),
                    dataContainer.getExamResultsList(),
                    dataContainer.getUncategorizedSurgeriesList(),
                    dataContainer.getEcgResultsList(),
                    dataContainer.getUnregisteredProceduresList());


                logger.info("成功处理{}个病例的医疗记录数据", caseCodingList.size());
                return caseCodingList;

            } catch (Exception e) {
                logger.error("处理医疗记录数据时发生异常", e);
                handleException(e, "processMedicalRecords");
                return new ArrayList<>();
            }
        });
    }

    /**
     * 验证输入参数
     *
     * @param patients 患者列表
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 验证结果，true表示有效，false表示无效
     */
    @Override
    public boolean validateInputParameters(List<Patients> patients, String startDate, String endDate) {
        // 验证患者列表
        if (patients == null || patients.isEmpty()) {
            logger.error("患者列表为空");
            return false;
        }

        // 验证日期格式
        try {
            LocalDate start = null;
            LocalDate end = null;

            if (startDate != null && !startDate.isEmpty()) {
                start = parseDate(startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                end = parseDate(endDate);
            }

            // 验证日期范围
            if (start != null && end != null) {
                if (start.isAfter(end)) {
                    logger.error("开始日期晚于结束日期: {} > {}", startDate, endDate);
                    return false;
                }
            }
        } catch (DateTimeParseException e) {
            logger.error("日期格式错误: {}", e.getMessage());
            return false;
        }

        return true;
    }

    /**
     * 解析日期字符串，支持多种格式
     *
     * @param dateStr 日期字符串
     * @return 解析后的LocalDate
     * @throws DateTimeParseException 如果无法解析
     */
    private LocalDate parseDate(String dateStr) {
        // 尝试常见的日期格式
        String[] patterns = {
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd",
            "yyyy/MM/dd HH:mm:ss",
            "yyyy/MM/dd HH:mm",
            "yyyy/MM/dd",
            "yyyyMMddHH:mm:ss",
            "yyyyMMddHH:mm",
            "yyyyMMdd"
        };

        for (String pattern : patterns) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                // 如果格式包含时间，先解析为LocalDateTime再转换为LocalDate
                if (pattern.contains("HH")) {
                    LocalDateTime dateTime = LocalDateTime.parse(dateStr.trim(), formatter);
                    return dateTime.toLocalDate();
                } else {
                    return LocalDate.parse(dateStr.trim(), formatter);
                }
            } catch (Exception e) {
                // 继续尝试下一个格式
            }
        }

        throw new DateTimeParseException("无法解析日期: " + dateStr, dateStr, 0);
    }

    /**
     * 过滤有效患者数据
     *
     * @param patients 原始患者列表
     * @return 过滤后的患者列表
     */
    @Override
    public List<Patients> filterValidPatients(List<Patients> patients) {
        return patients.stream()
                .filter(patient -> patient.getSyxh() != null && !patient.getSyxh().isEmpty())
                .filter(patient -> patient.getBlh() != null && !patient.getBlh().isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * 处理异常情况
     *
     * @param exception 异常对象
     * @param context 异常上下文信息
     */
    @Override
    public void handleException(Exception exception, String context) {
        logger.error("在{}过程中发生异常: {}", context, exception.getMessage(), exception);
    }
}
