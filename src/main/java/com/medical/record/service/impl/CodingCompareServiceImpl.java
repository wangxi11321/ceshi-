package com.medical.record.service.impl;

import com.medical.record.entity.*;
import com.medical.record.mapper.AiCodingMapper;
import com.medical.record.mapper.ClinicalCodingMapper;
import com.medical.record.mapper.MedicalRecordPredictionMapper;
import com.medical.record.service.ICodingCompareService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 编码对比服务实现类
 * 负责临床编码和AI编码的对比分析
 * 
 * @author System
 * @version 1.0.0
 */
@Service
public class CodingCompareServiceImpl implements ICodingCompareService {

    private static final Logger logger = LoggerFactory.getLogger(CodingCompareServiceImpl.class);

    @Autowired
    private ClinicalCodingMapper clinicalCodingMapper;

    @Autowired
    private AiCodingMapper aiCodingMapper;

    @Autowired
    private MedicalRecordPredictionMapper medicalRecordPredictionMapper;


    /**
     * 对比临床编码和AI编码
     * 对比条件：
     * 1. syxh一致
     * 2. 临床编码zdlx=0与AI编码IcdeType=31
     * 3. 比较临床编码zddm和AI编码IcdeCode_yy1
     * 
     * @param patIdList 患者ID列表
     * @return 对比结果列表
     */
    @Override
    public List<CodingCompareResult> compareCoding(List<String> patIdList) {
        logger.info("开始对比临床编码和AI编码，患者ID数量: {}", patIdList.size());

        // 查询临床编码数据
        List<ClinicalCoding> clinicalCodingList = clinicalCodingMapper.selectClinicalCodingByPatIdList(patIdList);
        logger.info("查询到临床编码记录数: {}", clinicalCodingList.size());

        // 查询AI编码数据
        List<AiCoding> aiCodingList = aiCodingMapper.selectAiCodingByPatIdList(patIdList);
        logger.info("查询到AI编码记录数: {}", aiCodingList.size());

        // 筛选临床编码中zdlx=0的主要诊断
        Map<String, ClinicalCoding> clinicalMainDiagnosisMap = clinicalCodingList.stream()
                .filter(c -> "0".equals(c.getZdlx()))
                .collect(Collectors.toMap(
                        ClinicalCoding::getSyxh,
                        c -> c,
                        (existing, replacement) -> existing
                ));

        // 筛选AI编码中flag=31的主要诊断
        Map<String, AiCoding> aiMainDiagnosisMap = aiCodingList.stream()
                .filter(a -> a.getFlag() != null && a.getFlag() == 31)
                .collect(Collectors.toMap(
                        AiCoding::getSyxh,
                        a -> a,
                        (existing, replacement) -> existing
                ));

        // 对比结果列表
        List<CodingCompareResult> compareResults = new ArrayList<>();

        // 遍历临床编码主要诊断，与AI编码对比
        for (Map.Entry<String, ClinicalCoding> entry : clinicalMainDiagnosisMap.entrySet()) {
            String syxh = entry.getKey();
            ClinicalCoding clinical = entry.getValue();
            AiCoding ai = aiMainDiagnosisMap.get(syxh);

            CodingCompareResult result = new CodingCompareResult();
            result.setSyxh(syxh);
            result.setOutdate(ai.getOutdate());
            result.setBah(ai != null ? ai.getBah() : clinical.getBlh());
            result.setClinicalCode(clinical.getZddm());
            result.setClinicalName(clinical.getZdmc());

            if (ai != null) {
                result.setAiCode(ai.getCode());
                result.setAiName(ai.getName());
                // 比较诊断代码是否一致
                result.setIsMatch(Objects.equals(clinical.getZddm(), ai.getCode()));
            } else {
                result.setAiCode(null);
                result.setAiName(null);
                result.setIsMatch(false);
            }

            compareResults.add(result);
        }

        logger.info("对比完成，共生成对比结果数: {}", compareResults.size());

        return compareResults;
    }

