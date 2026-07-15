package com.medical.record.processor.medical;

/**
 * 处理器类型枚举
 * 定义所有支持的处理器类型，提供更好的类型安全和代码可读性
 */
public enum ProcessorType {
    DIAGNOSIS("diagnosis", "诊断数据处理器"),
    PROCEDURE("procedure", "手术数据处理器"),
    EMR_RECORD("emrRecord", "电子病历数据处理器"),
    MEDICAL_ORDER("medicalOrder", "医嘱数据处理器"),
    RIS_RESULT("risResult", "检查结果数据处理器"),
    PATHOLOGY_RESULT("pathologyResult", "病理结果数据处理器"),
    EXAM_RESULT("examResult", "检验结果数据处理器"),
    UNCATEGORIZED_SURGERIES("uncategorizedSurgeries", "未分类手术数据处理器"),
    ECG_RESULT("ecgResult", "心电图结果数据处理器"),
    UNREGISTERED_PROCEDURE("unregisteredProcedure", "未登记手术数据处理器");

    private final String key;
    private final String description;

    ProcessorType(String key, String description) {
        this.key = key;
        this.description = description;
    }

    public String getKey() {
        return key;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据key查找对应的枚举值
     * @param key 处理器key
     * @return 对应的ProcessorType枚举
     * @throws IllegalArgumentException 如果key不存在
     */
    public static ProcessorType fromKey(String key) {
        for (ProcessorType type : values()) {
            if (type.key.equals(key)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的处理器类型key: " + key);
    }

    @Override
    public String toString() {
        return description;
    }
}
