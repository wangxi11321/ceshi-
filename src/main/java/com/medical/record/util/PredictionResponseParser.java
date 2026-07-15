package com.medical.record.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.record.dto.DiagnosisInfo;
import com.medical.record.dto.DiagnosisResponse;
import com.medical.record.dto.PredictionResponse;
import com.medical.record.dto.ScoredPredictionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 预测响应解析器
 * 用于解析大模型预测结果（支持带score的新格式和旧格式）
 */
@Component
public class PredictionResponseParser {

    private static final Logger logger = LoggerFactory.getLogger(PredictionResponseParser.class);

    private final ObjectMapper objectMapper;

    @Autowired
    public PredictionResponseParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 解析预测响应
     * 支持两种格式：
     * 1. 带score的新格式（ScoredPredictionResponse）：diagnoses.main为数组，需选出score最大的作为主诊断
     * 2. 旧格式（PredictionResponse）：diagnoses.main为单个对象
     *
     * @param predictionResult 预测结果JSON字符串
     * @return 解析后的诊断响应
     */
    public DiagnosisResponse parse(String predictionResult) {
        DiagnosisResponse response = new DiagnosisResponse();

        if (predictionResult == null || predictionResult.isEmpty()) {
            logger.warn("预测结果为空");
            return response;
        }

        // 首先检查JSON中是否包含"score"字段，以此判断是新格式还是旧格式
        boolean hasScoreFormat = predictionResult.contains("\"score\"") || predictionResult.contains("'score'");

        if (hasScoreFormat) {
            try {
                // 尝试解析为带score的新格式
                ScoredPredictionResponse scoredResponse = objectMapper.readValue(predictionResult, ScoredPredictionResponse.class);

                if (scoredResponse.getDiagnoses() != null && scoredResponse.getDiagnoses().getMain() != null
                        && !scoredResponse.getDiagnoses().getMain().isEmpty()) {
                    logger.info("检测到带score的新格式响应");
                    return parseScoredPredictionResponse(scoredResponse);
                }
            } catch (Exception e) {
                logger.warn("解析带score格式失败: {}", e.getMessage());
            }
        }

        try {
            // 回退到旧格式解析
            PredictionResponse predictionResponse = objectMapper.readValue(predictionResult, PredictionResponse.class);
            return parseLegacyPredictionResponse(predictionResponse);
        } catch (Exception e) {
            logger.error("解析预测结果失败: {}", e.getMessage(), e);
        }

        return response;
    }

    /**
     * 解析带score的新格式响应
     * 从diagnoses.main数组中选出score最大的作为主诊断，其余放到others中
     *
     * @param scoredResponse 带score的预测响应
     * @return 解析后的诊断响应
     */
    private DiagnosisResponse parseScoredPredictionResponse(ScoredPredictionResponse scoredResponse) {
        DiagnosisResponse response = new DiagnosisResponse();
        DiagnosisResponse.DiagnosesData diagnosesData = new DiagnosisResponse.DiagnosesData();

        ScoredPredictionResponse.ScoredDiagnoses diagnoses = scoredResponse.getDiagnoses();
        if (diagnoses == null) {
            logger.warn("ScoredPredictionResponse中diagnoses为空");
            return response;
        }
        // 过滤score为0的项，但如果过滤后main列表为空，则保留原始列表（确保至少有一个主诊断）
        List<ScoredPredictionResponse.ScoredDiagnosis> originalMainList = diagnoses.getMain() != null ? diagnoses.getMain() : new ArrayList<>();
        List<ScoredPredictionResponse.ScoredDiagnosis> filteredMainList = originalMainList.stream()
                .filter(d -> d != null && d.getScore() > 0)
                .toList();
        
        // 如果过滤后main列表为空，则使用原始列表（包含score为0的项）
        diagnoses.setMain(filteredMainList.isEmpty() ? originalMainList : filteredMainList);
        
        // 过滤others列表中的score为0的项
        diagnoses.setOthers(diagnoses.getOthers() != null ? diagnoses.getOthers().stream()
                .filter(d -> d != null && d.getScore() > 0)
                .toList() : new ArrayList<>());

        // 从main数组中找出score最大的作为主诊断
        List<ScoredPredictionResponse.ScoredDiagnosis> mainList = diagnoses.getMain();
        ScoredPredictionResponse.ScoredDiagnosis mainDiagnosis = null;

        if (mainList != null && !mainList.isEmpty()) {
            // 过滤掉name或code为null的项，然后按score找出最大值
            mainDiagnosis = mainList.stream()
                    .filter(d -> d != null && d.getName() != null && d.getCode() != null)
                    .max((a, b) -> Double.compare(a.getScore(), b.getScore()))
                    .orElse(null);

            if (mainDiagnosis != null) {
                diagnosesData.setMain(new DiagnosisInfo(
                        mainDiagnosis.getCode(),
                        mainDiagnosis.getName()
                ));
                logger.info("选定主诊断: {} ({}), score: {}",
                        mainDiagnosis.getName(), mainDiagnosis.getCode(), mainDiagnosis.getScore());
            }
        }

        // 收集所有其他诊断（main中除最高分外的其余项 + others数组）
        List<DiagnosisInfo> allOthers = new ArrayList<>();

        // 1. 将main数组中除最高分外的其余诊断加入others
        if (mainList != null) {
            for (ScoredPredictionResponse.ScoredDiagnosis item : mainList) {
                if (item == null || item.getName() == null || item.getCode() == null) {
                    continue;
                }
                // 跳过主诊断
                if (mainDiagnosis != null
                        && item.getCode().equals(mainDiagnosis.getCode())
                        && item.getName().equals(mainDiagnosis.getName())) {
                    continue;
                }
                allOthers.add(new DiagnosisInfo(item.getCode(), item.getName()));
            }
        }

        // 2. 将others数组中的诊断加入，并按score从大到小排序
        List<ScoredPredictionResponse.ScoredDiagnosis> othersList = diagnoses.getOthers();
        
        if (othersList != null && !othersList.isEmpty()) {
            // 先过滤有效数据，然后按score从大到小排序
            List<ScoredPredictionResponse.ScoredDiagnosis> sortedOthers = othersList.stream()
                    .filter(item -> item != null && item.getName() != null && item.getCode() != null)
                    .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
                    .collect(java.util.stream.Collectors.toList());
            
            // 将排序后的结果添加到allOthers中
            for (ScoredPredictionResponse.ScoredDiagnosis item : sortedOthers) {
                allOthers.add(new DiagnosisInfo(item.getCode(), item.getName()));
            }
        }

        // 去重：移除与主诊断code相同的其他诊断，并移除其他诊断中的重复code
        List<DiagnosisInfo> deduplicatedOthers = deduplicateOthers(allOthers, mainDiagnosis);
        diagnosesData.setOthers(deduplicatedOthers);
        response.setDiagnoses(diagnosesData);

        int removedCount = allOthers.size() - deduplicatedOthers.size();
        logger.info("成功解析带score的预测结果，主诊断: {}, 其他诊断数量: {} (去重前: {}, 去重: {})",
                diagnosesData.getMain() != null ? diagnosesData.getMain().getName() : "无",
                deduplicatedOthers.size(),
                allOthers.size(),
                removedCount);

        return response;
    }

