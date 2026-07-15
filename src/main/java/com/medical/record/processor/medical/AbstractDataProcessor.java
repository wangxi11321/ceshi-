package com.medical.record.processor.medical;

import com.medical.record.dto.CaseCoding;

import java.util.Map;

/**
 * 数据处理器抽象基类
 * 所有具体处理器都应继承此类
 * 
 * 设计特点：
 * 1. 定义处理器的基本接口
 * 2. 支持优先级设置
 * 3. 每个处理器独立处理，不依赖其他处理器
 * 4. 由工厂类统一管理和调度
 */
public abstract class AbstractDataProcessor implements DataProcessor {

    /**
     * 获取处理器优先级
     * 优先级越小，执行顺序越靠前
     * 
     * @return 优先级值
     */
    public abstract int getPriority();

    /**
     * 获取处理器名称
     * 
     * @return 处理器名称
     */
    public abstract String getProcessorName();

    /**
     * 获取处理器描述
     * 
     * @return 处理器描述
     */
    public abstract String getDescription();

    /**
     * 获取数据字典键
     * 用于从上下文中获取对应的数据字典
     * 
     * @return 数据字典键（ProcessorType枚举）
     */
    public abstract ProcessorType getDictionaryKey();

    /**
     * 处理数据的核心方法（由子类实现）
     * 
     * @param caseItem 病例对象
     * @param dataMap 数据字典
     * @return 是否处理成功
     */
    protected abstract boolean process(CaseCoding caseItem, Map<String, ?> dataMap);

    /**
     * 处理数据
     * 
     * @param caseItem 病例对象
     * @param dataMap 数据字典
     */
    public void processItem(CaseCoding caseItem, Map<String, ?> dataMap) {
        process(caseItem, dataMap);
    }

    /**
     * 清理资源（由子类按需实现）
     */
    public void cleanup() {
        // 默认实现为空，子类可以覆盖
    }
}
