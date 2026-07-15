package com.medical.record.service.impl;

import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.MedicalRecordExportResponse;
import com.medical.record.entity.BaId;
import com.medical.record.entity.Patients;
import com.medical.record.mapper.BaIdMapper;
import com.medical.record.mapper.PatientMapper;
import com.medical.record.service.IDataProcessingService;
import com.medical.record.service.IMedicalRecordQueryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * 医疗记录导出处理器
 * 负责医疗记录数据的查询、处理和文件信息生成
 * 
 * @author System
 * @version 1.0.0
 */
@Component
public class MedicalRecordExportProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordExportProcessor.class);
    
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter FILE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    
    @Autowired
    private PatientMapper patientMapper;
    
    @Autowired
    private BaIdMapper baIdMapper;
    
    @Autowired
    private IMedicalRecordQueryService medicalRecordQueryService;
    
    @Autowired
    private IDataProcessingService dataProcessingService;
    
    @Autowired
    private ExportFileWriter fileWriter;

    @Autowired
    @Qualifier("caseCodingTaskExecutor")
    private Executor executor;
    
    @Value("${medical.record.export.path:./export}")
    private String exportPath;
    
    /**
     * 按月分批查询和处理数据，边处理边保存
     * 
     * @param monthRange 月份范围
     * @return 文件信息列表
     */
    public List<MedicalRecordExportResponse.FileInfo> processRecordsByMonth(List<YearMonth> monthRange) {
        List<MedicalRecordExportResponse.FileInfo> files = Collections.synchronizedList(new ArrayList<>());
        
        logger.info("开始处理{}个月的数据，使用自定义线程池，边处理边保存", monthRange.size());
        
        // 使用自定义线程池并行处理每个月的数据
        List<CompletableFuture<Void>> futures = monthRange.stream()
                .map(yearMonth -> CompletableFuture.runAsync(() -> {
                    try {
                        String monthKey = yearMonth.format(MONTH_FORMATTER);
                        LocalDate monthStart = yearMonth.atDay(1);
                        LocalDate monthEnd = yearMonth.atEndOfMonth();
                        
                        logger.info("处理{}月的数据，日期范围: {} - {}", monthKey, monthStart, monthEnd);
                        
                        // 准备文件路径
                        String fileName = String.format("medical-records-%s.json", monthKey);
                        String filePath = java.nio.file.Paths.get(exportPath, fileName).toString();
                        
                        logger.info("开始流式处理{}月数据，将陆续写入文件: {}", monthKey, fileName);
                        
                        // 按天查询和处理数据，并流式写入文件
                        int totalRecords = processRecordsByDay(monthStart, monthEnd, monthKey, filePath);
                        
                        if (totalRecords == 0) {
                            logger.info("{}月处理后没有生成CaseCoding记录", monthKey);
                        } else {
                            logger.info("{}月流式处理完成，共写入{}条记录到文件: {}", monthKey, totalRecords, fileName);
                        }
                        
                        // 添加文件信息到结果列表
                        files.add(new MedicalRecordExportResponse.FileInfo(fileName, filePath, totalRecords, monthKey));
                        
                    } catch (Exception e) {
                        logger.error("处理{}月数据时发生异常", yearMonth.format(MONTH_FORMATTER), e);
                    }
                }, executor))
                .collect(Collectors.toList());
        
        // 等待所有任务完成
        try {
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
            logger.info("所有月份数据处理完成，共{}个月，生成{}个文件", monthRange.size(), files.size());
        } catch (Exception e) {
            logger.error("等待月份处理任务完成时发生异常", e);
        }
        
        // 按月份排序
        files.sort(Comparator.comparing(MedicalRecordExportResponse.FileInfo::getMonth));
        
        return files;
    }
    
    /**
     * 按天分批查询和处理数据，边处理边保存
     * 每天生成一个独立的JSON文件
     * 
     * @param dateRange 日期范围
     * @return 文件信息列表
     */
    public List<MedicalRecordExportResponse.FileInfo> processRecordsByDay(List<LocalDate> dateRange) {
        List<MedicalRecordExportResponse.FileInfo> files = Collections.synchronizedList(new ArrayList<>());
        
        logger.info("开始处理{}天的数据，使用自定义线程池，每天生成独立文件", dateRange.size());
        
        // 使用自定义线程池并行处理每一天的数据
        List<CompletableFuture<Void>> futures = dateRange.stream()
                .map(date -> CompletableFuture.runAsync(() -> {
                    try {
                        String dateKey = date.format(FILE_DATE_FORMATTER);
                        String monthKey = date.format(MONTH_FORMATTER);
                        String dateStr = date.format(DATE_FORMATTER);
                        String endStr=date.plusDays(1).format(DATE_FORMATTER);
                        logger.info("处理{}的数据", dateKey);
                        
                        // 准备文件路径
                        String fileName = String.format("medical-records-%s.json", dateKey);
                        String filePath = java.nio.file.Paths.get(exportPath, fileName).toString();
                        
                        logger.info("开始处理{}数据，将写入文件: {}", dateKey, fileName);
                        
                        // 查询指定日期的患者
                        List<BaId> baIds = baIdMapper.selectBaIdByTimeRange(dateStr, endStr);
                        
                        logger.info("{}查询到{}个患者记录", dateKey, baIds.size());
                        
                        int totalRecords = 0;
                        
                        if (!baIds.isEmpty()) {
                            Set<String> syxhs = baIds.stream()
                                    .map(BaId::getSyxh)
                                    .collect(java.util.stream.Collectors.toSet());
                            
                            // 查询患者信息
                            List<Patients> patients = patientMapper.selectPatientsByPatIdList(new ArrayList<>(syxhs));
                            
                            if (!patients.isEmpty()) {
                                logger.info("{}查询到{}个患者", dateKey, patients.size());
                                
                                // 处理医疗记录数据
                                List<CaseCoding> caseCodingList = medicalRecordQueryService
                                        .processMedicalRecords(patients, dateStr, dateStr, dataProcessingService)
                                        .get();
                                
                                if (!caseCodingList.isEmpty()) {
                                    logger.info("{}成功处理{}个CaseCoding记录，开始写入文件", dateKey, caseCodingList.size());
                                    
                                    // 写入文件
                                    fileWriter.saveToJsonFile(caseCodingList, filePath);
                                    totalRecords = caseCodingList.size();
                                    
                                    logger.info("{}已写入{}条记录到文件: {}", dateKey, totalRecords, fileName);
                                } else {
                                    logger.info("{}处理后没有生成CaseCoding记录", dateKey);
                                }
                            } else {
                                logger.info("{}没有患者数据", dateKey);
                            }
                        }
                        
                        // 如果没有任何数据，需要写入空数组
                        if (totalRecords == 0) {
                            fileWriter.saveToJsonFile(Collections.emptyList(), filePath);
                            logger.info("{}没有数据，已写入空数组", dateKey);
                        }
                        
                        // 添加文件信息到结果列表
                        files.add(new MedicalRecordExportResponse.FileInfo(fileName, filePath, totalRecords, monthKey, dateKey));
                        
                    } catch (Exception e) {
                        logger.error("处理{}数据时发生异常", date.format(FILE_DATE_FORMATTER), e);
                    }
                }, executor))
                .collect(Collectors.toList());
        
        // 等待所有任务完成
        try {
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
            logger.info("所有日期数据处理完成，共{}天，生成{}个文件", dateRange.size(), files.size());
        } catch (Exception e) {
            logger.error("等待日期处理任务完成时发生异常", e);
        }
        
        // 按日期排序
        files.sort(Comparator.comparing(MedicalRecordExportResponse.FileInfo::getDate));
        
        return files;
    }
    
    /**
     * 按天查询和处理数据，并流式写入文件
     * 每处理完一天的数据就立即写入文件，避免内存累积
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param monthKey 月份标识
     * @param filePath 文件路径
     * @return 总记录数
     */
    public int processRecordsByDay(LocalDate startDate, LocalDate endDate, String monthKey, String filePath) {
        int totalRecords = 0;
        int dayCount = 0;
        LocalDate currentDate = startDate;
        boolean isFirstBatch = true;
        
        while (!currentDate.isAfter(endDate)) {
            dayCount++;
            try {
                String dateStr = currentDate.format(DATE_FORMATTER);
                //String dateStr = date.format(DATE_FORMATTER);
                String endStr=currentDate.plusDays(1).format(DATE_FORMATTER);

                logger.info("处理{}月{}日的数据（第{}天）", monthKey, dateStr, dayCount);
                
                // 查询指定日期的患者
                List<BaId> baIds = baIdMapper.selectBaIdByTimeRange(dateStr, endStr);
                
                logger.info("{}月{}日查询到{}个患者记录", monthKey, dateStr, baIds.size());
                
                if (baIds.isEmpty()) {
                    currentDate = currentDate.plusDays(1);
                    continue;
                }
                
                Set<String> syxhs = baIds.stream()
                        .map(BaId::getSyxh)
                        .collect(java.util.stream.Collectors.toSet());
                
                // 查询患者信息
                List<Patients> patients = patientMapper.selectPatientsByPatIdList(new ArrayList<>(syxhs));
                
                if (patients.isEmpty()) {
                    logger.info("{}月{}日没有患者数据", monthKey, dateStr);
                    currentDate = currentDate.plusDays(1);
                    continue;
                }
                
                logger.info("{}月{}日查询到{}个患者", monthKey, dateStr, patients.size());
                
                // 处理医疗记录数据
                List<CaseCoding> caseCodingList = medicalRecordQueryService
                        .processMedicalRecords(patients, dateStr, dateStr, dataProcessingService)
                        .get();
                
                if (!caseCodingList.isEmpty()) {
                    logger.info("{}月{}日成功处理{}个CaseCoding记录，开始写入文件", monthKey, dateStr, caseCodingList.size());
                    
                    // 判断是否是最后一天
                    boolean isLastBatch = currentDate.isEqual(endDate);
                    
                    // 立即写入文件
                    int writtenCount = fileWriter.appendToJsonFile(filePath, caseCodingList, isFirstBatch, isLastBatch);
                    totalRecords += writtenCount;
                    
                    logger.info("{}月{}日已写入{}条记录到文件，累计{}条", monthKey, dateStr, writtenCount, totalRecords);
                    
                    // 标记第一批数据已写入
                    isFirstBatch = false;
                } else {
                    logger.info("{}月{}日处理后没有生成CaseCoding记录", monthKey, dateStr);
                }
                
            } catch (Exception e) {
                logger.error("处理{}月{}日数据时发生异常", monthKey, currentDate.format(DATE_FORMATTER), e);
            }
            
            currentDate = currentDate.plusDays(1);
        }
        
        // 如果没有任何数据写入，需要写入空数组
        if (totalRecords == 0 && isFirstBatch) {
            try {
                fileWriter.saveToJsonFile(Collections.emptyList(), filePath);
                logger.info("{}月没有数据，已写入空数组", monthKey);
            } catch (Exception e) {
                logger.error("写入空数组时发生异常", e);
            }
        }
        
        return totalRecords;
    }
}
