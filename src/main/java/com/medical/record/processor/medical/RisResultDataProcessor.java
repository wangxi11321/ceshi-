package com.medical.record.processor.medical;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.RisResults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 检查结果数据处理器
 * 负责处理RIS检查结果相关的数据
 */
@Component
public class RisResultDataProcessor extends AbstractDataProcessor {

    private static final Logger logger = LoggerFactory.getLogger(RisResultDataProcessor.class);

    @Override
    public int getPriority() {
        return 5; // 检查结果数据第五优先处理
    }

    @Override
    public String getProcessorName() {
        return "RisResultDataProcessor";
    }

    @Override
    public String getDescription() {
        return "处理器负责处理RIS检查结果数据，包括结果清理和格式化";
    }

    @Override
    public ProcessorType getDictionaryKey() {
        return ProcessorType.RIS_RESULT;
    }

    @Override
    protected boolean process(CaseCoding caseItem, Map<String, ?> dataMap) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, List<RisResults>> risResultDict = (Map<String, List<RisResults>>) dataMap;
            processRisResults(caseItem, risResultDict);
            return true;
        } catch (Exception e) {
            logger.error("检查结果数据处理失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理检查结果数据
     *
     * @param caseItem 病例对象
     * @param risResultDict 检查结果字典
     */
    public void processRisResults(CaseCoding caseItem, Map<String, List<RisResults>> risResultDict) {
        List<RisResults> patientRisResults = risResultDict.get(caseItem.getPatId());
        if (patientRisResults != null) {
            //按照检查时间排序
            patientRisResults.sort(Comparator.comparing(RisResults::getReportTime));
            // 创建新的列表副本，并进行数据清理
            List<RisResults> risResultsCopy = new ArrayList<>();
            for (RisResults result : patientRisResults) {
                risResultsCopy.add(convertToRisResults(result));
            }
            caseItem.setRisResults(risResultsCopy);
        } else {
            caseItem.setRisResults(new ArrayList<>());
        }
    }

    /**
     * 将RisResults转换为新的RisResults对象
     * 进行数据清理和格式化
     *
     * @param risResult 原始RisResults对象
     * @return 新的RisResults对象
     */
    public RisResults convertToRisResults(RisResults risResult) {
        RisResults result = new RisResults();
        result.setItemName(risResult.getItemName());
        result.setItemResult(cleanResultText(risResult.getItemResult()));
        result.setPatId(risResult.getPatId());
        result.setCheckPart(risResult.getCheckPart());
        result.setReportTime(risResult.getReportTime());
        result.setCheckView(risResult.getCheckView());

        return result;
    }

    /**
     * 清理结果文本，移除换行符和多余空格
     *
     * @param text 原始文本
     * @return 清理后的文本
     */
    private String cleanResultText(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return text.replace("\r\n", " ").replace("\n", " ").trim();
    }



}
