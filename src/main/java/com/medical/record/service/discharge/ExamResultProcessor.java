package com.medical.record.service.discharge;

import com.medical.record.entity.RisResults;
import com.medical.record.dto.ExamResultStructure;
import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.EcgResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 检验/检查结果处理器
 * 负责检验和检查结果的获取、处理和格式化
 *
 * @author System
 * @version 1.0.0
 */
@Component
public class ExamResultProcessor {

    private static final Logger logger = LoggerFactory.getLogger(ExamResultProcessor.class);

    private static final String SEMICOLON_SEPARATOR = "，";


    /**
     * 获取辅助检查结果
     * 检验、检查(RIS)、心电图各自独立处理，返回不同格式
     *
     * @return 辅助检查结果容器，内含三个独立格式化段落
     */
    public AuxiliaryExamResult getAuxiliaryExams(CaseCoding caseCoding) {
        logger.debug("开始获取辅助检查结果，syxh: {}", caseCoding.getPatId());

        String syxh = caseCoding.getPatId();

        try {
            AuxiliaryExamResult result = new AuxiliaryExamResult();

            // 获取并处理检验结果
            ExamResultStructure structure = caseCoding.getExamResults();
            if (structure != null) {
                result.setExamText(buildExamText(structure));
            }

            // 获取并处理检查结果（RIS）
            String inspectionText = null;
            List<RisResults> risResults = caseCoding.getRisResults();
            if (risResults != null && !risResults.isEmpty()) {
                inspectionText = buildInspectionText(risResults);
            }

            // 获取并处理心电图结果
            String ecgText = null;
            List<EcgResult> ecgResults = caseCoding.getEcgResults();
            if (ecgResults != null && !ecgResults.isEmpty()) {
                ecgText = buildEcgText(ecgResults);
            }

            // 心电图属于检查，将其合并到【检查】中，不再单独设置心电图段落
            result.setInspectionText(mergeInspectionAndEcg(inspectionText, ecgText));

            if (result.isEmpty()) {
                logger.warn("未找到辅助检查结果，syxh: {}", syxh);
                return null;
            }

            logger.info("成功获取辅助检查结果，syxh: {}", syxh);
            return result;

        } catch (Exception e) {
            logger.error("获取辅助检查结果时发生异常，syxh: {}, 异常类型: {}", syxh, e.getClass().getSimpleName(), e);
            throw new RuntimeException("获取辅助检查结果失败：" + e.getMessage(), e);
        }
    }


    /**
     * 构建检验报告文本
     * 格式：时间 类别检验报告：项目1结果1标志1，项目2结果2标志2，...；
     * 每类检验报告一行
     *
     * @param structure 检验结果结构
     * @return 格式化后的检验报告文本
     */
    private String buildExamText(ExamResultStructure structure) {
        if (structure.getExamResults() == null || structure.getExamResults().isEmpty()) {
            logger.debug("检验结果为空");
            return null;
        }

        // 用于按projectName去重，保留最后一次的检查结果
        Map<String, String> examResultCache = new LinkedHashMap<>();

        // 处理每个标本类型下的检验项目
        for (ExamResultStructure.ExamProject examProject : structure.getExamResults()) {
            String projectName = examProject.getProjectName();
            String approveDate = examProject.getApproveDate();
            String dateStr = formatDateToDay(approveDate);

            if (examProject.getExamItems() == null || examProject.getExamItems().isEmpty()) {
                continue;
            }

            List<String> itemResults = examProject.getExamItems().stream()
                    .filter(item -> !isBlank(item.getItemCName()))
                    .map(this::formatExamItemWithoutDate)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            if (!itemResults.isEmpty()) {
                String itemsStr = String.join(SEMICOLON_SEPARATOR, itemResults);
                String key = (dateStr.isEmpty() ? "" : dateStr + " ") + projectName + "检验报告";
                examResultCache.put(key, itemsStr);
            }
        }

        // 处理包含关系：如果projectName包含了其他检验项目名称，只保留最近一次的
        List<String> keys = new ArrayList<>(examResultCache.keySet());
        Set<String> keysToRemove = new HashSet<>();
        for (int i = 0; i < keys.size(); i++) {
            String currentKey = keys.get(i);
            for (int j = i + 1; j < keys.size(); j++) {
                String laterKey = keys.get(j);
                if (laterKey.contains(currentKey) && !laterKey.equals(currentKey)) {
                    keysToRemove.add(currentKey);
                    break;
                }
            }
        }
        keysToRemove.forEach(examResultCache::remove);

        if (examResultCache.isEmpty()) {
            return null;
        }

        // 按日期排序后组装多行检验报告文本
        List<String> sortedKeys = new ArrayList<>(examResultCache.keySet());
        // key 格式为 "yyyy-MM-dd projectName检验报告"，自然排序即为日期升序
        sortedKeys.sort(Comparator.naturalOrder());

        StringBuilder sb = new StringBuilder("【检验】");
        for (String key : sortedKeys) {
            if (!sb.isEmpty()) {
                sb.append("\n");
            }
            sb.append(key).append("：").append(examResultCache.get(key)).append("；");
        }

        return sb.toString();
    }

