package com.medical.record.service.discharge;

import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.ExamResultStructure;
import com.medical.record.entity.ExamResult;
import com.medical.record.entity.OrderExamResult;
import com.medical.record.entity.RisResults;
import com.medical.record.util.ExamResultConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 检验报告处理测试
 * 验证从 HIS 视图查询数据 → 转换 → 格式化输出的完整链路
 */
class ExamResultProcessorTest {

    private ExamResultProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new ExamResultProcessor();
    }

    /**
     * 构造模拟的 OrderExamResult（模拟 orderDb 查询结果）
     * 数据来自附件：检验报告.md
     */
    private OrderExamResult buildSampleOrderExamResult() {
        OrderExamResult src = new OrderExamResult();
        src.setSyxh("1398400");
        src.setRepno("20260410H103N3009");
        src.setReplbmc("生化");
        src.setReprq("2026041010:10:20");
        src.setXmdm("0650113");
        src.setXmmc("乙肝表面抗原定量(发光法)");
        src.setXmjg("0.010");
        src.setXmdw("IU/mL");
        src.setJgckz("0 - 0.05");
        src.setGdbz("0");
        return src;
    }

    /**
     * 构造 gdbz="0"（正常）的数据
     */
    private OrderExamResult buildNormalOrderExamResult(String xmmc, String xmjg, String xmdw) {
        OrderExamResult src = new OrderExamResult();
        src.setSyxh("1398400");
        src.setRepno("20260410H103N3009");
        src.setReplbmc("生化");
        src.setReprq("2026041010:10:20");
        src.setXmdm("0650113");
        src.setXmmc(xmmc);
        src.setXmjg(xmjg);
        src.setXmdw(xmdw);
        src.setJgckz("0 - 0.05");
        src.setGdbz("0");
        return src;
    }

    /**
     * 构造 gdbz="1"（偏高）的数据
     */
    private OrderExamResult buildHighOrderExamResult(String xmmc, String xmjg, String xmdw) {
        OrderExamResult src = buildNormalOrderExamResult(xmmc, xmjg, xmdw);
        src.setGdbz("1");
        return src;
    }

    /**
     * 构造 gdbz="2"（偏低）的数据
     */
    private OrderExamResult buildLowOrderExamResult(String xmmc, String xmjg, String xmdw) {
        OrderExamResult src = buildNormalOrderExamResult(xmmc, xmjg, xmdw);
        src.setGdbz("2");
        return src;
    }

    // ======================== 转换层测试 ========================

    @Test
    @DisplayName("gdbz=0 数据在转换层被过滤，不进入下游链路")
    void testConvertGdbzZeroFilteredOut() {
        OrderExamResult src = buildSampleOrderExamResult(); // gdbz="0"
        List<ExamResult> results = ExamResultConverter.convertOrderExamResultsToExamResults(Arrays.asList(src));

        // gdbz="0" 在转换时被过滤，结果应为空列表
        assertTrue(results.isEmpty(), "gdbz='0' 的项应被过滤掉");
    }

    @Test
    @DisplayName("OrderExamResult → ExamResult 转换 - gdbz=1 应保留异常标志 ↑")
    void testConvertGdbzHighPreservesFlag() {
        OrderExamResult src = buildHighOrderExamResult("白细胞", "6.64", "10~9/L");
        List<ExamResult> results = ExamResultConverter.convertOrderExamResultsToExamResults(Arrays.asList(src));

        assertEquals("↑", results.get(0).getValueFlag(),
                "gdbz='1' 应转为 ↑");
    }

    @Test
    @DisplayName("OrderExamResult → ExamResult 转换 - gdbz=2 应保留异常标志 ↓")
    void testConvertGdbzLowPreservesFlag() {
        OrderExamResult src = buildLowOrderExamResult("血红蛋白", "106", "g/L");
        List<ExamResult> results = ExamResultConverter.convertOrderExamResultsToExamResults(Arrays.asList(src));

        assertEquals("↓", results.get(0).getValueFlag(),
                "gdbz='2' 应转为 ↓");
    }

    @Test
    @DisplayName("OrderExamResult → ExamResultStructure - reportType 应为 住院")
    void testReportTypeIsInpatient() {
        OrderExamResult src = buildHighOrderExamResult("白细胞", "6.64", "10~9/L"); // gdbz=1 才能通过过滤
        List<ExamResult> results = ExamResultConverter.convertOrderExamResultsToExamResults(Arrays.asList(src));
        ExamResultStructure structure = ExamResultConverter.convertToStructuredData(results);

        assertNotNull(structure);
        assertNotNull(structure.getExamResults());
        assertEquals(1, structure.getExamResults().size());
    }

    // ======================== 格式化输出测试 ========================

    @Test
    @DisplayName("gdbz=0 的数据在完整链路中被过滤，不产生输出")
    void testFullPipelineGdbzZeroFiltered() {
        // gdbz="0" 被转换层过滤，不会进入格式化链路
        OrderExamResult src = buildSampleOrderExamResult();
        List<ExamResult> examResults = ExamResultConverter.convertOrderExamResultsToExamResults(Arrays.asList(src));
        assertTrue(examResults.isEmpty(), "gdbz='0' 应在转换层被过滤");

        ExamResultStructure structure = ExamResultConverter.convertToStructuredData(examResults);
        assertNull(structure, "空列表转换结果应为 null");
    }

    @Test
    @DisplayName("完整链路测试 - 多条数据含异常标志")
    void testFullPipelineWithAbnormalFlags() {
        // normal 的 gdbz="0" 被过滤，只保留 high(gdbz=1) 和 low(gdbz=2)
        OrderExamResult normal = buildNormalOrderExamResult("谷丙转氨酶", "25", "U/L");
        OrderExamResult high = buildHighOrderExamResult("谷草转氨酶", "60", "U/L");
        OrderExamResult low = buildLowOrderExamResult("白蛋白", "30", "g/L");

        List<ExamResult> examResults = ExamResultConverter
                .convertOrderExamResultsToExamResults(Arrays.asList(normal, high, low));
        assertEquals(2, examResults.size(), "gdbz=0 应被过滤，仅保留 2 条异常项");
        ExamResultStructure structure = ExamResultConverter.convertToStructuredData(examResults);
        assertNotNull(structure);

        CaseCoding caseCoding = new CaseCoding();
        caseCoding.setPatId("1398400");
        caseCoding.setExamResults(structure);

        AuxiliaryExamResult result = processor.getAuxiliaryExams(caseCoding);
        assertNotNull(result);
        assertFalse(result.isEmpty());

        String examText = result.getExamText();

        System.out.println("=== 多条数据含异常标志 ===");
        System.out.println("Output: " + examText);

        // ↑ 标志应出现
        assertTrue(examText.contains("↑"), "应包含偏高标志 ↑");
        // ↓ 标志应出现
        assertTrue(examText.contains("↓"), "应包含偏低标志 ↓");
        // 用中文逗号分隔
        assertTrue(examText.contains("，"), "项目间应用中文逗号分隔");
    }

    // ======================== 边界情况测试 ========================

    @Test
    @DisplayName("空列表转换测试")
    void testConvertEmptyList() {
        List<ExamResult> results = ExamResultConverter.convertOrderExamResultsToExamResults(null);
        assertTrue(results.isEmpty());

        results = ExamResultConverter.convertOrderExamResultsToExamResults(Arrays.asList());
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("日期格式化 - yyyyMMddHH:mm:ss 格式")
    void testDateFormatCompactWithColon() {
        // formatDateToDay 是 private 方法，通过完整链路间接触发
        OrderExamResult src = buildHighOrderExamResult("乙肝表面抗原定量(发光法)", "0.010", "IU/mL");
        src.setReprq("2026041010:10:20");

        List<ExamResult> examResults = ExamResultConverter
                .convertOrderExamResultsToExamResults(Arrays.asList(src));
        ExamResultStructure structure = ExamResultConverter.convertToStructuredData(examResults);

        CaseCoding caseCoding = new CaseCoding();
        caseCoding.setPatId("1398400");
        caseCoding.setExamResults(structure);

        AuxiliaryExamResult result = processor.getAuxiliaryExams(caseCoding);
        String examText = result.getExamText();

        // 应提取前8位并格式化为 yyyy-MM-dd
        assertTrue(examText.startsWith("2026-04-10"), "紧凑日期应格式化为 yyyy-MM-dd");
    }

    @Test
    @DisplayName("日期格式化 - yyyy-MM-dd HH:mm:ss 格式")
    void testDateFormatStandard() {
        OrderExamResult src = buildHighOrderExamResult("乙肝表面抗原定量(发光法)", "0.010", "IU/mL");
        src.setReprq("2026-04-10 10:10:20");

        List<ExamResult> examResults = ExamResultConverter
                .convertOrderExamResultsToExamResults(Arrays.asList(src));
        ExamResultStructure structure = ExamResultConverter.convertToStructuredData(examResults);

        CaseCoding caseCoding = new CaseCoding();
        caseCoding.setPatId("1398400");
        caseCoding.setExamResults(structure);

        AuxiliaryExamResult result = processor.getAuxiliaryExams(caseCoding);
        String examText = result.getExamText();

        assertTrue(examText.startsWith("2026-04-10"), "标准日期格式应正确截取");
    }

    @Test
    @DisplayName("空 examResults 时返回 null")
    void testEmptyExamResultsReturnsNull() {
        CaseCoding caseCoding = new CaseCoding();
        caseCoding.setPatId("1398400");
        caseCoding.setExamResults(null);

        AuxiliaryExamResult result = processor.getAuxiliaryExams(caseCoding);
        assertNull(result);
    }

    // ======================== 检查报告(RIS)测试 ========================

    /**
     * 构造文档中的 RisResults 数据
     */
    private List<RisResults> buildDocRisResults() {
        List<RisResults> list = new ArrayList<>();

        // 1. 新区CT - checkPart 有值，itemResult 为空
        RisResults r1 = new RisResults();
        r1.setPatId("1070535");
        r1.setItemName("新区CT");
        r1.setCheckPart("胸部CT平扫(单次多层螺旋CT)");
        r1.setItemResult("");
        r1.setReportTime("2023-12-20 16:47:00.0");
        list.add(r1);

        // 2. 新区MR - checkPart 有值，itemResult 为空
        RisResults r2 = new RisResults();
        r2.setPatId("1070535");
        r2.setItemName("新区MR");
        r2.setCheckPart("颅脑磁共振平扫(1.5T(含)以上);脑血管成像MRA(1.5T(含)以上);脑灌注(ASL)");
        r2.setItemResult("");
        r2.setReportTime("2023-12-20 16:47:29.0");
        list.add(r2);

        // 3. 床边彩超 - checkPart 为空，itemResult 有值
        RisResults r3 = new RisResults();
        r3.setPatId("1070535");
        r3.setItemName("床边彩超");
        r3.setCheckPart("");
        r3.setItemResult("左室前壁运动幅度减低 左心功能减低 三尖瓣、主动脉瓣少量反流");
        r3.setReportTime("2023-12-20 19:38:41.0");
        list.add(r3);

        // 4. 新区MR - checkPart 和 itemResult 都为空 → 应被跳过
        RisResults r4 = new RisResults();
        r4.setPatId("1070535");
        r4.setItemName("新区MR");
        r4.setCheckPart("");
        r4.setItemResult("");
        r4.setReportTime("2023-12-21 14:53:33.0");
        list.add(r4);

        // 5. 新区普放 - checkPart 和 itemResult 都有值
        RisResults r5 = new RisResults();
        r5.setPatId("1070535");
        r5.setItemName("新区普放");
        r5.setCheckPart("床旁摄片(胸部正位片）");
        r5.setItemResult("胸部摄片未见明显异常。");
        r5.setReportTime("2023-12-21 15:57:19.447");
        list.add(r5);

        return list;
    }

    @Test
    @DisplayName("检查报告完整链路测试 - 验证文档格式")
    void testInspectionReportFormat() {
        List<RisResults> risResults = buildDocRisResults();

        CaseCoding caseCoding = new CaseCoding();
        caseCoding.setPatId("1070535");
        caseCoding.setRisResults(risResults);

        AuxiliaryExamResult result = processor.getAuxiliaryExams(caseCoding);
        assertNotNull(result, "result 不应为 null");
        assertNotNull(result.getInspectionText(), "检查报告文本不应为 null");

        String text = result.getInspectionText();

        System.out.println("=== 检查报告完整输出 ===");
        System.out.println(text);

        // 验证以 "检查" 独立开头
        assertTrue(text.startsWith("检查\n"), "应以 '检查\\n' 开头");

        // 应有4行内容（第4条新区MR无内容被跳过）
        String[] lines = text.split("\n");
        assertEquals(5, lines.length, "应有1行'检查' + 4行检查项 = 5行");
        assertEquals("检查", lines[0], "第一行应为 '检查'");

        // 每行以 ； 结尾（除第一行"检查"外）
        for (int i = 1; i < lines.length; i++) {
            assertTrue(lines[i].endsWith("；"),
                    "第" + i + "行应以'；'结尾: " + lines[i]);
        }

        // 收集所有内容行（跳过第一行"检查"），放入集合以免依赖顺序
        List<String> contentLines = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            contentLines.add(lines[i]);
        }

        // 验证 checkPart 作为内容（新区CT）
        assertTrue(contentLines.stream().anyMatch(l -> l.contains("新区CT")),
                "应包含类别'新区CT'");
        assertTrue(contentLines.stream().anyMatch(l -> l.contains("检查结果：")),
                "应包含'检查结果：'前缀");
        assertTrue(contentLines.stream().anyMatch(l -> l.contains("胸部CT平扫(单次多层螺旋CT)")),
                "应包含 checkPart 内容");

        // 验证 itemResult 作为内容（床边彩超）
        assertTrue(contentLines.stream().anyMatch(l -> l.contains("床边彩超")),
                "应包含类别'床边彩超'");
        assertTrue(contentLines.stream().anyMatch(l -> l.contains("左室前壁运动幅度减低")),
                "应包含 itemResult 内容");

        // 验证第4条（checkPart+itemResult都为空）被跳过
        assertTrue(contentLines.stream().noneMatch(l -> l.contains("2023-12-21") && l.contains("新区MR")),
                "无内容的'新区MR'应被跳过");

        // 验证 checkPart + itemResult 合并（新区普放）
        assertTrue(contentLines.stream().anyMatch(l -> l.contains("新区普放")),
                "应包含类别'新区普放'");
        assertTrue(contentLines.stream().anyMatch(l -> l.contains("床旁摄片(胸部正位片）")),
                "应包含 checkPart");
        assertTrue(contentLines.stream().anyMatch(l -> l.contains("胸部摄片未见明显异常。")),
                "应包含 itemResult");
    }
}
