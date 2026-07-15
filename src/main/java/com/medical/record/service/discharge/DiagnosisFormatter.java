package com.medical.record.service.discharge;

import com.medical.record.dto.DiagnosisInfo;
import com.medical.record.dto.DiagnosisResponse;
import com.medical.record.entity.Diagnoses;
import com.medical.record.entity.MainCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 诊断格式化工具类
 * 负责诊断信息的提取、清理和格式化
 *
 * @author System
 * @version 1.0.0
 */
@Component
public class DiagnosisFormatter {

    private static final Logger logger = LoggerFactory.getLogger(DiagnosisFormatter.class);

    private static final String DIAGNOSIS_PREFIX = "、";
    private static final String CODE_PREFIX = "（";
    private static final String CODE_SUFFIX = "）";

    /**
     * 诊断项提取模式
     * 匹配以数字开头的诊断项，如"1. 诊断名称"或"1、诊断名称"
     */
    private static final Pattern DIAGNOSIS_ITEM_PATTERN = Pattern.compile(
            "^\\s*[1-9]\\s*[\\.、]?(.+?)$",
            Pattern.MULTILINE);

    /**
     * 非诊断行关键词集合
     * 用于过滤掉非诊断内容的关键词
     */
    private static final List<String> NON_DIAGNOSIS_KEYWORDS = List.of(
            "体格检查", "专科情况", "辅助检查", "诊疗经过", "出院诊断",
            "入院情况", "入院诊断", "治疗经过", "出院医嘱", "出院情况",
            "检查结果", "治疗结果", "患者情况", "病情变化", "治疗措施"
    );

    // ==================== 公共方法 ====================

    /**
     * 格式化诊断项
     * 将诊断内容中的序号项提取并格式化，并重新编号
     *
     * @param diagnosisContent 诊断内容
     * @return 格式化后的诊断字符串
     */
    public String formatDiagnosisItems(String diagnosisContent) {
        if (isBlank(diagnosisContent)) {
            return null;
        }

        List<String> diagnosisList = new ArrayList<>();
        String[] lines = diagnosisContent.split("\\n");
        int diagnosisCount = 0;

        for (String line : lines) {
            String trimmedLine = line.trim();

            if (trimmedLine.isEmpty() || isNonDiagnosisLine(trimmedLine)) {
                continue;
            }

            // 尝试匹配诊断项模式
            Matcher matcher = DIAGNOSIS_ITEM_PATTERN.matcher(trimmedLine);
            String diagnosis;

            if (matcher.find()) {
                // 匹配到编号格式，提取诊断名称
                diagnosis = cleanDiagnosisText(matcher.group(1).trim());
            } else {
                // 未匹配到编号格式，直接清理文本
                diagnosis = cleanDiagnosisText(trimmedLine);
            }

            // 验证诊断内容有效性并添加序号
            if (!isBlank(diagnosis) && !isNonDiagnosisLine(diagnosis)) {
                diagnosisCount++;
                diagnosisList.add(diagnosisCount + DIAGNOSIS_PREFIX + diagnosis);
            }
        }

        return diagnosisList.isEmpty() ? null : String.join("\n", diagnosisList);
    }

    /**
     * 清理诊断文本
     * 移除多余的空格、特殊字符等
     *
     * @param text 原始文本
     * @return 清理后的文本
     */
    public String cleanDiagnosisText(String text) {
        if (isBlank(text)) {
            return null;
        }

        String cleaned = text.trim();
        // 处理 "-1." / "1." / "1、" 等编号前缀（包括负号前缀如 "-1."）
        cleaned = cleaned.replaceAll("^-?\\s*[1-9][0-9]*\\s*[\\.、。]?\\s*", "").trim();
        cleaned = cleaned.replaceAll("[\\s，。；]+$", "");

        return cleaned.isEmpty() ? null : cleaned;
    }

