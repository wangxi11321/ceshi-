package com.medical.record.processor.medical;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.RisResults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 病理结果数据处理器
 * 负责处理病理检查结果相关的数据
 */
@Component
public class PathologyResultDataProcessor extends AbstractDataProcessor {

    private static final Logger logger = LoggerFactory.getLogger(PathologyResultDataProcessor.class);

    @Override
    public int getPriority() {
        return 7; // 病理结果数据第七优先处理
    }

    @Override
    public String getProcessorName() {
        return "PathologyResultDataProcessor";
    }

    @Override
    public String getDescription() {
        return "处理器负责处理病理检查结果数据，包括结果清理和格式化";
    }

    @Override
    public ProcessorType getDictionaryKey() {
        return ProcessorType.PATHOLOGY_RESULT;
    }

    @Override
    protected boolean process(CaseCoding caseItem, Map<String, ?> dataMap) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, List<RisResults>> pathologyResultDict = (Map<String, List<RisResults>>) dataMap;
            processPathologyResults(caseItem, pathologyResultDict);
            return true;
        } catch (Exception e) {
            logger.error("病理结果数据处理失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理病理结果数据
     *
     * @param caseItem 病例对象
     * @param pathologyResultDict 病理结果字典
     */
    public void processPathologyResults(CaseCoding caseItem, Map<String, List<RisResults>> pathologyResultDict) {
        List<RisResults> patientPathologyResults = pathologyResultDict.get(caseItem.getPatId());
        if (patientPathologyResults != null) {
            //按照reportTime升序
            patientPathologyResults.sort(Comparator.comparing(RisResults::getReportTime));
            // 创建新的列表副本，并进行数据清理
            List<RisResults> pathologyResultsCopy = new ArrayList<>();
            for (RisResults result : patientPathologyResults) {
                pathologyResultsCopy.add(convertToRisResults(result));
            }
            caseItem.setPathologyResult(pathologyResultsCopy);
        } else {
            caseItem.setPathologyResult(new ArrayList<>());
        }
    }

    /**
     * 将RisResults转换为新的RisResults对象
     * 进行数据清理和格式化
     *
     * @param risResult 原始RisResults对象
     * @return 新的RisResults对象
     */
    private RisResults convertToRisResults(RisResults risResult) {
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

    /**
     * 获取病理结果统计信息
     *
     * @param pathologyResults 病理结果列表
     * @return 统计信息
     */
    public PathologyResultStatistics getPathologyResultStatistics(List<RisResults> pathologyResults) {
        if (pathologyResults == null || pathologyResults.isEmpty()) {
            return new PathologyResultStatistics();
        }

        int totalCount = pathologyResults.size();
        Set<String> uniqueItemTypes = pathologyResults.stream()
                .map(RisResults::getItemName)
                .collect(Collectors.toSet());

        return new PathologyResultStatistics(totalCount, uniqueItemTypes.size());
    }

    /**
     * 病理结果统计信息类
     */
    public static class PathologyResultStatistics {
        private final int totalCount;
        private final int uniqueItemTypeCount;

        public PathologyResultStatistics() {
            this(0, 0);
        }

        public PathologyResultStatistics(int totalCount, int uniqueItemTypeCount) {
            this.totalCount = totalCount;
            this.uniqueItemTypeCount = uniqueItemTypeCount;
        }

        // Getter方法
        public int getTotalCount() { return totalCount; }
        public int getUniqueItemTypeCount() { return uniqueItemTypeCount; }

        @Override
        public String toString() {
            return String.format("PathologyResultStats{total=%d, uniqueItemTypes=%d}",
                    totalCount, uniqueItemTypeCount);
        }
    }
}
