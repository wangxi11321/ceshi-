package com.medical.record.processor.medical;

import com.medical.record.dto.CaseCoding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医疗数据处理器工厂（基于优先级+循环处理）
 * 使用反射自动加载所有处理器，按优先级排序后循环处理
 * 
 * 设计特点：
 * 1. 自动扫描并加载所有AbstractDataProcessor子类
 * 2. 按优先级自动排序
 * 3. 循环处理所有处理器，无需手动设置责任链
 * 4. 支持统一上下文和数据字典两种处理方式
 */
@Component
public class MedicalDataProcessorFactory {

    private static final Logger logger = LoggerFactory.getLogger(MedicalDataProcessorFactory.class);

    private final List<AbstractDataProcessor> sortedProcessors;

    @Autowired
    public MedicalDataProcessorFactory(ApplicationContext applicationContext) {
        // 使用反射获取所有AbstractDataProcessor的子类
        Map<String, AbstractDataProcessor> processorBeans = applicationContext.getBeansOfType(AbstractDataProcessor.class);
        
        // 按优先级排序
        this.sortedProcessors = processorBeans.values().stream()
                .sorted(Comparator.comparingInt(AbstractDataProcessor::getPriority))
                .collect(Collectors.toList());
        
        logger.info("已加载处理器数量: {}", sortedProcessors.size());
        for (AbstractDataProcessor processor : sortedProcessors) {
            logger.info("  - {} (优先级: {})", processor.getProcessorName(), processor.getPriority());
        }
    }

    /**
     * 获取所有已排序的处理器
     * 
     * @return 按优先级排序的处理器列表
     */
    public List<AbstractDataProcessor> getSortedProcessors() {
        return Collections.unmodifiableList(sortedProcessors);
    }

    /**
     * 循环执行所有处理器（使用统一上下文）
     * 
     * @param caseItem 病例对象
     * @param context 处理器上下文
     */
    public void executeAllProcessors(CaseCoding caseItem, ProcessorContext context) {
        for (AbstractDataProcessor processor : sortedProcessors) {
            ProcessorType processorType = processor.getDictionaryKey();
            Map<String, ?> dictionary = context.get(processorType, Map.class);
            
            boolean success = processor.process(caseItem, dictionary);
            if (!success) {
                logger.error("处理器 {} 执行失败", processor.getProcessorName());
            }
        }
    }

}