    /**
     * 解析旧格式响应（兼容原有逻辑）
     *
     * @param predictionResponse 旧格式预测响应
     * @return 解析后的诊断响应
     */
    private DiagnosisResponse parseLegacyPredictionResponse(PredictionResponse predictionResponse) {
        DiagnosisResponse response = new DiagnosisResponse();
        DiagnosisResponse.DiagnosesData diagnosesData = new DiagnosisResponse.DiagnosesData();

        // 设置主要诊断
        if (predictionResponse.getMain() != null) {
            diagnosesData.setMain(new DiagnosisInfo(
                    predictionResponse.getMain().getCode(),
                    predictionResponse.getMain().getName()
            ));
        }

        // 设置其他诊断（去重）
        if (predictionResponse.getOthers() != null && !predictionResponse.getOthers().isEmpty()) {
            List<DiagnosisInfo> others = new ArrayList<>();
            Set<String> seenCodes = new LinkedHashSet<>();
            String mainCode = predictionResponse.getMain() != null ? predictionResponse.getMain().getCode() : null;

            for (PredictionResponse.OtherDiagnosis other : predictionResponse.getOthers()) {
                if (other == null || other.getCode() == null) {
                    continue;
                }
                // 跳过与主诊断相同的code
                if (mainCode != null && mainCode.equals(other.getCode())) {
                    continue;
                }
                // 跳过重复的code
                if (seenCodes.contains(other.getCode())) {
                    continue;
                }
                seenCodes.add(other.getCode());
                others.add(new DiagnosisInfo(other.getCode(), other.getName()));
            }
            diagnosesData.setOthers(others);
        }

        response.setDiagnoses(diagnosesData);

        int originalOthersCount = predictionResponse.getOthers() != null ? predictionResponse.getOthers().size() : 0;
        int finalOthersCount = diagnosesData.getOthers() != null ? diagnosesData.getOthers().size() : 0;
        logger.info("成功解析旧格式预测结果，主要诊断: {}, 其他诊断数量: {} (去重前: {}, 去重: {})",
                predictionResponse.getMain() != null ? predictionResponse.getMain().getName() : "无",
                finalOthersCount,
                originalOthersCount,
                originalOthersCount - finalOthersCount);

        return response;
    }

    /**
     * 对其他诊断进行去重处理
     * 1. 移除与主诊断code相同的诊断
     * 2. 移除其他诊断中的重复code（保留第一个出现的）
     *
     * @param others 原始其他诊断列表
     * @param mainDiagnosis 主诊断（用于排除相同code）
     * @return 去重后的其他诊断列表
     */
    private List<DiagnosisInfo> deduplicateOthers(List<DiagnosisInfo> others, ScoredPredictionResponse.ScoredDiagnosis mainDiagnosis) {
        if (others == null || others.isEmpty()) {
            return new ArrayList<>();
        }

        // 使用LinkedHashSet保持顺序的同时去重
        Set<String> seenCodes = new LinkedHashSet<>();
        List<DiagnosisInfo> result = new ArrayList<>();

        // 主诊断的code
        String mainCode = mainDiagnosis != null ? mainDiagnosis.getCode() : null;

        for (DiagnosisInfo item : others) {
            if (item == null || item.getCode() == null) {
                continue;
            }

            String code = item.getCode();

            // 跳过与主诊断相同的code
            if (mainCode != null && mainCode.equals(code)) {
                continue;
            }

            // 跳过已经出现的code
            if (seenCodes.contains(code)) {
                continue;
            }

            seenCodes.add(code);
            result.add(item);
        }

        return result;
    }
}
