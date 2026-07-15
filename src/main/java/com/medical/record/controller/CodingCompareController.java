package com.medical.record.controller;

import com.medical.record.entity.CodingCompareResult;
import com.medical.record.entity.TripleCodingCompareResult;
import com.medical.record.service.ICodingCompareService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 编码对比控制器
 * 处理临床编码和AI编码对比相关的HTTP请求
 * 
 * @author System
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/coding-compare")
public class CodingCompareController {

    private static final Logger logger = LoggerFactory.getLogger(CodingCompareController.class);

    @Autowired
    private ICodingCompareService codingCompareService;

    /**
     * 对比临床编码和AI编码
     * 
     * @param request 请求参数，包含患者ID列表
     * @return 对比结果
     */
    @PostMapping("/compare")
    public ResponseEntity<Map<String, Object>> compareCoding(@RequestBody Map<String, List<String>> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<String> patIdList = request.get("patIdList");
            if (patIdList == null || patIdList.isEmpty()) {
                response.put("success", false);
                response.put("message", "患者ID列表不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("开始对比编码，患者ID数量: {}", patIdList.size());

            // 执行对比
            List<CodingCompareResult> compareResults = codingCompareService.compareCoding(patIdList);

            // 统计不一致的数量
            long mismatchCount = compareResults.stream()
                    .filter(r -> !r.getIsMatch())
                    .count();

            response.put("success", true);
            response.put("message", "对比完成");
            response.put("total", compareResults.size());
            response.put("mismatchCount", mismatchCount);
            response.put("data", compareResults);

            logger.info("对比完成，总数: {}, 不一致数: {}", compareResults.size(), mismatchCount);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("对比编码失败", e);
            response.put("success", false);
            response.put("message", "对比失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 导出对比结果到Excel文件
     * 
     * @param request 请求参数，包含患者ID列表
     * @return 导出结果，包含文件路径
     */
    @PostMapping("/export")
    public ResponseEntity<Map<String, Object>> exportCompareResult(@RequestBody Map<String, List<String>> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<String> patIdList = request.get("patIdList");
            if (patIdList == null || patIdList.isEmpty()) {
                response.put("success", false);
                response.put("message", "患者ID列表不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("开始导出对比结果到Excel，患者ID数量: {}", patIdList.size());

            // 生成文件名（包含时间戳）
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "coding_compare_result_" + timestamp + ".xlsx";

            // 构建文件路径（放在export目录下）
            String filePath = "export/" + fileName;

            // 导出Excel
            String exportedFilePath = codingCompareService.exportCompareResultToExcel(patIdList, filePath);

            // 验证文件是否生成成功
            File file = new File(exportedFilePath);
            if (!file.exists()) {
                response.put("success", false);
                response.put("message", "文件生成失败");
                return ResponseEntity.internalServerError().body(response);
            }

            response.put("success", true);
            response.put("message", "导出成功");
            response.put("fileName", fileName);
            response.put("filePath", exportedFilePath);
            response.put("fileSize", file.length());

            logger.info("导出成功，文件路径: {}, 文件大小: {} bytes", exportedFilePath, file.length());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("导出对比结果失败", e);
            response.put("success", false);
            response.put("message", "导出失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 对比并导出（一步完成）
     * 
     * @param request 请求参数，包含患者ID列表
     * @return 导出结果
     */
    @PostMapping("/compare-and-export")
    public ResponseEntity<Map<String, Object>> compareAndExport(@RequestBody Map<String, List<String>> request) {
        return exportCompareResult(request);
    }

    /**
     * 按照出院日期范围对比编码
     * 先从[u_medcardV10].[dbo].[vw_icde_yy]视图查处syxh，然后进行对比
     *
     * @param request 请求参数，包含开始日期和结束日期
     * @return 对比结果
     */
    @PostMapping("/compare-by-cyrq")
    public ResponseEntity<Map<String, Object>> compareCodingByCyrq(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String startDate = request.get("startDate");
            String endDate = request.get("endDate");

            if (startDate == null || startDate.isEmpty() || endDate == null || endDate.isEmpty()) {
                response.put("success", false);
                response.put("message", "开始日期和结束日期不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("开始按照出院日期范围对比编码，开始日期: {}, 结束日期: {}", startDate, endDate);

            // 执行对比
            List<CodingCompareResult> compareResults = codingCompareService.compareCodingByCyrqRange(startDate, endDate);

            // 统计不一致的数量
            long mismatchCount = compareResults.stream()
                    .filter(r -> !r.getIsMatch())
                    .count();

            response.put("success", true);
            response.put("message", "对比完成");
            response.put("startDate", startDate);
            response.put("endDate", endDate);
            response.put("total", compareResults.size());
            response.put("mismatchCount", mismatchCount);
            response.put("data", compareResults);

            logger.info("对比完成，总数: {}, 不一致数: {}", compareResults.size(), mismatchCount);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("按照出院日期范围对比编码失败", e);
            response.put("success", false);
            response.put("message", "对比失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 按照出院日期范围导出对比结果到Excel
     * 先从[u_medcardV10].[dbo].[vw_icde_yy]视图查处syxh，然后进行对比导出
     *
     * @param request 请求参数，包含开始日期和结束日期
     * @return 导出结果
     */
    @PostMapping("/export-by-cyrq")
    public ResponseEntity<Map<String, Object>> exportCompareResultByCyrq(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String startDate = request.get("startDate");
            String endDate = request.get("endDate");

            if (startDate == null || startDate.isEmpty() || endDate == null || endDate.isEmpty()) {
                response.put("success", false);
                response.put("message", "开始日期和结束日期不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("开始按照出院日期范围导出对比结果到Excel，开始日期: {}, 结束日期: {}", startDate, endDate);

            // 生成文件名（包含时间戳）
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "coding_compare_result_" + startDate + "_" + endDate + "_" + timestamp + ".xlsx";

            // 构建文件路径（放在export目录下）
            String filePath = "export/" + fileName;

            // 导出Excel
            String exportedFilePath = codingCompareService.exportCompareResultByCyrqRange(startDate, endDate, filePath);

            // 验证文件是否生成成功
            File file = new File(exportedFilePath);
            if (!file.exists()) {
                response.put("success", false);
                response.put("message", "文件生成失败");
                return ResponseEntity.internalServerError().body(response);
            }

            response.put("success", true);
            response.put("message", "导出成功");
            response.put("startDate", startDate);
            response.put("endDate", endDate);
            response.put("fileName", fileName);
            response.put("filePath", exportedFilePath);
            response.put("fileSize", file.length());

            logger.info("导出成功，文件路径: {}, 文件大小: {} bytes", exportedFilePath, file.length());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("按照出院日期范围导出对比结果失败", e);
            response.put("success", false);
            response.put("message", "导出失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 按照出院日期范围对比并导出（一步完成）
     *
     * @param request 请求参数，包含开始日期和结束日期
     * @return 导出结果
     */
    @PostMapping("/compare-and-export-by-cyrq")
    public ResponseEntity<Map<String, Object>> compareAndExportByCyrq(@RequestBody Map<String, String> request) {
        return exportCompareResultByCyrq(request);
    }


    /**
     * 三方编码对比
     * 对比AI预测(flag=0)、临床医生填写(zdlx=0)、人工审核(flag=31)三方编码
     *
     * @param request 请求参数，包含患者ID列表
     * @return 三方对比结果
     */
    @PostMapping("/triple-compare")
    public ResponseEntity<Map<String, Object>> compareTripleCoding(@RequestBody Map<String, List<String>> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<String> patIdList = request.get("patIdList");
            if (patIdList == null || patIdList.isEmpty()) {
                response.put("success", false);
                response.put("message", "患者ID列表不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("开始三方编码对比，患者ID数量: {}", patIdList.size());

            // 执行三方对比
            List<TripleCodingCompareResult> compareResults = codingCompareService.compareTripleCoding(patIdList);

            // 统计不一致的数量
            long aiVsClinicalMismatch = compareResults.stream()
                    .filter(r -> !r.getAiVsClinicalMatch())
                    .count();
            long aiVsReviewMismatch = compareResults.stream()
                    .filter(r -> !r.getAiVsReviewMatch())
                    .count();
            long clinicalVsReviewMismatch = compareResults.stream()
                    .filter(r -> !r.getClinicalVsReviewMatch())
                    .count();

            response.put("success", true);
            response.put("message", "三方对比完成");
            response.put("total", compareResults.size());
            response.put("aiVsClinicalMismatch", aiVsClinicalMismatch);
            response.put("aiVsReviewMismatch", aiVsReviewMismatch);
            response.put("clinicalVsReviewMismatch", clinicalVsReviewMismatch);
            response.put("data", compareResults);

            logger.info("三方对比完成，总数: {}, AI与临床不一致: {}, AI与审核不一致: {}, 临床与审核不一致: {}",
                    compareResults.size(), aiVsClinicalMismatch, aiVsReviewMismatch, clinicalVsReviewMismatch);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("三方编码对比失败", e);
            response.put("success", false);
            response.put("message", "对比失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 导出三方对比结果到Excel
     *
     * @param request 请求参数，包含患者ID列表
     * @return 导出结果
     */
    @PostMapping("/triple-export")
    public ResponseEntity<Map<String, Object>> exportTripleCompareResult(@RequestBody Map<String, List<String>> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<String> patIdList = request.get("patIdList");
            if (patIdList == null || patIdList.isEmpty()) {
                response.put("success", false);
                response.put("message", "患者ID列表不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("开始导出三方对比结果到Excel，患者ID数量: {}", patIdList.size());

            // 生成文件名（包含时间戳）
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "triple_coding_compare_result_" + timestamp + ".xlsx";

            // 构建文件路径（放在export目录下）
            String filePath = "export/" + fileName;

            // 导出Excel
            String exportedFilePath = codingCompareService.exportTripleCodingCompareResult(patIdList, filePath);

            // 验证文件是否生成成功
            File file = new File(exportedFilePath);
            if (!file.exists()) {
                response.put("success", false);
                response.put("message", "文件生成失败");
                return ResponseEntity.internalServerError().body(response);
            }

            response.put("success", true);
            response.put("message", "导出成功");
            response.put("fileName", fileName);
            response.put("filePath", exportedFilePath);
            response.put("fileSize", file.length());

            logger.info("导出成功，文件路径: {}, 文件大小: {} bytes", exportedFilePath, file.length());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("导出三方对比结果失败", e);
            response.put("success", false);
            response.put("message", "导出失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 按照出院日期范围三方编码对比
     *
     * @param request 请求参数，包含开始日期和结束日期
     * @return 三方对比结果
     */
    @PostMapping("/triple-compare-by-cyrq")
    public ResponseEntity<Map<String, Object>> compareTripleCodingByCyrq(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String startDate = request.get("startDate");
            String endDate = request.get("endDate");

            if (startDate == null || startDate.isEmpty() || endDate == null || endDate.isEmpty()) {
                response.put("success", false);
                response.put("message", "开始日期和结束日期不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("开始按照出院日期范围三方编码对比，开始日期: {}, 结束日期: {}", startDate, endDate);

            // 执行三方对比
            List<TripleCodingCompareResult> compareResults = codingCompareService.compareTripleCodingByCyrqRange(startDate, endDate);

            // 统计不一致的数量
            long aiVsClinicalMismatch = compareResults.stream()
                    .filter(r -> !r.getAiVsClinicalMatch())
                    .count();
            long aiVsReviewMismatch = compareResults.stream()
                    .filter(r -> !r.getAiVsReviewMatch())
                    .count();
            long clinicalVsReviewMismatch = compareResults.stream()
                    .filter(r -> !r.getClinicalVsReviewMatch())
                    .count();

            response.put("success", true);
            response.put("message", "三方对比完成");
            response.put("startDate", startDate);
            response.put("endDate", endDate);
            response.put("total", compareResults.size());
            response.put("aiVsClinicalMismatch", aiVsClinicalMismatch);
            response.put("aiVsReviewMismatch", aiVsReviewMismatch);
            response.put("clinicalVsReviewMismatch", clinicalVsReviewMismatch);
            response.put("data", compareResults);

            logger.info("三方对比完成，总数: {}, AI与临床不一致: {}, AI与审核不一致: {}, 临床与审核不一致: {}",
                    compareResults.size(), aiVsClinicalMismatch, aiVsReviewMismatch, clinicalVsReviewMismatch);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("按照出院日期范围三方编码对比失败", e);
            response.put("success", false);
            response.put("message", "对比失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 按照出院日期范围导出三方对比结果到Excel
     *
     * @param request 请求参数，包含开始日期和结束日期
     * @return 导出结果
     */
    @PostMapping("/triple-export-by-cyrq")
    public ResponseEntity<Map<String, Object>> exportTripleCompareResultByCyrq(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String startDate = request.get("startDate");
            String endDate = request.get("endDate");

            if (startDate == null || startDate.isEmpty() || endDate == null || endDate.isEmpty()) {
                response.put("success", false);
                response.put("message", "开始日期和结束日期不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("开始按照出院日期范围导出三方对比结果到Excel，开始日期: {}, 结束日期: {}", startDate, endDate);

            // 生成文件名（包含时间戳）
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "triple_coding_compare_result_" + startDate + "_" + endDate + "_" + timestamp + ".xlsx";

            // 构建文件路径（放在export目录下）
            String filePath = "export/" + fileName;

            // 导出Excel
            String exportedFilePath = codingCompareService.exportTripleCodingCompareResultByCyrqRange(startDate, endDate, filePath);

            // 验证文件是否生成成功
            File file = new File(exportedFilePath);
            if (!file.exists()) {
                response.put("success", false);
                response.put("message", "文件生成失败");
                return ResponseEntity.internalServerError().body(response);
            }

            response.put("success", true);
            response.put("message", "导出成功");
            response.put("startDate", startDate);
            response.put("endDate", endDate);
            response.put("fileName", fileName);
            response.put("filePath", exportedFilePath);
            response.put("fileSize", file.length());

            logger.info("导出成功，文件路径: {}, 文件大小: {} bytes", exportedFilePath, file.length());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("按照出院日期范围导出三方对比结果失败", e);
            response.put("success", false);
            response.put("message", "导出失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 三方对比并导出（一步完成）
     *
     * @param request 请求参数，包含患者ID列表
     * @return 导出结果
     */
    @PostMapping("/triple-compare-and-export")
    public ResponseEntity<Map<String, Object>> tripleCompareAndExport(@RequestBody Map<String, List<String>> request) {
        return exportTripleCompareResult(request);
    }

    /**
     * 按照出院日期范围三方对比并导出（一步完成）
     *
     * @param request 请求参数，包含开始日期和结束日期
     * @return 导出结果
     */
    @PostMapping("/triple-compare-and-export-by-cyrq")
    public ResponseEntity<Map<String, Object>> tripleCompareAndExportByCyrq(@RequestBody Map<String, String> request) {
        return exportTripleCompareResultByCyrq(request);
    }
}
