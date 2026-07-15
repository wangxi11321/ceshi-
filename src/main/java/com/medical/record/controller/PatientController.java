package com.medical.record.controller;

import com.medical.record.common.PageResult;
import com.medical.record.common.Result;
import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.SearchPatientPageRequest;
import com.medical.record.service.IPatientService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 患者信息控制器
 * 提供患者信息查询的RESTful API接口
 * <p>
 * 设计说明：
 * 1. 前后端分离：返回统一Result对象，便于前端处理
 * 2. 参数验证：控制器层进行基本参数校验
 * 3. 异常转换：将业务异常转换为HTTP响应
 */
@RestController
@RequestMapping("/api/patient")
public class PatientController {

    private static final Logger logger = LoggerFactory.getLogger(PatientController.class);

    /**
     * 数据源类型：JSON文件
     */
    private static final String DATA_SOURCE_JSON = "json";

    /**
     * 数据源类型：数据库
     */
    private static final String DATA_SOURCE_DATABASE = "database";

    /**
     * 请求参数键：数据源
     */
    private static final String PARAM_SOURCE = "source";

    private final IPatientService patientService;

    @Autowired
    public PatientController(IPatientService patientService) {
        this.patientService = patientService;
    }

    /**
     * 根据首页序号获取患者信息
     *
     * @param syxh 首页序号
     * @return 患者信息
     */
    @GetMapping("/{syxh}")
    public ResponseEntity<Result<CaseCoding>> getPatientBySyxh(@PathVariable String syxh) {
        logger.info("查询患者信息，syxh: {}", syxh);

        // 参数校验
        if (StringUtils.isBlank(syxh)) {
            logger.warn("首页序号为空");
            return ResponseEntity.badRequest()
                    .body(Result.badRequest("首页序号不能为空"));
        }

        CaseCoding patientInfo = patientService.getPatientBySyxh(syxh);

        if (patientInfo == null) {
            logger.warn("未找到患者记录，syxh: {}", syxh);
            return ResponseEntity.ok()
                    .body(Result.notFound("未找到患者记录"));
        }

        // 过滤敏感信息：出院记录、疾病诊断
        filterSensitiveInfo(patientInfo);

        logger.info("成功查询患者信息，syxh: {}", syxh);
        return ResponseEntity.ok()
                .body(Result.success("查询成功", patientInfo));
    }

    /**
     * 多条件组合搜索患者（分页）
     *
     * @param request 分页搜索请求，包含搜索参数和分页信息
     * @return 分页患者信息
     */
    @PostMapping("/search/params")
    public ResponseEntity<Result<PageResult<CaseCoding>>> searchPatientsByParams(
            @RequestBody SearchPatientPageRequest request) {
        logger.info("分页搜索患者，请求: {}", request);

        // 参数校验
        if (request == null || request.getParams() == null || !hasValidSearchParam(request.getParams())) {
            logger.warn("分页搜索参数无效");
            return ResponseEntity.badRequest()
                    .body(Result.badRequest("至少需要一个有效的搜索条件"));
        }

        PageResult<CaseCoding> result = patientService.searchPatientsByParamsPageable(request);

        if (result == null || result.getList() == null || result.getList().isEmpty()) {
            logger.warn("未找到符合条件的患者记录");
            return ResponseEntity.ok()
                    .body(Result.success("未找到符合条件的患者记录", PageResult.empty(
                            request.getValidPageNum(), request.getValidPageSize())));
        }

        logger.info("分页搜索成功，共{}条记录", result.getTotal());
        return ResponseEntity.ok()
                .body(Result.success("搜索成功", result));
    }

    /**
     * 根据关键字模糊搜索患者
     *
     * @param keyword 搜索关键字（支持首页序号、病案号、姓名）
     * @return 匹配的患者信息
     */
    @GetMapping("/search")
    public ResponseEntity<Result<CaseCoding>> searchPatients(@RequestParam String keyword) {
        logger.info("关键字搜索患者，关键字: {}", keyword);

        // 参数校验
        if (StringUtils.isBlank(keyword)) {
            logger.warn("搜索关键字为空");
            return ResponseEntity.badRequest()
                    .body(Result.badRequest("搜索关键字不能为空"));
        }

        CaseCoding patientInfo = patientService.searchPatients(keyword);

        if (patientInfo == null) {
            logger.warn("未找到匹配的患者记录");
            return ResponseEntity.ok()
                    .body(Result.notFound("未找到匹配的患者记录"));
        }

        logger.info("成功搜索到患者信息");
        return ResponseEntity.ok()
                .body(Result.success("搜索成功", patientInfo));
    }

    /**
     * 获取所有患者信息列表
     *
     * @return 所有患者信息列表
     */
    @GetMapping("/list")
    public ResponseEntity<Result<List<CaseCoding>>> getAllPatients() {
        logger.info("获取所有患者信息列表");

        List<CaseCoding> patientList = patientService.getAllPatientsList();

        if (patientList == null || patientList.isEmpty()) {
            logger.warn("获取患者列表失败或列表为空");
            return ResponseEntity.ok()
                    .body(Result.success("获取成功", List.of()));
        }

        logger.info("成功获取患者信息列表，共 {} 条记录", patientList.size());
        return ResponseEntity.ok()
                .body(Result.success("获取成功", patientList));
    }

    /**
     * 获取当前查询数据源类型
     *
     * @return 数据源信息
     */
    @GetMapping("/source")
    public ResponseEntity<Result<String>> getQuerySource() {
        logger.info("获取当前查询数据源");

        String source = patientService.getQuerySource();

        return ResponseEntity.ok()
                .body(Result.success("获取成功", source));
    }

    /**
     * 设置查询数据源
     *
     * @param request 包含source字段的请求体
     * @return 操作结果
     */
    @PostMapping("/source")
    public ResponseEntity<Result<Void>> setQuerySource(@RequestBody Map<String, String> request) {
        String source = request.get(PARAM_SOURCE);
        logger.info("设置查询数据源: {}", source);

        // 参数校验
        if (StringUtils.isBlank(source)) {
            logger.warn("数据源参数为空");
            return ResponseEntity.badRequest()
                    .body(Result.badRequest("数据源参数不能为空"));
        }

        // 校验数据源类型
        if (!isValidDataSource(source)) {
            logger.warn("无效的数据源类型: {}", source);
            return ResponseEntity.badRequest()
                    .body(Result.badRequest("无效的数据源类型，支持的类型: json, database"));
        }

        patientService.setQuerySource(source);

        logger.info("数据源切换成功: {}", source);
        return ResponseEntity.ok()
                .body(Result.success("数据源切换成功", null));
    }

    /**
     * 过滤患者敏感信息
     * 移除出院记录和疾病诊断等敏感数据
     *
     * @param patientInfo 患者信息
     */
    private void filterSensitiveInfo(CaseCoding patientInfo) {
        if (patientInfo == null) {
            return;
        }
        patientInfo.setOutHospRecord(null);
        patientInfo.setDiagnoses(null);
    }

    /**
     * 检查是否存在有效的搜索参数
     *
     * @param params 搜索参数Map
     * @return 是否存在有效参数
     */
    private boolean hasValidSearchParam(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return false;
        }
        return params.values().stream()
                .anyMatch(StringUtils::isNotBlank);
    }

    /**
     * 验证数据源类型是否有效
     *
     * @param source 数据源类型
     * @return 是否有效
     */
    private boolean isValidDataSource(String source) {
        return DATA_SOURCE_JSON.equals(source) || DATA_SOURCE_DATABASE.equals(source);
    }
}