    /**
     * 格式化单个检验项目为 {检查项目} {异常指标} 格式（不带日期）
     *
     * @param item 检验项目
     * @return 格式化后的字符串
     */
    private String formatExamItemWithoutDate(ExamResultStructure.ExamItem item) {
        StringBuilder sb = new StringBuilder();

        // 添加检查项目
        if (!isBlank(item.getItemCName())) {
            sb.append(item.getItemCName().trim());
        }

        // 添加异常指标（结果值 + 异常标志）
        String result = isBlank(item.getExamResult()) ? "" : item.getExamResult().trim();
        String valueFlag = isBlank(item.getValueFlag()) ? "" : item.getValueFlag().trim();

        if (!result.isEmpty() || !valueFlag.isEmpty()) {
            // 输出格式：检验项目 + 结果(含单位) + 异常标识（不加括号和分隔空格）
            sb.append(result);
            if (!valueFlag.isEmpty()) {
                sb.append(valueFlag);
            }
        }

        return !sb.isEmpty() ? sb.toString() : null;
    }

    /**
     * 将日期字符串格式化为仅保留到日的格式
     * 支持格式：yyyy-MM-dd HH:mm:ss 或 yyyy-MM-dd
     *
     * @param dateStr 原始日期字符串
     * @return 格式化后的日期（仅保留到日）
     */
    private String formatDateToDay(String dateStr) {
        if (isBlank(dateStr)) {
            return "";
        }

        String trimmed = dateStr.trim();
        // 支持原始日期格式：2026041010:01:14 (yyyyMMddHH:mm:ss)，提取前8位日期
        if (trimmed.length() >= 8 && !trimmed.contains("-")) {
            String datePart = trimmed.substring(0, 8);
            // 验证前8位是否为纯数字（日期）
            if (datePart.chars().allMatch(Character::isDigit)) {
                // 格式化为 yyyy-MM-dd
                return datePart.substring(0, 4) + "-" + datePart.substring(4, 6) + "-" + datePart.substring(6, 8);
            }
            return trimmed;
        }
        // 如果包含空格，截取空格前的部分（日期部分）
        int spaceIndex = trimmed.indexOf(" ");
        if (spaceIndex > 0) {
            return trimmed.substring(0, spaceIndex);
        }
        // 如果包含T（ISO格式），截取T前的部分
        int tIndex = trimmed.indexOf("T");
        if (tIndex > 0) {
            return trimmed.substring(0, tIndex);
        }
        return trimmed;
    }

