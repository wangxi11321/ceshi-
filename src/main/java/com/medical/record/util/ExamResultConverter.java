package com.medical.record.util;

import com.medical.record.dto.ExamResultStructure;
import com.medical.record.entity.ExamResult;
import com.medical.record.entity.OrderExamResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExamResultConverter {

    /**
     * 将 OrderExamResult 列表转换为 ExamResult 列表
     * OrderExamResult 来自 orderDb (THIS4) HIS视图查询，
     * ExamResult 为下游处理链路的标准实体
     *
     * @param orderExamResults HIS检验报告列表
     * @return ExamResult 列表
     */
    public static List<ExamResult> convertOrderExamResultsToExamResults(List<OrderExamResult> orderExamResults) {
        if (orderExamResults == null || orderExamResults.isEmpty()) {
            return Collections.emptyList();
        }
        return orderExamResults.stream()
                .filter(result -> {
                    String gdbz = result.getGdbz();
                    return gdbz != null && ("1".equals(gdbz.trim()) || "2".equals(gdbz.trim()));
                })
                .map(ExamResultConverter::convertSingleOrderExamResult)
                .collect(Collectors.toList());
    }

    /**
     * 单个 OrderExamResult → ExamResult 转换
     * 字段映射：
     *   replbmc → examItemsMem (检验项目名)
     *   reprq   → approveDate (审核日期)
     *   xmmc    → itemCName (指标中文名)
     *   xmjg    → jyjg1 → examResult (检验结果)
     *   xmdw    → itemUnit (单位)
     *   jgckz   → referPrint (参考值)
     *   gdbz    → valueFlag (异常标志)
     *   syxh    → syxh
     *
     * 注：来自 ZY_BRSYK 的数据均为住院类型，reportType 默认设为"住院"
     */
    private static ExamResult convertSingleOrderExamResult(OrderExamResult src) {
        ExamResult target = new ExamResult();
        target.setSyxh(src.getSyxh());
        target.setPatId(null); // orderDb查询不返回patId
        target.setExamItemsMem(src.getReplbmc());
        target.setApproveDate(src.getReprq());
        target.setItemCName(src.getXmmc());
        target.setItemEName(null);
        target.setItemUnit(src.getXmdw());
        target.setJyjg1(src.getXmjg());
        target.setJyjg2("");
        target.setJyjg3("");
        target.setJyjg4("");
        target.setJyjg5("");
        target.setReferPrint(src.getJgckz());
        // HIS视图 gdbz 编码：0=正常，↑=偏高，↓=偏低。正常时 valueFlag 设为空
        target.setValueFlag(normalizeGdbz(src.getGdbz()));
        target.setReportType("住院"); // ZY_BRSYK 为住院表，默认住院类型
        return target;
    }

    public static ExamResultStructure convertToStructuredData(List<ExamResult> examResults) {
        if (examResults == null || examResults.isEmpty()) {
            return null;
        }

        ExamResultStructure structure = new ExamResultStructure();

        // 1. 先过滤出 reportType 等于"住院"的检验结果
        List<ExamResult> inpatientResults = examResults.stream()
            .filter(result -> "住院".equals(result.getReportType()))
            .filter(result -> result.getExamItemsMem() != null)
            .filter(result -> result.getApproveDate() != null)
            .collect(Collectors.toList());

        if (inpatientResults.isEmpty()) {
            return null;
        }

        // 2. 按照 examItemsMem 和 approveDate 分组
        Map<String, Map<String, List<ExamResult>>> groupedByProjectAndDate = inpatientResults.stream()
            .collect(Collectors.groupingBy(
                ExamResult::getExamItemsMem,
                Collectors.groupingBy(ExamResult::getApproveDate)
            ));

        if (groupedByProjectAndDate.isEmpty()) {
            return null;
        }

        List<ExamResultStructure.ExamProject> projects = new ArrayList<>();

        // 3. 循环处理分组后的数据
        for (Map.Entry<String, Map<String, List<ExamResult>>> projectEntry : groupedByProjectAndDate.entrySet()) {
            String projectName = projectEntry.getKey();

            for (Map.Entry<String, List<ExamResult>> dateEntry : projectEntry.getValue().entrySet()) {
                String approveDate = dateEntry.getKey();
                List<ExamResult> resultsOnDate = dateEntry.getValue();

                if (resultsOnDate.isEmpty()) {
                    continue;
                }

                ExamResultStructure.ExamProject project = new ExamResultStructure.ExamProject();
                project.setProjectName(projectName);
                project.setApproveDate(approveDate);

                List<ExamResultStructure.ExamItem> items = resultsOnDate.stream()
                    .map(ExamResultConverter::convertToExamItem)
                    .collect(Collectors.toList());

                project.setExamItems(items);
                projects.add(project);
            }
        }

        structure.setExamResults(projects);
        return structure;
    }

    /**
     * 规范化 gdbz（高低标志）值
     * HIS视图 VW_SF_YJJGK.gdbz 编码：
     *   null / "" / "0" → ""   (正常，不显示)
     *   "↑" / "H" / "1"  → "↑" (偏高)
     *   "↓" / "L" / "2"  → "↓" (偏低)
     *   其他非空值 → 原样保留
     */
    private static String normalizeGdbz(String gdbz) {
        if (gdbz == null || gdbz.trim().isEmpty()) {
            return "";
        }
        String trimmed = gdbz.trim();
        // "0" 表示正常，不显示异常标志
        if ("0".equals(trimmed)) {
            return "";
        }
        // 统一偏高标志
        if ("H".equalsIgnoreCase(trimmed) || "1".equals(trimmed) || "high".equalsIgnoreCase(trimmed)) {
            return "↓";
        }
        // 统一偏低标志
        if ("L".equalsIgnoreCase(trimmed) || "2".equals(trimmed) || "low".equalsIgnoreCase(trimmed)) {
            return "↑";
        }
        return trimmed;
    }

    private static ExamResultStructure.ExamItem convertToExamItem(ExamResult examResult) {
        ExamResultStructure.ExamItem item = new ExamResultStructure.ExamItem();
        item.setItemCName(examResult.getItemCName());
        item.setItemEName(examResult.getItemEName());
        item.setItemUnit(examResult.getItemUnit());
        item.setExamResult(examResult.getExamResult());
        item.setReferPrint(examResult.getReferPrint());
        item.setValueFlag(examResult.getValueFlag());
        return item;
    }


}
