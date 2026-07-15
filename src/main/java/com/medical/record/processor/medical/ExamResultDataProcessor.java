package com.medical.record.processor.medical;

import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.ExamResultStructure;
import com.medical.record.entity.ExamResult;
import com.medical.record.util.ExamResultConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 检验结果数据处理器
 * 负责处理检验结果相关的数据
 */
@Component
public class ExamResultDataProcessor extends AbstractDataProcessor {

    private static final Logger logger = LoggerFactory.getLogger(ExamResultDataProcessor.class);

    @Override
    public int getPriority() {
        return 6; // 检验结果数据第六优先处理
    }

    @Override
    public String getProcessorName() {
        return "ExamResultDataProcessor";
    }

    @Override
    public String getDescription() {
        return "处理器负责处理检验结果数据，包括结果清理、格式化和异常值标记";
    }

    @Override
    public ProcessorType getDictionaryKey() {
        return ProcessorType.EXAM_RESULT;
    }

    @Override
    protected boolean process(CaseCoding caseItem, Map<String, ?> dataMap) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, List<ExamResult>> examResultDict = (Map<String, List<ExamResult>>) dataMap;
            processExamResults(caseItem, examResultDict);
            return true;
        } catch (Exception e) {
            logger.error("检验结果数据处理失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理检验结果数据
     *
     * @param caseItem 病例对象
     * @param examResultDict 检验结果字典
     */
    public void processExamResults(CaseCoding caseItem, Map<String, List<ExamResult>> examResultDict) {
        List<ExamResult> patientExamResults = examResultDict.get(caseItem.getPatId());

        if (patientExamResults != null) {
            //按照approveDate升序排序
            patientExamResults.sort(Comparator.comparing(ExamResult::getApproveDate));
            List<ExamResult> examResultsCopy = new ArrayList<>();
            for (ExamResult result : patientExamResults) {
                examResultsCopy.add(convertToExamResult(result));
            }

            ExamResultStructure structuredData = ExamResultConverter.convertToStructuredData(examResultsCopy);
            caseItem.setExamResults(structuredData);
        } else {
            caseItem.setExamResults(new ExamResultStructure());
        }
    }

    /**
     * 将ExamResult转换为新的ExamResult对象
     * 进行数据清理和格式化
     *
     * @param examResult 原始ExamResult对象
     * @return 新的ExamResult对象
     */
    public ExamResult convertToExamResult(ExamResult examResult) {
        ExamResult result = new ExamResult();
        result.setSpecimenType(examResult.getSpecimenType());
        result.setExamItemsMem(examResult.getExamItemsMem());
        result.setSyxh(examResult.getSyxh());
        result.setPatId(examResult.getPatId());
        result.setItemCName(examResult.getItemCName());
        result.setItemEName(examResult.getItemEName());
        result.setItemUnit(examResult.getItemUnit());
        result.setValueFlag(examResult.getValueFlag());
        result.setReferPrint(examResult.getReferPrint());
        result.setApproveDate(examResult.getApproveDate());
        result.setReportType(examResult.getReportType());
        // 设置原始检验结果字段，确保getExamResult()方法能正常工作
        result.setJyjg1(examResult.getJyjg1());
        result.setJyjg2(examResult.getJyjg2());
        result.setJyjg3(examResult.getJyjg3());
        result.setJyjg4(examResult.getJyjg4());
        result.setJyjg5(examResult.getJyjg5());

        // 清理拼接后的检验结果
        result.setExamResult(cleanResultText(examResult.getExamResult()));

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
