package com.medical.record.controller;

import com.medical.record.common.ApiResponse;
import com.medical.record.dto.DischargeRecordDetailResponse;
import com.medical.record.dto.DischargeRecordRequest;
import com.medical.record.service.IEmrDischargeRecordService;
import com.medical.record.util.IpUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 电子病历出院记录信息接口控制器
 * <p>
 * 提供HIS系统与电子病历系统对接的出院记录信息查询接口
 * 接口地址：POST /api/v1/emr/discharge/record
 * <p>
 * 功能说明：
 * 1. 获取指定住院记录的详细病历信息
 * 2. 各字段通过DLDM代码标识，便于前端动态渲染和国际化处理
 * 3. 注意：患者基本信息、住院信息、医护人员信息已通过其他系统维护，本接口不再重复返回
 * <p>
 * 文档版本：v1.2
 * 最后更新：2026-03-27
 * 适用范围：医疗信息系统集成
 *
 * @author System
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/emr/discharge")
public class EmrDischargeRecordController {

    private static final Logger logger = LoggerFactory.getLogger(EmrDischargeRecordController.class);

    private final IEmrDischargeRecordService emrDischargeRecordService;

    public EmrDischargeRecordController(IEmrDischargeRecordService emrDischargeRecordService) {
        this.emrDischargeRecordService = emrDischargeRecordService;
    }

    /**
     * 获取出院记录详细信息
     * <p>
     * 接口说明：
     * - 请求方式：POST
     * - Content-Type：application/json;charset=UTF-8
     * - 需要认证：Authorization: Bearer {token}
     * - 可选请求头：X-Request-ID（请求唯一标识）
     * <p>
     * 请求参数：
     * - template_id：模板ID，用于区分不同的病历文书格式（必填，1-50字符）
     * - syxh：首页序号，住院首页的唯一流水号（必填，1-30字符）
     * <p>
     * 响应数据：
     * - 包含template_id、syxh回传
     * - 各病历字段使用DLDM代码标识结构
     *
     * @param request     出院记录请求DTO（包含template_id和syxh）
     * @param httpRequest HTTP请求对象（用于获取X-Request-ID等头信息）
     * @return 出院记录详细信息响应
     */
    @PostMapping("/record")
    public ResponseEntity<ApiResponse<Object>> getDischargeRecordDetail(
            @Valid @RequestBody DischargeRecordRequest request,
            HttpServletRequest httpRequest) {

        long startTime = System.currentTimeMillis();
        String requestId = httpRequest.getHeader("X-Request-ID");
        String clientIp = IpUtils.getClientIp(httpRequest);

        logger.info("[{}] [IP:{}] 接收到获取出院记录请求，templateId: {}, syxh: {}",
                requestId != null ? requestId : "N/A", clientIp, request.getTemplateId(), request.getSyxh());
        logger.debug("[{}] 请求详情 - templateId: {}, syxh: {}, User-Agent: {}",
                requestId, request.getTemplateId(), request.getSyxh(), httpRequest.getHeader("User-Agent"));

        try {
            // 查询出院记录详细信息
            logger.debug("[{}] 开始调用服务层查询出院记录详情", requestId);
            DischargeRecordDetailResponse responseData = emrDischargeRecordService.getDischargeRecordDetail(request);

            if (responseData == null) {
                long duration = System.currentTimeMillis() - startTime;
                logger.warn("[{}] 未找到首页序号为 '{}' 的出院记录，耗时: {}ms", requestId, request.getSyxh(), duration);
                return ResponseEntity.ok()
                        .body(ApiResponse.notFound("未找到首页序号为 '" + request.getSyxh() + "' 的出院记录")
                                .withDuration(duration));
            }

            long duration = System.currentTimeMillis() - startTime;
            logger.info("[{}] 成功获取出院记录详细信息，syxh: {}, 字段数: 7, 耗时: {}ms",
                    requestId, request.getSyxh(), duration);
            logger.debug("[{}] 响应数据摘要 - templateId: {}, syxh: {}, briefHistory长度: {}, admissionDiag长度: {}",
                    requestId,
                    responseData.getTemplate_id(),
                    responseData.getSyxh(),
                    responseData.getBrief_history() != null ? responseData.getBrief_history().getContent().length() : 0,
                    responseData.getAdmission_diag() != null ? responseData.getAdmission_diag().getContent().length() : 0);

            return ResponseEntity.ok()
                    .body(ApiResponse.success("操作成功", responseData, duration));

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("[{}] 获取出院记录时发生异常，syxh: {}, 异常类型: {}, 异常信息: {}",
                    requestId, request.getSyxh(), e.getClass().getSimpleName(), e.getMessage(), e);

            return ResponseEntity.ok()
                    .body(ApiResponse.error(500, "服务器内部错误，请稍后重试或联系技术支持", duration));
        }
    }

}