    /**
     * 导出对比结果到Excel文件
     * 
     * @param patIdList 患者ID列表
     * @param filePath 导出文件路径
     * @return 导出文件路径
     */
    @Override
    public String exportCompareResultToExcel(List<String> patIdList, String filePath) {
        logger.info("开始导出对比结果到Excel，文件路径: {}", filePath);

        // 获取对比结果
        List<CodingCompareResult> compareResults = compareCoding(patIdList);

        // 创建Excel工作簿
        Workbook workbook = new XSSFWorkbook();

        // 创建工作表
        Sheet sheet = workbook.createSheet("编码对比结果");

        // 创建标题行样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // 创建数据行样式
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setAlignment(HorizontalAlignment.LEFT);

        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {"首页序号(syxh)", "病案号(bah)", "临床诊断代码", "AI诊断代码", "临床诊断名称", "AI诊断名称", "是否一致"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            // 自动调整列宽
            sheet.setColumnWidth(i, 20 * 256);
        }

        // 填充数据行
        int rowNum = 1;
        for (CodingCompareResult result : compareResults) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(result.getSyxh());
            row.createCell(1).setCellValue(result.getBah());
            row.createCell(2).setCellValue(result.getClinicalCode());
            row.createCell(3).setCellValue(result.getAiCode());
            row.createCell(4).setCellValue(result.getClinicalName());
            row.createCell(5).setCellValue(result.getAiName());
            row.createCell(6).setCellValue(result.getIsMatch() ? "是" : "否");
        }

