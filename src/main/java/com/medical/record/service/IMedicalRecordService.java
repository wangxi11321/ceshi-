package com.medical.record.service;

import com.medical.record.dto.CaseCoding;

import java.time.LocalDate;
import java.util.List;


public interface IMedicalRecordService {
    /**
     * 根据患者ID查询病例编码
     * @param patId 患者ID
     * @return 病例编码DTO
     */
    List<CaseCoding> getMedicalRecordsByDateRange(String startDate, String endDate);
}