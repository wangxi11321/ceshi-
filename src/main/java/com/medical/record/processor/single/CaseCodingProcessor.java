package com.medical.record.processor.single;

import com.medical.record.dto.CaseCoding;
import com.medical.record.processor.dictionary.DataDictionaryBuilder;
import com.medical.record.processor.medical.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 单个病例数据处理器
 * 负责处理单个CaseCoding对象的所有相关数据
 * 确保线程安全：每个CaseCoding只被一个线程处理
 */
@Component
public class CaseCodingProcessor {

    private static final Logger logger = LoggerFactory.getLogger(CaseCodingProcessor.class);

    @Autowired
    private MedicalDataProcessorFactory processorFactory;

    /**
     * 处理单个病例的所有数据
     *
     * @param caseItem     病例对象
     * @param dictionaries 数据字典容器
     */
    public void processCaseItem(CaseCoding caseItem, DataDictionaryBuilder.DictionaryContainer dictionaries) {
        try {
            // 创建处理器上下文
            ProcessorContext context = new ProcessorContext();

            // 使用ProcessorType枚举将所有数据字典放入上下文中
            context.put(ProcessorType.DIAGNOSIS, dictionaries.getDiagCodeDict());
            context.put(ProcessorType.PROCEDURE, dictionaries.getProcedureDict());
            context.put(ProcessorType.EMR_RECORD, dictionaries.getEmrRecordDict());
            context.put(ProcessorType.MEDICAL_ORDER, dictionaries.getMedicalOrderDict());
            context.put(ProcessorType.RIS_RESULT, dictionaries.getRisResultDict());
            context.put(ProcessorType.PATHOLOGY_RESULT, dictionaries.getPathologyResultDict());
            context.put(ProcessorType.EXAM_RESULT, dictionaries.getExamResultDict());
            context.put(ProcessorType.UNCATEGORIZED_SURGERIES, dictionaries.getUncategorizedSurgeriesDict());
            context.put(ProcessorType.ECG_RESULT, dictionaries.getEcgResultDict());
            context.put(ProcessorType.UNREGISTERED_PROCEDURE, dictionaries.getUnregisteredProcedureDict());

            // 使用工厂类执行所有处理器（按优先级顺序）
            processorFactory.executeAllProcessors(caseItem, context);

            logger.debug("成功处理患者{}的所有数据", caseItem.getPatId());
        } catch (RuntimeException e) {
            logger.error("处理患者{}的数据时发生错误", caseItem.getPatId(), e);
            throw e;
        }
    }

    /**
     * 批量处理多个病例（用于测试或特殊场景）
     * 注意：此方法是顺序处理，不是并发处理
     *
     * @param caseItems    病例列表
     * @param dictionaries 数据字典容器
     */
    public void processCaseItemsSequentially(List<CaseCoding> caseItems,
                                             DataDictionaryBuilder.DictionaryContainer dictionaries) {
        for (CaseCoding caseItem : caseItems) {
            try {
                processCaseItem(caseItem, dictionaries);
            } catch (Exception e) {
                logger.error("批量处理中，处理病例{}时发生错误", caseItem.getPatId(), e);
                // 继续处理其他病例
            }
        }
    }

    /**
     * 验证病例数据的完整性
     *
     * @param caseItem 病例对象
     * @return 验证结果
     */
    public ValidationResult validateCaseItem(CaseCoding caseItem) {
        ValidationResult result = new ValidationResult();

        if (caseItem == null) {
            result.addError("病例对象为空");
            return result;
        }

        if (caseItem.getPatId() == null || caseItem.getPatId().trim().isEmpty()) {
            result.addError("患者ID为空");
        }

        if (caseItem.getMedicalNum() == null || caseItem.getMedicalNum().trim().isEmpty()) {
            result.addWarning("病历号为空");
        }

        // 可以添加更多验证逻辑

        return result;
    }

    /**
     * 验证结果类
     */
    public static class ValidationResult {
        private final List<String> errors = new ArrayList<>();
        private final List<String> warnings = new ArrayList<>();

        public void addError(String error) {
            errors.add(error);
        }

        public void addWarning(String warning) {
            warnings.add(warning);
        }

        public boolean isValid() {
            return errors.isEmpty();
        }

        public boolean hasWarnings() {
            return !warnings.isEmpty();
        }

        public List<String> getErrors() {
            return new ArrayList<>(errors);
        }

        public List<String> getWarnings() {
            return new ArrayList<>(warnings);
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            if (!errors.isEmpty()) {
                sb.append("Errors: ").append(errors).append("\n");
            }
            if (!warnings.isEmpty()) {
                sb.append("Warnings: ").append(warnings);
            }
            return sb.toString();
        }
    }
}