        // 写入文件
        try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
            workbook.write(fileOut);
            logger.info("Excel文件导出成功，文件路径: {}", filePath);
        } catch (IOException e) {
            logger.error("导出Excel文件失败", e);
            throw new RuntimeException("导出Excel文件失败: " + e.getMessage(), e);
        } finally {
            try {
                workbook.close();
            } catch (IOException e) {
                logger.error("关闭工作簿失败", e);
            }
        }

        return filePath;
    }

    /**
     * 按照出院日期范围对比临床编码和AI编码
     * 先从[u_medcardV10].[dbo].[vw_icde_yy]视图查处syxh，然后进行对比
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 对比结果列表
     */
    @Override
    public List<CodingCompareResult> compareCodingByCyrqRange(String startDate, String endDate) {
        logger.info("开始按照出院日期范围对比编码，开始日期: {}, 结束日期: {}", startDate, endDate);

        // 从vw_icde_yy视图根据出院日期范围查询syxh列表
        List<String> syxhList = aiCodingMapper.selectSyxhByCyrqRangeFromVwIcde(startDate, endDate);
        logger.info("从vw_icde_yy视图根据出院日期范围查询到syxh数量: {}", syxhList.size());

        if (syxhList.isEmpty()) {
            logger.warn("未查询到符合出院日期范围的记录");
            return new ArrayList<>();
        }

        // 调用原有的对比方法
        return compareCoding(syxhList);
    }

    /**
     * 按照出院日期范围对比并导出到Excel
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param filePath 导出文件路径
     * @return 导出文件路径
     */
    @Override
    public String exportCompareResultByCyrqRange(String startDate, String endDate, String filePath) {
        logger.info("开始按照出院日期范围导出对比结果到Excel，开始日期: {}, 结束日期: {}, 文件路径: {}",
                startDate, endDate, filePath);

        // 获取对比结果
        List<CodingCompareResult> compareResults = compareCodingByCyrqRange(startDate, endDate);

        // 创建Excel工作簿
        Workbook workbook = new XSSFWorkbook();

        // 创建工作表
        Sheet sheet = workbook.createSheet("编码对比结果");

        // 创建标题行样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // 创建数据行样式
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setAlignment(HorizontalAlignment.LEFT);

        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {"首页序号(syxh)", "病案号(bah)", "临床诊断代码", "AI诊断代码", "临床诊断名称", "AI诊断名称", "是否一致"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            // 自动调整列宽
            sheet.setColumnWidth(i, 20 * 256);
        }

        // 填充数据行
        int rowNum = 1;
        for (CodingCompareResult result : compareResults) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(result.getSyxh());
            row.createCell(1).setCellValue(result.getBah());
            row.createCell(2).setCellValue(result.getClinicalCode());
            row.createCell(3).setCellValue(result.getAiCode());
            row.createCell(4).setCellValue(result.getClinicalName());
            row.createCell(5).setCellValue(result.getAiName());
            row.createCell(6).setCellValue(result.getIsMatch() ? "是" : "否");
        }

        // 写入文件
        try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
            workbook.write(fileOut);
            logger.info("Excel文件导出成功，文件路径: {}", filePath);
        } catch (IOException e) {
            logger.error("导出Excel文件失败", e);
            throw new RuntimeException("导出Excel文件失败: " + e.getMessage(), e);
        } finally {
            try {
                workbook.close();
            } catch (IOException e) {
                logger.error("关闭工作簿失败", e);
            }
        }

        return filePath;
    }


    /**
     * 三方编码对比
     * 对比AI预测(flag=0)、临床医生填写(zdlx=0)、人工审核(flag=31)三方编码
     *
     * @param patIdList 患者ID列表
     * @return 三方对比结果列表
     */
    @Override
    public List<TripleCodingCompareResult> compareTripleCoding(List<String> patIdList) {
        logger.info("开始三方编码对比，患者ID数量: {}", patIdList.size());

        // 查询AI预测结果 (flag=0)
        List<MedicalRecordPrediction> aiPredictionList = medicalRecordPredictionMapper.selectAiPredictionBySyxhList(patIdList);
        logger.info("查询到AI预测记录数: {}", aiPredictionList.size());

        // 查询临床编码 (zdlx=0)
        List<ClinicalCoding> clinicalCodingList = clinicalCodingMapper.selectClinicalCodingByPatIdList(patIdList);
        logger.info("查询到临床编码记录数: {}", clinicalCodingList.size());

        // 查询人工审核编码 (flag=31)
        List<AiCoding> aiCodingList = aiCodingMapper.selectAiCodingByPatIdList(patIdList);
        logger.info("查询到人工审核编码记录数: {}", aiCodingList.size());

        // 筛选临床编码中zdlx=0的主要诊断
        Map<String, ClinicalCoding> clinicalMainDiagnosisMap = clinicalCodingList.stream()
                .filter(c -> "0".equals(c.getZdlx()))
                .collect(Collectors.toMap(
                        ClinicalCoding::getSyxh,
                        c -> c,
                        (existing, replacement) -> existing
                ));

        // 筛选AI编码中flag=31的主要诊断
        Map<String, AiCoding> aiMainDiagnosisMap = aiCodingList.stream()
                .filter(a -> a.getFlag() != null && a.getFlag() == 31)
                .collect(Collectors.toMap(
                        AiCoding::getSyxh,
                        a -> a,
                        (existing, replacement) -> existing
                ));

        // 筛选AI预测中flag=0的主要诊断
        Map<String, MedicalRecordPrediction> aiPredictionMainMap = aiPredictionList.stream()
                .filter(p -> p.getFlag() != null && p.getFlag() == 0)
                .collect(Collectors.toMap(
                        MedicalRecordPrediction::getSyxh,
                        p -> p,
                        (existing, replacement) -> existing
                ));

        // 三方对比结果列表
        List<TripleCodingCompareResult> compareResults = new ArrayList<>();

        // 遍历所有syxh，生成三方对比结果
        Set<String> allSyxh = new HashSet<>();
        allSyxh.addAll(clinicalMainDiagnosisMap.keySet());
        allSyxh.addAll(aiMainDiagnosisMap.keySet());
        allSyxh.addAll(aiPredictionMainMap.keySet());

        for (String syxh : allSyxh) {
            ClinicalCoding clinical = clinicalMainDiagnosisMap.get(syxh);
            AiCoding review = aiMainDiagnosisMap.get(syxh);
            MedicalRecordPrediction aiPrediction = aiPredictionMainMap.get(syxh);

            TripleCodingCompareResult result = new TripleCodingCompareResult();
            result.setSyxh(syxh);
            result.setOutdate(review.getOutdate());
            result.setBah(review != null ? review.getBah() : (clinical != null ? clinical.getBlh() : ""));

            // AI预测
            result.setAiPredictionCode(aiPrediction != null ? aiPrediction.getCode() : null);
            result.setAiPredictionName(aiPrediction != null ? aiPrediction.getName() : null);

            // 临床医生填写
            result.setClinicalCode(clinical != null ? clinical.getZddm() : null);
            result.setClinicalName(clinical != null ? clinical.getZdmc() : null);

            // 人工审核
            result.setReviewCode(review != null ? review.getCode() : null);
            result.setReviewName(review != null ? review.getName() : null);

            // 对比结果
            result.setAiVsClinicalMatch(compareCodes(result.getAiPredictionCode(), result.getClinicalCode()));
            result.setAiVsReviewMatch(compareCodes(result.getAiPredictionCode(), result.getReviewCode()));
            result.setClinicalVsReviewMatch(compareCodes(result.getClinicalCode(), result.getReviewCode()));

            compareResults.add(result);
        }

        logger.info("三方对比完成，共生成对比结果数: {}", compareResults.size());

        return compareResults;
    }

    /**
     * 比较两个编码是否一致
     */
    private boolean compareCodes(String code1, String code2) {
        if (code1 == null && code2 == null) {
            return true;
        }
        if (code1 == null || code2 == null) {
            return false;
        }
        return code1.trim().equals(code2.trim());
    }

    /**
     * 导出三方对比结果到Excel
     *
     * @param patIdList 患者ID列表
     * @param filePath 导出文件路径
     * @return 导出文件路径
     */
    @Override
    public String exportTripleCodingCompareResult(List<String> patIdList, String filePath) {
        logger.info("开始导出三方对比结果到Excel，患者ID数量: {}", patIdList.size());

        // 获取对比结果
        List<TripleCodingCompareResult> compareResults = compareTripleCoding(patIdList);

        // 创建Excel工作簿
        Workbook workbook = new XSSFWorkbook();

        // 创建工作表
        Sheet sheet = workbook.createSheet("三方编码对比结果");

        // 创建标题行样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // 创建数据行样式
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setAlignment(HorizontalAlignment.LEFT);

        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {
                "首页序号(syxh)", "病案号(bah)",
                "AI预测代码", "AI预测名称",
                "临床代码", "临床名称",
                "审核代码", "审核名称",
                "AI与临床一致", "AI与审核一致", "临床与审核一致"
        };
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            // 自动调整列宽
            sheet.setColumnWidth(i, 20 * 256);
        }

        // 填充数据行
        int rowNum = 1;
        for (TripleCodingCompareResult result : compareResults) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(result.getSyxh());
            row.createCell(1).setCellValue(result.getBah());
            row.createCell(2).setCellValue(result.getAiPredictionCode());
            row.createCell(3).setCellValue(result.getAiPredictionName());
            row.createCell(4).setCellValue(result.getClinicalCode());
            row.createCell(5).setCellValue(result.getClinicalName());
            row.createCell(6).setCellValue(result.getReviewCode());
            row.createCell(7).setCellValue(result.getReviewName());
            row.createCell(8).setCellValue(result.getAiVsClinicalMatch() ? "是" : "否");
            row.createCell(9).setCellValue(result.getAiVsReviewMatch() ? "是" : "否");
            row.createCell(10).setCellValue(result.getClinicalVsReviewMatch() ? "是" : "否");
        }

        // 写入文件
        try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
            workbook.write(fileOut);
            logger.info("Excel文件导出成功，文件路径: {}", filePath);
        } catch (IOException e) {
            logger.error("导出Excel文件失败", e);
            throw new RuntimeException("导出Excel文件失败: " + e.getMessage(), e);
        } finally {
            try {
                workbook.close();
            } catch (IOException e) {
                logger.error("关闭工作簿失败", e);
            }
        }

        return filePath;
    }

    /**
     * 按照出院日期范围三方编码对比
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 三方对比结果列表
     */
    @Override
    public List<TripleCodingCompareResult> compareTripleCodingByCyrqRange(String startDate, String endDate) {
        logger.info("开始按照出院日期范围三方编码对比，开始日期: {}, 结束日期: {}", startDate, endDate);

        // 从vw_icde_yy视图根据出院日期范围查询syxh列表
        List<String> syxhList = aiCodingMapper.selectSyxhByCyrqRangeFromVwIcde(startDate, endDate);
        logger.info("根据出院日期范围查询到syxh数量: {}", syxhList.size());

        if (syxhList.isEmpty()) {
            logger.warn("未查询到符合出院日期范围的记录");
            return new ArrayList<>();
        }

        // 调用原有的三方对比方法
        return compareTripleCoding(syxhList);
    }

    /**
     * 按照出院日期范围导出三方对比结果到Excel
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param filePath 导出文件路径
     * @return 导出文件路径
     */
    @Override
    public String exportTripleCodingCompareResultByCyrqRange(String startDate, String endDate, String filePath) {
        logger.info("开始按照出院日期范围导出三方对比结果到Excel，开始日期: {}, 结束日期: {}, 文件路径: {}",
                startDate, endDate, filePath);

        // 获取对比结果
        List<TripleCodingCompareResult> compareResults = compareTripleCodingByCyrqRange(startDate, endDate);

        // 创建Excel工作簿
        Workbook workbook = new XSSFWorkbook();

        // 创建工作表
        Sheet sheet = workbook.createSheet("三方编码对比结果");

        // 创建标题行样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // 创建数据行样式
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setAlignment(HorizontalAlignment.LEFT);

        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {
                "首页序号(syxh)", "病案号(bah)","出院时间",
                "AI预测代码", "AI预测名称",
                "临床代码", "临床名称",
                "审核代码", "审核名称",
                "AI与临床一致", "AI与审核一致", "临床与审核一致"
        };
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            // 自动调整列宽
            sheet.setColumnWidth(i, 20 * 256);
        }

        // 填充数据行
        int rowNum = 1;
        for (TripleCodingCompareResult result : compareResults) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(result.getSyxh());
            row.createCell(1).setCellValue(result.getBah());
            row.createCell(2).setCellValue(result.getOutdate());
            row.createCell(3).setCellValue(result.getAiPredictionCode());
            row.createCell(4).setCellValue(result.getAiPredictionName());
            row.createCell(5).setCellValue(result.getClinicalCode());
            row.createCell(6).setCellValue(result.getClinicalName());
            row.createCell(7).setCellValue(result.getReviewCode());
            row.createCell(8).setCellValue(result.getReviewName());
            row.createCell(9).setCellValue(result.getAiVsClinicalMatch() ? "是" : "否");
            row.createCell(10).setCellValue(result.getAiVsReviewMatch() ? "是" : "否");
            row.createCell(11).setCellValue(result.getClinicalVsReviewMatch() ? "是" : "否");
        }

        // 写入文件
        try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
            workbook.write(fileOut);
            logger.info("Excel文件导出成功，文件路径: {}", filePath);
        } catch (IOException e) {
            logger.error("导出Excel文件失败", e);
            throw new RuntimeException("导出Excel文件失败: " + e.getMessage(), e);
        } finally {
            try {
                workbook.close();
            } catch (IOException e) {
                logger.error("关闭工作簿失败", e);
            }
        }

        return filePath;
    }
}
