package com.medical.record.processor.medical;

/**
 * 数据处理器基础接口
 * 定义了所有医疗数据处理器必须实现的基本方法
 */
public interface DataProcessor {

    /**
     * 获取处理器名称
     * 
     * @return 处理器名称
     */
    String getProcessorName();

    /**
     * 获取处理器版本
     * 
     * @return 版本号
     */
    default String getVersion() {
        return "1.0.0";
    }

    /**
     * 获取处理器描述
     * 
     * @return 描述信息
     */
    default String getDescription() {
        return "Medical data processor";
    }

    /**
     * 初始化处理器
     */
    default void initialize() {
        // 默认空实现
    }

    /**
     * 清理处理器资源
     */
    default void cleanup() {
        // 默认空实现
    }
}