package com.medical.record.processor.medical;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.EcgResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 心电图结果数据处理器
 * 负责处理心电图结果相关的数据
 */
@Component
public class EcgResultDataProcessor extends AbstractDataProcessor {

    private static final Logger logger = LoggerFactory.getLogger(EcgResultDataProcessor.class);

    @Override
    public int getPriority() {
        return 7; // 心电图数据第七优先处理
    }

    @Override
    public String getProcessorName() {
        return "EcgResultDataProcessor";
    }

    @Override
    public String getDescription() {
        return "处理器负责处理心电图结果数据，包括结果清洗、格式化和结构化存储";
    }

    @Override
    public ProcessorType getDictionaryKey() {
        return ProcessorType.ECG_RESULT;
    }

    @Override
    protected boolean process(CaseCoding caseItem, Map<String, ?> dataMap) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, List<EcgResult>> ecgResultDict = (Map<String, List<EcgResult>>) dataMap;
            processEcgResults(caseItem, ecgResultDict);
            return true;
        } catch (Exception e) {
            logger.error("心电图结果数据处理失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理心电图结果数据
     *
     * @param caseItem 病例对象
     * @param ecgResultDict 心电图结果字典
     */
    public void processEcgResults(CaseCoding caseItem, Map<String, List<EcgResult>> ecgResultDict) {
        List<EcgResult> patientEcgResults = ecgResultDict.get(caseItem.getPatId());

        if (patientEcgResults != null) {
            // 对心电图结果进行处理和清理
            List<EcgResult> processedEcgResults = new ArrayList<>();
            for (EcgResult result : patientEcgResults) {
                processedEcgResults.add(convertToEcgResult(result));
            }

            // 设置到CaseCoding对象中
            caseItem.setEcgResults(processedEcgResults);
        } else {
            // 如果没有心电图结果，设置为空列表
            caseItem.setEcgResults(new ArrayList<>());
        }
    }

    /**
     * 将EcgResult进行清理和格式化
     *
     * @param ecgResult 原始EcgResult对象
     * @return 处理后的EcgResult对象
     */
    public EcgResult convertToEcgResult(EcgResult ecgResult) {
        EcgResult result = new EcgResult();
        result.setSyxh(cleanText(ecgResult.getSyxh()));
        result.setApplyDate(cleanText(ecgResult.getApplyDate()));
        result.setDiagnosticResult(cleanText(ecgResult.getDiagnosticResult()));
        result.setReportName(cleanText(ecgResult.getReportName()));
        return result;
    }

    /**
     * 清理文本，移除换行符和多余空格
     *
     * @param text 原始文本
     * @return 清理后的文本
     */
    private String cleanText(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return text.replace("\r\n", " ").replace("\n", " ").trim();
    }

}