    /**
     * 计算诊断项数量
     *
     * @param diagnosis 诊断字符串
     * @return 诊断项数量
     */
    public int countDiagnosisItems(String diagnosis) {
        if (isBlank(diagnosis)) {
            return 0;
        }

        String[] items = diagnosis.split("\\n");
        int count = 0;
        for (String item : items) {
            String trimmed = item.trim();
            if (!trimmed.isEmpty() && !isNonDiagnosisLine(trimmed)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 从文本中提取诊断信息
     * 支持多种格式的诊断表述
     *
     * @param text 文本内容
     * @return 提取的诊断字符串
     */
    public String extractDiagnosisFromText(String text) {
        if (isBlank(text)) {
            return null;
        }

        // 定义多种诊断提取模式（按优先级排序）
        String[] diagnosisPatterns = {
                "入院诊断[：:\\s]*([\\s\\S]*?)(?=体格检查|专科情况|辅助检查|诊疗经过|出院诊断|$)",
                "入院时诊断[：:\\s]*([\\s\\S]*?)(?=体格检查|专科情况|辅助检查|诊疗经过|出院诊断|$)",
                "初步诊断[：:\\s]*([\\s\\S]*?)(?=体格检查|专科情况|辅助检查|诊疗经过|出院诊断|$)"
        };

        // 依次尝试每种模式
        for (String patternStr : diagnosisPatterns) {
            Pattern pattern = Pattern.compile(patternStr, Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(text);

            if (matcher.find()) {
                String diagnosisContent = matcher.group(1);
                if (!isBlank(diagnosisContent)) {
                    return formatDiagnosisItems(diagnosisContent);
                }
            }
        }

        return null;
    }

    /**
     * 从值中提取诊断信息
     * 先尝试格式化诊断项，如果失败则返回清理后的原始值
     *
     * @param value 诊断内容
     * @return 提取的诊断字符串
     */
    public String extractDiagnosisFromValue(String value) {
        if (value == null || isBlank(value)) {
            return null;
        }

        // 尝试格式化诊断项
        String diagnosis = formatDiagnosisItems(value);
        if (!isBlank(diagnosis)) {
            return diagnosis.trim();
        }

        // 格式化失败，返回清理后的原始值
        String cleaned = value.trim().replaceAll("^-?\\s*", "");
        return cleaned.isEmpty() ? null : cleaned.trim();
    }

    /**
     * 格式化诊断响应为字符串
     *
     * @param diagnosisResponse 诊断响应对象
     * @return 格式化后的诊断字符串
     */
    public String formatDiagnosis(DiagnosisResponse diagnosisResponse) {
        if (diagnosisResponse == null || diagnosisResponse.getDiagnoses() == null) {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        DiagnosisResponse.DiagnosesData diagnosesData = diagnosisResponse.getDiagnoses();

        // 格式化主要诊断
        if (diagnosesData.getMain() != null) {
            DiagnosisInfo mainDiagnosis = diagnosesData.getMain();
            appendDiagnosisInfoItem(sb, mainDiagnosis, "1" + DIAGNOSIS_PREFIX);
        }

        // 格式化其他诊断
        List<DiagnosisInfo> others = diagnosesData.getOthers();
        if (others != null) {
            for (int i = 0; i < others.size(); i++) {
                DiagnosisInfo info = others.get(i);
                if (info != null) {
                    appendDiagnosisInfoItem(sb, info, (i + 2) + DIAGNOSIS_PREFIX);
                }
            }
        }

        String result = sb.toString();
        return result.isEmpty() ? null : result.trim();
    }

    /**
     * 从CaseCoding对象中格式化诊断信息
     *
     * @param diagnoses 诊断对象
     * @return 格式化后的诊断字符串
     */
    public String formatDiagnosisFromDiagnoses(Diagnoses diagnoses) {
        if (diagnoses == null) {
            return null;
        }

        StringBuilder sb = new StringBuilder();

        // 处理主要诊断
        if (diagnoses.getMain() != null) {
            appendMainCodeItem(sb, diagnoses.getMain(), "1" + DIAGNOSIS_PREFIX);
        }

        // 处理其他诊断
        List<MainCode> others = diagnoses.getOthers();
        if (others != null && !others.isEmpty()) {
            for (int i = 0; i < others.size(); i++) {
                appendMainCodeItem(sb, others.get(i), (i + 2) + DIAGNOSIS_PREFIX);
            }
        }

        String result = sb.toString();
        return result.isEmpty() ? null : result.trim();
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 追加诊断信息项到StringBuilder
     *
     * @param sb   StringBuilder对象
     * @param info 诊断信息对象
     * @param prefix 诊断项前缀
     */
    private void appendDiagnosisInfoItem(StringBuilder sb, DiagnosisInfo info, String prefix) {
        appendDiagnosisWithCode(sb, info != null ? info.getName() : null,
                info != null ? info.getCode() : null, prefix);
    }

    /**
     * 追加诊断代码项到StringBuilder
     *
     * @param sb       StringBuilder对象
     * @param mainCode 诊断代码对象
     * @param prefix   诊断项前缀
     */
    private void appendMainCodeItem(StringBuilder sb, MainCode mainCode, String prefix) {
        appendDiagnosisWithCode(sb, mainCode != null ? mainCode.getName() : null,
                mainCode != null ? mainCode.getCode() : null, prefix);
    }

    /**
     * 通用的诊断项追加方法
     *
     * @param sb     StringBuilder对象
     * @param name   诊断名称
     * @param code   诊断编码
     * @param prefix 诊断项前缀
     */
    private void appendDiagnosisWithCode(StringBuilder sb, String name, String code, String prefix) {
        if (!isBlank(name)) {
            sb.append(prefix).append(name.trim());
            if (!isBlank(code)) {
                sb.append(CODE_PREFIX).append(code.trim()).append(CODE_SUFFIX);
            }
            sb.append("\n");
        }
    }

    /**
     * 判断文本行是否为非诊断行
     * 通过检查是否包含特定关键词来判断
     *
     * @param line 文本行
     * @return true如果为非诊断行
     */
    private boolean isNonDiagnosisLine(String line) {
        if (isBlank(line)) {
            return false;
        }

        String lowerLine = line.toLowerCase();
        return NON_DIAGNOSIS_KEYWORDS.stream()
                .anyMatch(keyword -> lowerLine.contains(keyword.toLowerCase()));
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
