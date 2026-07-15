package com.medical.record.processor.medical;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.TempMedicalOrders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 医嘱数据处理器
 * 负责处理临时医嘱相关的数据
 */
@Component
public class MedicalOrderDataProcessor extends AbstractDataProcessor {

    private static final Logger logger = LoggerFactory.getLogger(MedicalOrderDataProcessor.class);

    @Override
    public int getPriority() {
        return 4; // 医嘱数据第四优先处理
    }

    @Override
    public String getProcessorName() {
        return "MedicalOrderDataProcessor";
    }

    @Override
    public String getDescription() {
        return "处理器负责处理临时医嘱数据，包括医嘱的分类和组织";
    }

    @Override
    public ProcessorType getDictionaryKey() {
        return ProcessorType.MEDICAL_ORDER;
    }

    @Override
    protected boolean process(CaseCoding caseItem, Map<String, ?> dataMap) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, List<TempMedicalOrders>> medicalOrderDict = (Map<String, List<TempMedicalOrders>>) dataMap;

            processMedicalOrders(caseItem, medicalOrderDict);
            return true;
        } catch (Exception e) {
            logger.error("医嘱数据处理失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理医嘱数据
     *
     * @param caseItem 病例对象
     * @param medicalOrderDict 医嘱字典
     */
    public void processMedicalOrders(CaseCoding caseItem, Map<String, List<TempMedicalOrders>> medicalOrderDict) {
        List<TempMedicalOrders> patientOrders = medicalOrderDict.get(caseItem.getPatId());
        if (patientOrders != null) {
            //按照operationOrderTime升序排序
            patientOrders.sort(Comparator.comparing(TempMedicalOrders::getOperationOrderTime));
            // 创建新的列表副本，避免引用原始列表
            caseItem.setTempMedicalOrders(new ArrayList<>(patientOrders));
        } else {
            caseItem.setTempMedicalOrders(new ArrayList<>());
        }
    }

    /**
     * 获取医嘱统计信息
     *
     * @param medicalOrders 医嘱列表
     * @return 统计信息
     */
    public MedicalOrderStatistics getMedicalOrderStatistics(List<TempMedicalOrders> medicalOrders) {
        if (medicalOrders == null || medicalOrders.isEmpty()) {
            return new MedicalOrderStatistics();
        }

        int totalCount = medicalOrders.size();
        // 由于TempMedicalOrders没有类型字段，暂时只统计总数
        Set<String> uniqueTypes = new HashSet<>();

        return new MedicalOrderStatistics(totalCount, uniqueTypes.size());
    }

    /**
     * 医嘱统计信息类
     */
    public static class MedicalOrderStatistics {
        private final int totalCount;
        private final int uniqueTypeCount;

        public MedicalOrderStatistics() {
            this(0, 0);
        }

        public MedicalOrderStatistics(int totalCount, int uniqueTypeCount) {
            this.totalCount = totalCount;
            this.uniqueTypeCount = uniqueTypeCount;
        }

        // Getter方法
        public int getTotalCount() { return totalCount; }
        public int getUniqueTypeCount() { return uniqueTypeCount; }

        @Override
        public String toString() {
            return String.format("MedicalOrderStats{total=%d, uniqueTypes=%d}",
                    totalCount, uniqueTypeCount);
        }
    }
}
