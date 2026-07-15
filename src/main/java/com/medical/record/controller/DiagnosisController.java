package com.medical.record.controller;

import com.medical.record.dto.DiagnosisRequest;
import com.medical.record.dto.DiagnosisResponse;
import com.medical.record.service.IDiagnosisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 诊断信息控制器
 * 提供诊断信息查询的RESTful API接口
 * 
 * @author System
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1")
public class DiagnosisController {

    private static final Logger logger = LoggerFactory.getLogger(DiagnosisController.class);

    @Autowired
    private IDiagnosisService diagnosisService;

    /**
     * 获取出院诊断信息（仅含编码与名称）
     * 
     * 接口路径：/api/v1/diagnoses
     * 请求方式：POST
     * 
     * @param request 诊断请求参数
     * @return 诊断信息响应
     */
    @PostMapping("/diagnoses")
    public ResponseEntity<?> getDiagnoses(@RequestBody DiagnosisRequest request) {
        logger.info("接收到诊断信息查询请求，syxh: {}", request.getSyxh());

        try {
            // 验证请求参数
            if (request.getSyxh() == null || request.getSyxh().trim().isEmpty()) {
                logger.warn("首页序号为空");
                return ResponseEntity.badRequest().body(createErrorResponse("首页序号不能为空"));
            }

            // 验证首页序号长度
            if (request.getSyxh().length() > 30) {
                logger.warn("首页序号长度超过限制: {}", request.getSyxh().length());
                return ResponseEntity.badRequest().body(createErrorResponse("首页序号长度不能超过30"));
            }

            // 查询诊断信息
            DiagnosisResponse response = diagnosisService.getDiagnosisBySyxh(request.getSyxh());

            // 检查是否找到诊断信息
            if (response.getDiagnoses() == null || 
                response.getDiagnoses().getMain() == null) {
                logger.warn("未找到syxh={}的住院记录", request.getSyxh());
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse("Record not found for given syxh"));
            }

            logger.info("成功查询到诊断信息，syxh: {}", request.getSyxh());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("查询诊断信息时发生异常，syxh: {}", request.getSyxh(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Internal server error"));
        }
    }

    /**
     * 创建错误响应
     * 
     * @param errorMessage 错误信息
     * @return 错误响应Map
     */
    private Map<String, String> createErrorResponse(String errorMessage) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", errorMessage);
        return errorResponse;
    }
}