    /**
     * 构建检查报告文本（RIS影像）
     * 格式：检查\n日期 类别：检查结果：内容；\n...
     *
     * @param risResults 检查结果列表
     * @return 格式化后的检查报告文本
     */
    private String buildInspectionText(List<RisResults> risResults) {
        // 按时间（排序）和检查项目分组（去重）
        Map<String, Map<String, List<RisResults>>> groupedByDateAndItem = risResults.stream()
                .filter(result -> result.getItemName() != null && result.getReportTime() != null)
                .collect(Collectors.groupingBy(
                        result -> formatDateToDay(result.getReportTime()),
                        TreeMap::new,
                        Collectors.groupingBy(RisResults::getItemName, TreeMap::new, Collectors.toList())
                ));

        if (groupedByDateAndItem.isEmpty()) {
            return null;
        }

        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, Map<String, List<RisResults>>> dateEntry : groupedByDateAndItem.entrySet()) {
            String dateStr = dateEntry.getKey();
            Map<String, List<RisResults>> itemsByDate = dateEntry.getValue();

            for (Map.Entry<String, List<RisResults>> itemEntry : itemsByDate.entrySet()) {
                List<RisResults> results = itemEntry.getValue();

                Set<String> itemResults = results.stream()
                        .map(result -> formatRisItemWithDate(result, dateStr))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());

                if (!itemResults.isEmpty()) {
                    lines.add(String.join(SEMICOLON_SEPARATOR, itemResults));
                }
            }
        }

        if (lines.isEmpty()) {
            return null;
        }

        // 格式：检查\n日期 类别：检查结果：内容；\n...
        StringBuilder sb = new StringBuilder("【检查】\n");
        for (String line : lines) {
            sb.append(line).append("；\n");
        }
        // 去掉最后的换行符
        if (!sb.isEmpty() && sb.charAt(sb.length() - 1) == '\n') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    /**
     * 格式化单个检查项目（RIS）
     * 格式：日期 类别：检查结果：内容
     * 内容 = checkPart + itemResult（空格分隔）
     *
     * @param result  检查结果
     * @param dateStr 日期字符串
     * @return 格式化后的字符串，无内容时返回 null
     */
    private String formatRisItemWithDate(RisResults result, String dateStr) {
        // 构建检查内容：checkPart + itemResult
        String checkPart = isBlank(result.getCheckPart()) ? "" : result.getCheckPart().trim();
        String itemResult = isBlank(result.getItemResult()) ? "" : result.getItemResult().trim();

        StringBuilder content = new StringBuilder();
        if (!checkPart.isEmpty()) {
            content.append(checkPart);
        }
        if (!itemResult.isEmpty()) {
            if (!content.isEmpty()) {
                content.append(" ");
            }
            content.append(itemResult);
        }

        // 无内容时跳过
        if (content.isEmpty()) {
            return null;
        }

        // 格式：日期 类别：检查结果：内容
        StringBuilder sb = new StringBuilder();
        if (!isBlank(dateStr)) {
            sb.append(dateStr.trim()).append(" ");
        }
        String itemName = isBlank(result.getItemName()) ? "" : result.getItemName().trim();
        sb.append(itemName).append("：检查结果：").append(content);

        return sb.toString();
    }

    /**
     * 构建心电图报告文本
     * 格式：心电图\n日期 报告名：诊断结果：内容；\n...
     *
     * @param ecgResults 心电图结果列表
     * @return 格式化后的心电图报告文本
     */
    private String buildEcgText(List<EcgResult> ecgResults) {
        // 按时间（排序）和报告名分组（去重）
        Map<String, Map<String, List<EcgResult>>> groupedByDateAndItem = ecgResults.stream()
                .filter(result -> result.getReportName() != null && result.getApplyDate() != null)
                .collect(Collectors.groupingBy(
                        result -> formatDateToDay(result.getApplyDate()),
                        TreeMap::new,
                        Collectors.groupingBy(EcgResult::getReportName, TreeMap::new, Collectors.toList())
                ));

        if (groupedByDateAndItem.isEmpty()) {
            return null;
        }

        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, Map<String, List<EcgResult>>> dateEntry : groupedByDateAndItem.entrySet()) {
            String dateStr = dateEntry.getKey();
            Map<String, List<EcgResult>> itemsByDate = dateEntry.getValue();

            for (Map.Entry<String, List<EcgResult>> itemEntry : itemsByDate.entrySet()) {
                List<EcgResult> results = itemEntry.getValue();

                Set<String> itemResults = results.stream()
                        .map(result -> formatEcgItemWithDate(result, dateStr))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());

                if (!itemResults.isEmpty()) {
                    lines.add(String.join(SEMICOLON_SEPARATOR, itemResults));
                }
            }
        }

        if (lines.isEmpty()) {
            return null;
        }

        // 格式：日期 报告名：诊断结果：内容；\n...
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            sb.append(line).append("；\n");
        }
        // 去掉最后的换行符
        if (!sb.isEmpty() && sb.charAt(sb.length() - 1) == '\n') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    /**
     * 将心电图内容合并到【检查】中。
     *
     * @param inspectionText RIS检查文本，已包含【检查】标题
     * @param ecgText 心电图文本，不包含独立标题
     * @return 合并后的检查文本
     */
    private String mergeInspectionAndEcg(String inspectionText, String ecgText) {
        boolean hasInspection = !isBlank(inspectionText);
        boolean hasEcg = !isBlank(ecgText);

        if (!hasInspection && !hasEcg) {
            return null;
        }

        if (hasInspection && hasEcg) {
            return inspectionText + "\n" + ecgText;
        }

        if (hasInspection) {
            return inspectionText;
        }

        // 只有心电图时补充【检查】标题，确保输出分类保持一致
        return "【检查】\n" + ecgText;
    }

    /**
     * 格式化单个心电图项目
     * 格式：日期 报告名：诊断结果：内容
     * 内容 = diagnosticResult + reportDescription（空格分隔）
     *
     * @param result  心电图结果
     * @param dateStr 日期字符串
     * @return 格式化后的字符串，无内容时返回 null
     */
    private String formatEcgItemWithDate(EcgResult result, String dateStr) {
        // 构建诊断内容：diagnosticResult + reportDescription
        String diagnosticResult = isBlank(result.getDiagnosticResult()) ? "" : result.getDiagnosticResult().trim();
        String reportDescription = isBlank(result.getReportDescription()) ? "" : result.getReportDescription().trim();

        StringBuilder content = new StringBuilder();
        if (!diagnosticResult.isEmpty()) {
            content.append(diagnosticResult);
        }
        if (!reportDescription.isEmpty()) {
            if (!content.isEmpty()) {
                content.append(" ");
            }
            content.append(reportDescription);
        }

        // 无内容时跳过
        if (content.isEmpty()) {
            return null;
        }

        // 格式：日期 报告名：诊断结果：内容
        StringBuilder sb = new StringBuilder();
        if (!isBlank(dateStr)) {
            sb.append(dateStr.trim()).append(" ");
        }
        String reportName = isBlank(result.getReportName()) ? "" : result.getReportName().trim();
        sb.append(reportName).append("：诊断结果：").append(content);

        return sb.toString();
    }

    /**
     * 判断字符串是否为空或仅包含空白字符
     *
     * @param str 待检查的字符串
     * @return true如果为空或仅包含空白字符
     */
    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
}
