package com.medical.record.controller;

import com.medical.record.common.Result;
import com.medical.record.dto.DiagnosisResponse;
import com.medical.record.dto.DischargeRecordResponse;
import com.medical.record.service.IDischargeRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 出院记录控制器
 * 提供出院记录生成的RESTful API接口
 *
 * @author System
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/discharge-record")
public class DischargeRecordController {

    private static final Logger logger = LoggerFactory.getLogger(DischargeRecordController.class);

    private final IDischargeRecordService dischargeRecordService;

    public DischargeRecordController(IDischargeRecordService dischargeRecordService) {
        this.dischargeRecordService = dischargeRecordService;
    }

    /**
     * 生成出院记录
     *
     * @param data 患者医疗信息（包含syxh）
     * @return 生成的出院记录
     */
    @PostMapping("/generate")
    public ResponseEntity<Result<DischargeRecordResponse>> generateDischargeRecord(@RequestBody Map<String, Object> data) {
        String syxh = extractSyxhFromBody(data);
        if (syxh == null) {
            return ResponseEntity.badRequest()
                    .body(Result.badRequest("请求参数不能为空"));
        }

        try {
            logger.info("生成出院记录，syxh: {}", syxh);
            DischargeRecordResponse recordResponse = dischargeRecordService.generateDischargeRecord(syxh);

            if (recordResponse == null) {
                return ResponseEntity.ok()
                        .body(Result.error("生成出院记录失败，请稍后重试"));
            }

            return ResponseEntity.ok()
                    .body(Result.success("生成成功", recordResponse));

        } catch (Exception e) {
            logger.error("生成出院记录时发生异常，syxh: {}, 异常类型: {}", syxh, e.getClass().getSimpleName(), e);
            return ResponseEntity.ok()
                    .body(Result.error("生成出院记录失败：" + e.getMessage()));
        }
    }

    /**
     * 获取出院诊断
     *
     * @param request 包含syxh的请求体
     * @return 出院诊断信息
     */
    @PostMapping("/diagnosis")
    public ResponseEntity<Result<DiagnosisResponse>> getDischargeDiagnosis(@RequestBody Map<String, String> request) {
        String syxh = request.get("syxh");
        if (isBlank(syxh)) {
            return ResponseEntity.badRequest()
                    .body(Result.badRequest("首页序号不能为空"));
        }

        try {
            logger.info("获取出院诊断，syxh: {}", syxh);
            DiagnosisResponse diagnosisResponse = dischargeRecordService.getDischargeDiagnosis(syxh);

            if (diagnosisResponse == null || diagnosisResponse.getDiagnoses() == null) {
                return ResponseEntity.ok()
                        .body(Result.notFound("出院诊断信息为空"));
            }

            return ResponseEntity.ok()
                    .body(Result.success("获取成功", diagnosisResponse));

        } catch (Exception e) {
            logger.error("获取出院诊断时发生异常，syxh: {}, 异常类型: {}", syxh, e.getClass().getSimpleName(), e);
            return ResponseEntity.ok()
                    .body(Result.error("获取出院诊断失败：" + e.getMessage()));
        }
    }

    /**
     * 获取辅助检查结果
     *
     * @param syxh 首页序号
     * @return 辅助检查结果
     */
    @GetMapping("/auxiliary-exams/{syxh}")
    public ResponseEntity<Result<Map<String, String>>> getAuxiliaryExams(@PathVariable String syxh) {
        if (isBlank(syxh)) {
            return ResponseEntity.badRequest()
                    .body(Result.badRequest("首页序号不能为空"));
        }

        try {
            logger.info("获取辅助检查结果，syxh: {}", syxh);
            Map<String, String> exams = dischargeRecordService.getAuxiliaryExams(syxh);

            if (exams == null || exams.isEmpty()) {
                return ResponseEntity.ok()
                        .body(Result.notFound("未找到辅助检查结果"));
            }

            return ResponseEntity.ok()
                    .body(Result.success("获取成功", exams));

        } catch (Exception e) {
            logger.error("获取辅助检查结果时发生异常，syxh: {}, 异常类型: {}", syxh, e.getClass().getSimpleName(), e);
            return ResponseEntity.ok()
                    .body(Result.error("获取辅助检查结果失败：" + e.getMessage()));
        }
    }

    /**
     * 获取入院诊断
     *
     * @param syxh 首页序号
     * @return 入院诊断信息
     */
    @GetMapping("/admission-diagnosis/{syxh}")
    public ResponseEntity<Result<String>> getAdmissionDiagnosis(@PathVariable String syxh) {
        if (isBlank(syxh)) {
            return ResponseEntity.badRequest()
                    .body(Result.badRequest("首页序号不能为空"));
        }

        try {
            logger.info("获取入院诊断，syxh: {}", syxh);
            String admissionDiagnosis = dischargeRecordService.getAdmissionDiagnosis(syxh);

            if (isBlank(admissionDiagnosis)) {
                return ResponseEntity.ok()
                        .body(Result.notFound("未找到入院诊断信息"));
            }

            return ResponseEntity.ok()
                    .body(Result.success("获取成功", admissionDiagnosis));

        } catch (Exception e) {
            logger.error("获取入院诊断时发生异常，syxh: {}, 异常类型: {}", syxh, e.getClass().getSimpleName(), e);
            return ResponseEntity.ok()
                    .body(Result.error("获取入院诊断失败：" + e.getMessage()));
        }
    }

    /**
     * 从请求体中提取首页序号
     */
    private String extractSyxhFromBody(Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            logger.warn("请求参数为空");
            return null;
        }
        Object syxhObj = data.get("syxh");
        if (syxhObj == null) {
            logger.warn("首页序号参数缺失");
            return null;
        }
        return syxhObj.toString().trim();
    }

    /**
     * 判断字符串是否为空或仅包含空白字符
     */
    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
}
