package com.medical.record.service.discharge;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.EcgResult;
import com.medical.record.entity.RisResults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExamResultProcessorEcgMergeTest {

    private ExamResultProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new ExamResultProcessor();
    }

    @Test
    @DisplayName("心电图合并到检查且不再输出独立标题")
    void shouldMergeEcgIntoInspection() {
        RisResults risResult = new RisResults();
        risResult.setPatId("1070535");
        risResult.setItemName("新区CT");
        risResult.setCheckPart("胸部CT平扫");
        risResult.setItemResult("未见明显异常");
        risResult.setReportTime("2026-07-20 10:00:00");

        EcgResult ecgResult = new EcgResult();
        ecgResult.setSyxh("1070535");
        ecgResult.setApplyDate("2026-07-21 09:30:00");
        ecgResult.setReportName("常规心电");
        ecgResult.setDiagnosticResult("窦性心律");

        CaseCoding caseCoding = new CaseCoding();
        caseCoding.setPatId("1070535");
        caseCoding.setRisResults(List.of(risResult));
        caseCoding.setEcgResults(List.of(ecgResult));

        AuxiliaryExamResult result = processor.getAuxiliaryExams(caseCoding);

        assertNotNull(result);
        assertNull(result.getEcgText(), "心电图不应再作为独立段落返回");
        assertNotNull(result.getInspectionText());
        assertTrue(result.getInspectionText().startsWith("【检查】\n"));
        assertTrue(result.getInspectionText().contains("新区CT：检查结果："));
        assertTrue(result.getInspectionText().contains("常规心电：诊断结果：窦性心律"));
        assertFalse(result.getInspectionText().contains("【心电图】"));
    }

    @Test
    @DisplayName("只有心电图时仍归类到检查")
    void shouldAddInspectionHeadingWhenOnlyEcgExists() {
        EcgResult ecgResult = new EcgResult();
        ecgResult.setSyxh("1070535");
        ecgResult.setApplyDate("2026-07-21");
        ecgResult.setReportName("常规心电");
        ecgResult.setDiagnosticResult("窦性心律");

        CaseCoding caseCoding = new CaseCoding();
        caseCoding.setPatId("1070535");
        caseCoding.setEcgResults(List.of(ecgResult));

        AuxiliaryExamResult result = processor.getAuxiliaryExams(caseCoding);

        assertNotNull(result);
        assertNull(result.getEcgText());
        assertTrue(result.getInspectionText().startsWith("【检查】\n"));
        assertFalse(result.getInspectionText().contains("【心电图】"));
    }
}
