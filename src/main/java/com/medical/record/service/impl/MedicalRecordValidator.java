package com.medical.record.service.impl;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.MedicalRecordPrediction;
import com.medical.record.mapper.MedicalRecordPredictionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 医疗记录验证服务类
 * 负责验证医疗记录的有效性和检查预测记录是否已存在
 */
@Service
public class MedicalRecordValidator {

    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordValidator.class);

    @Autowired
    private MedicalRecordPredictionMapper predictionMapper;

    /**
     * 验证医疗记录是否有效
     *
     * @param record 医疗记录
     * @return 如果记录有效返回true，否则返回false
     */
    public boolean isValidRecord(CaseCoding record) {
        if (record == null) {
            logger.warn("医疗记录为空，视为无效记录");
            return false;
        }

        String syxh = record.getPatId();
        if (syxh == null || syxh.isEmpty()) {
            logger.warn("无法从记录中提取syxh，视为无效记录");
            return false;
        }

        // 可以添加更多验证规则，例如：
        // - 检查必要的字段是否存在
        // - 检查字段值是否符合预期格式
        // - 检查记录是否在有效的时间范围内等

        return true;
    }

    /**
     * 检查预测记录是否已存在
     *
     * @param syxh 首页序号
     * @return 如果记录已存在返回true，否则返回false
     */
    public boolean isPredictionRecordExists(String syxh) {
        if (syxh == null || syxh.isEmpty()) {
            logger.warn("syxh为空，无法检查预测记录是否存在");
            return false;
        }

        try {
            MedicalRecordPrediction existing = predictionMapper.selectBySyxh(syxh);
            return existing != null;
        } catch (Exception e) {
            logger.warn("检查预测记录是否存在时发生异常，syxh: {}", syxh, e);
            // 发生异常时，为了安全起见，返回false，允许继续处理
            return false;
        }
    }

    /**
     * 验证诊断数据是否有效
     *
     * @param diagnoses 诊断数据
     * @return 如果诊断数据有效返回true，否则返回false
     */
    public boolean isValidDiagnoses(String diagnoses) {
        // 如果诊断数据为空或空字符串，视为无效
        if (diagnoses == null || diagnoses.trim().isEmpty()) {
            return false;
        }

        // 可以添加更多诊断数据的验证规则
        // 例如：检查诊断数据格式是否符合要求等

        return true;
    }

    /**
     * 验证日期范围是否有效
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 如果日期范围有效返回true，否则返回false
     */
    public boolean isValidDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        if (startDate == null || endDate == null) {
            logger.warn("日期范围为空");
            return false;
        }

        // 开始日期不能晚于结束日期
        if (startDate.isAfter(endDate)) {
            logger.warn("开始日期晚于结束日期，startDate: {}, endDate: {}", startDate, endDate);
            return false;
        }

        // 可以添加更多日期验证规则，例如：
        // - 日期不能过于久远
        // - 日期范围不能过大等

        return true;
    }
}
