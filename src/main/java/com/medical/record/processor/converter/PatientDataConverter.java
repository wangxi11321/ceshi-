package com.medical.record.processor.converter;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.Patients;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 患者数据转换器
 * 负责将患者对象转换为CaseCoding对象
 * 单一职责：专注于数据转换逻辑
 */
@Component
public class PatientDataConverter {

    /**
     * 将患者列表转换为CaseCoding列表
     *
     * @param patients 患者列表
     * @return CaseCoding列表
     */
    public List<CaseCoding> convertToCaseCoding(List<Patients> patients) {
        if (patients == null || patients.isEmpty()) {
            return new ArrayList<>();
        }

        return patients.stream()
                .map(this::convertPatientToCaseCoding)
                .collect(Collectors.toList());
    }

    /**
     * 将单个患者对象转换为CaseCoding对象
     *
     * @param patient 患者对象
     * @return CaseCoding对象
     */
    public CaseCoding convertPatientToCaseCoding(Patients patient) {
        CaseCoding caseCoding = new CaseCoding();

        // 基本信息
        caseCoding.setPatId(patient.getSyxh());
        caseCoding.setMedicalNum(patient.getBlh());
        caseCoding.setBlh(patient.getBlh());
        caseCoding.setName(patient.getHzxm());

        // 出院信息
        caseCoding.setOutHospTime(patient.getCyrq());
        caseCoding.setRyrq(patient.getRyrq());

        // 个人信息
        caseCoding.setSex(patient.getSex());
        caseCoding.setXsnl(patient.getXsnl());

        // 科室信息
        caseCoding.setRyksmc(patient.getRyksmc());
        caseCoding.setCyksmc(patient.getCyksmc());
        caseCoding.setBqmc(patient.getBqmc());
        // 医生信息
        caseCoding.setYsdm(patient.getYsdm());

        return caseCoding;
    }

    /**
     * 批量转换患者数据，支持进度回调
     *
     * @param patients 患者列表
     * @param progressCallback 进度回调函数
     * @return CaseCoding列表
     */
    public List<CaseCoding> convertToCaseCodingWithProgress(
            List<Patients> patients,
            ProgressCallback progressCallback) {

        if (patients == null || patients.isEmpty()) {
            return new ArrayList<>();
        }

        List<CaseCoding> result = new ArrayList<>(patients.size());
        int total = patients.size();

        for (int i = 0; i < total; i++) {
            Patients patient = patients.get(i);
            result.add(convertPatientToCaseCoding(patient));

            // 调用进度回调
            if (progressCallback != null) {
                progressCallback.onProgress(i + 1, total);
            }
        }

        return result;
    }

    /**
     * 进度回调接口
     */
    @FunctionalInterface
    public interface ProgressCallback {
        /**
         * 进度更新回调
         *
         * @param current 当前已处理数量
         * @param total 总数量
         */
        void onProgress(int current, int total);
    }
}
