package com.medical.record.service;

import com.medical.record.dto.MedicalRecordDataContainer;
import com.medical.record.entity.Patients;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 医疗记录数据获取服务接口
 * 负责统一获取患者的各类医疗记录数据
 * 
 * @author System
 * @version 1.0.0
 */
public interface IMedicalRecordDataService {
    
    /**
     * 异步获取单个患者的所有医疗记录数据
     * 
     * @param syxh 患者ID
     * @return 医疗记录数据容器的CompletableFuture
     */
    CompletableFuture<MedicalRecordDataContainer> getMedicalRecordDataAsync(String syxh);
    
    /**
     * 异步获取多个患者的所有医疗记录数据
     * 
     * @param patients 患者列表
     * @return 医疗记录数据容器的CompletableFuture
     */
    CompletableFuture<MedicalRecordDataContainer> getMedicalRecordDataAsync(List<Patients> patients);
    
    /**
     * 异步获取多个患者的所有医疗记录数据（带日期范围）
     * 
     * @param patients 患者列表
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 医疗记录数据容器的CompletableFuture
     */
    CompletableFuture<MedicalRecordDataContainer> getMedicalRecordDataAsync(
            List<Patients> patients, 
            String startDate, 
            String endDate
    );
    
    /**
     * 同步获取单个患者的所有医疗记录数据
     * 
     * @param syxh 患者ID
     * @return 医疗记录数据容器
     */
    MedicalRecordDataContainer getMedicalRecordData(String syxh);
    
    /**
     * 同步获取多个患者的所有医疗记录数据
     * 
     * @param patients 患者列表
     * @return 医疗记录数据容器
     */
    MedicalRecordDataContainer getMedicalRecordData(List<Patients> patients);
    
    /**
     * 同步获取多个患者的所有医疗记录数据（带日期范围）
     * 
     * @param patients 患者列表
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 医疗记录数据容器
     */
    MedicalRecordDataContainer getMedicalRecordData(
            List<Patients> patients, 
            String startDate, 
            String endDate
    );
}
