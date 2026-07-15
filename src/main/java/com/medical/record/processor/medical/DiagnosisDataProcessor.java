package com.medical.record.processor.medical;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.Diagnoses;
import com.medical.record.entity.MainCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 诊断数据处理器
 * 负责处理诊断相关的数据，包括主要诊断、其他诊断和病理诊断
 */
@Component
public class DiagnosisDataProcessor extends AbstractDataProcessor {

    private static final Logger logger = LoggerFactory.getLogger(DiagnosisDataProcessor.class);

    // 诊断类型常量
    private static final int DIAGNOSIS_MAIN = 31;     // 主要诊断
    private static final int DIAGNOSIS_OTHER = 32;   // 其他诊断
    private static final int DIAGNOSIS_PATHOLOGY = 60; // 病理诊断

    @Override
    public int getPriority() {
        return 1; // 诊断数据优先处理
    }

    @Override
    public String getProcessorName() {
        return "DiagnosisDataProcessor";
    }

    @Override
    public String getDescription() {
        return "处理器负责处理诊断数据，包括主要诊断、其他诊断和病理诊断的分类和排序";
    }

    @Override
    public ProcessorType getDictionaryKey() {
        return ProcessorType.DIAGNOSIS;
    }

    @Override
    protected boolean process(CaseCoding caseItem, Map<String, ?> dataMap) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, List<MainCode>> diagCodeDict = (Map<String, List<MainCode>>) dataMap;
            processDiagnoses(caseItem, diagCodeDict);
            return true;
        } catch (Exception e) {
            logger.error("诊断数据处理失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理诊断数据
     * 
     * @param caseItem 病例对象
     * @param diagCodeDict 诊断编码字典
     */
    public void processDiagnoses(CaseCoding caseItem, Map<String, List<MainCode>> diagCodeDict) {
        Diagnoses diagnoses = new Diagnoses();

        List<MainCode> patientDiags = diagCodeDict.get(caseItem.getPatId());
        if (patientDiags != null) {
            // 处理主要诊断
            MainCode mainDiagnosis = patientDiags.stream()
                    .filter(x -> x.getFlag() == DIAGNOSIS_MAIN)
                    .findFirst()
                    .orElse(null);
            diagnoses.setMain(mainDiagnosis);

            // 处理其他诊断，按序号排序
            List<MainCode> otherDiagnoses = patientDiags.stream()
                    .filter(x -> x.getFlag() == DIAGNOSIS_OTHER)
                    .sorted(Comparator.comparing(MainCode::getOrd))
                    .collect(Collectors.toList());
            diagnoses.setOthers(otherDiagnoses);

            // 处理病理诊断，按序号排序
            List<MainCode> pathologyDiagnoses = patientDiags.stream()
                    .filter(x -> x.getFlag() == DIAGNOSIS_PATHOLOGY)
                    .sorted(Comparator.comparing(MainCode::getOrd))
                    .collect(Collectors.toList());
            diagnoses.setPathologys(pathologyDiagnoses);
        }

        caseItem.setDiagnoses(diagnoses);
    }

    /**
     * 验证诊断数据的完整性
     * 
     * @param diagnoses 诊断对象
     * @return 验证结果
     */
    public DiagnosisValidationResult validateDiagnoses(Diagnoses diagnoses) {
        DiagnosisValidationResult result = new DiagnosisValidationResult();

        if (diagnoses == null) {
            result.addError("诊断对象为空");
            return result;
        }

        if (diagnoses.getMain() == null) {
            result.addWarning("缺少主要诊断");
        }

        if (diagnoses.getOthers() != null && diagnoses.getOthers().isEmpty()) {
            result.addInfo("无其他诊断");
        }

        if (diagnoses.getPathologys() != null && diagnoses.getPathologys().isEmpty()) {
            result.addInfo("无病理诊断");
        }

        return result;
    }

    /**
     * 获取诊断统计信息
     * 
     * @param diagnoses 诊断对象
     * @return 统计信息
     */
    public DiagnosisStatistics getDiagnosisStatistics(Diagnoses diagnoses) {
        if (diagnoses == null) {
            return new DiagnosisStatistics();
        }

        int mainCount = diagnoses.getMain() != null ? 1 : 0;
        int otherCount = diagnoses.getOthers() != null ? diagnoses.getOthers().size() : 0;
        int pathologyCount = diagnoses.getPathologys() != null ? diagnoses.getPathologys().size() : 0;

        return new DiagnosisStatistics(mainCount, otherCount, pathologyCount);
    }

    /**
     * 诊断验证结果类
     */
    public static class DiagnosisValidationResult {
        private final java.util.List<String> errors = new java.util.ArrayList<>();
        private final java.util.List<String> warnings = new java.util.ArrayList<>();
        private final java.util.List<String> infos = new java.util.ArrayList<>();

        public void addError(String error) { errors.add(error); }
        public void addWarning(String warning) { warnings.add(warning); }
        public void addInfo(String info) { infos.add(info); }

        public boolean isValid() { return errors.isEmpty(); }
        public java.util.List<String> getErrors() { return new java.util.ArrayList<>(errors); }
        public java.util.List<String> getWarnings() { return new java.util.ArrayList<>(warnings); }
        public java.util.List<String> getInfos() { return new java.util.ArrayList<>(infos); }
    }

    /**
     * 诊断统计信息类
     */
    public static class DiagnosisStatistics {
        private final int mainCount;
        private final int otherCount;
        private final int pathologyCount;
        private final int totalCount;

        public DiagnosisStatistics() {
            this(0, 0, 0);
        }

        public DiagnosisStatistics(int mainCount, int otherCount, int pathologyCount) {
            this.mainCount = mainCount;
            this.otherCount = otherCount;
            this.pathologyCount = pathologyCount;
            this.totalCount = mainCount + otherCount + pathologyCount;
        }

        // Getter方法
        public int getMainCount() { return mainCount; }
        public int getOtherCount() { return otherCount; }
        public int getPathologyCount() { return pathologyCount; }
        public int getTotalCount() { return totalCount; }

        @Override
        public String toString() {
            return String.format("DiagnosisStats{main=%d, other=%d, pathology=%d, total=%d}",
                    mainCount, otherCount, pathologyCount, totalCount);
        }
    }
}
