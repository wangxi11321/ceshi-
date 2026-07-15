package com.medical.record.service;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 医疗记录查询服务接口
 * 定义医疗记录数据的查询和处理方法
 * 
 * 设计原则：
 * 1. 使用异步编程提高并发性能
 * 2. 支持批量处理和流式处理
 * 3. 提供清晰的错误处理机制
 * 4. 支持数据验证和过滤
 */
public interface IMedicalRecordQueryService {
    
    /**
     * 处理医疗记录数据
     * 
     * @param patients 患者列表
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param dataProcessor 数据处理器
     * @return 处理后的病例编码列表
     */
    CompletableFuture<List<CaseCoding>> processMedicalRecords(
            List<Patients> patients, 
            String startDate, 
            String endDate, 
            IDataProcessingService dataProcessor);
    
    /**
     * 验证输入参数
     * 
     * @param patients 患者列表
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 验证结果，true表示有效，false表示无效
     */
    boolean validateInputParameters(List<Patients> patients, String startDate, String endDate);
    
    /**
     * 过滤有效患者数据
     * 
     * @param patients 原始患者列表
     * @return 过滤后的患者列表
     */
    List<Patients> filterValidPatients(List<Patients> patients);
    
    /**
     * 处理异常情况
     * 
     * @param exception 异常对象
     * @param context 异常上下文信息
     */
    void handleException(Exception exception, String context);
    
    
}