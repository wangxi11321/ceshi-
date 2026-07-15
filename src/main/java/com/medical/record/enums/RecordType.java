package com.medical.record.enums;

import java.util.Arrays;
import java.util.List;

/**
 * 记录类型枚举
 * 定义所有医疗记录类型及其配置信息
 */
public enum RecordType {

    IN_HOSPITAL("in-record", "入院记录", false, Arrays.asList("文档内容", " ", "日期", "医师签名：")),
    OUT_HOSPITAL("out-record", "出院记录", false, Arrays.asList("文档内容", "上级医师签名：", "上级医师签名", "医师签名：", "医师签名", "记录日期：", "记录日期", "温馨提示")),
    OPERATION("operation-record", "手术记录", false, Arrays.asList("文档内容", "手术者", "助手", "麻醉者", "医师签名")),
    TRANSFER_IN("transfer-in-record", "转入记录", true, Arrays.asList("文档内容")),
    TRANSFER_OUT("transfer-out-record", "转出记录", true, Arrays.asList("文档内容")),
    INVASIVE_PROCEDURE("invasive-procedure-record", "有创操作记录", true, Arrays.asList("文档内容")),
    CONSULTATION_APPLICATION("consultation-application-record", "会诊申请单", true, Arrays.asList("目前诊断")),
    CHIEF_WARD_ROUND("chief-ward-round-record", "主任医师查房记录", true, Arrays.asList("诊疗计划")),
    ASSOCIATE_CHIEF_WARD_ROUND("associate-chief-ward-round-record", "副主任医师查房记录", true, Arrays.asList("诊疗计划")),
    CESAREAN_SECTION("cesarean-section-record", "剖宫产记录单", true, Arrays.asList("手术名称：", "术后诊断：")),
    VAGINAL_DELIVERY("vaginal-delivery-record", "阴道分娩记录单", true, Arrays.asList("产后诊断：")),
    DAY_SURGERY_24H("day-surgery-24h-record", "日间手术24小时入出院记录", false, Arrays.asList( "医师签名：", "文档内容")),
    DEATH_WITHIN_24H("death-within-24h-record", "24小时内入院死亡记录", false, Arrays.asList("医师签名：", "文档内容", "上级医师签名：")),
    CRITICAL_VALUE("critical-value-record", "危急值记录", true, Arrays.asList("文档内容")),
    RESCUE_RECORD("rescue-record", "抢救记录", true, Arrays.asList("文档内容")),
    BLOOD_TRANSFUSION("blood-transfusion-record", "输血记录", true, Arrays.asList("文档内容"));

    private final String configKey;
    private final String displayName;
    private final boolean reverseFilter;
    private List<String> defaultFilters;

    RecordType(String configKey, String displayName, boolean reverseFilter, List<String> defaultFilters) {
        this.configKey = configKey;
        this.displayName = displayName;
        this.reverseFilter = reverseFilter;
        this.defaultFilters = defaultFilters;
    }

    public String getConfigKey() {
        return configKey;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isReverseFilter() {
        return reverseFilter;
    }

    public List<String> getDefaultFilters() {
        return defaultFilters;
    }

    public String getFullConfigKey() {
        return "medical.record.filters." + configKey;
    }
}
