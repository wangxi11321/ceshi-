package com.medical.record.processor.medical;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 电子病历记录处理器策略工厂
 * 负责管理和提供所有记录处理策略
 */
@Component
public class EmrRecordStrategyFactory {

    private static final Logger logger = LoggerFactory.getLogger(EmrRecordStrategyFactory.class);
    
    private final List<EmrRecordProcessorStrategy> strategies;

    public EmrRecordStrategyFactory(List<EmrRecordProcessorStrategy> strategies) {
        this.strategies = strategies;
        logger.info("已加载{}个电子病历记录处理策略", strategies.size());
        strategies.forEach(strategy -> 
            logger.info("  - {}", strategy.getRecordTypeName())
        );
    }

    /**
     * 获取所有策略
     * 
     * @return 策略列表
     */
    public List<EmrRecordProcessorStrategy> getAllStrategies() {
        return List.copyOf(strategies);
    }

    /**
     * 根据记录类型获取匹配的策略
     * 
     * @param record 电子病历记录
     * @return 匹配的策略，如果没有匹配则返回null
     */
    public EmrRecordProcessorStrategy findStrategy(com.medical.record.entity.EmrRecord record) {
        return strategies.stream()
                .filter(strategy -> strategy.matches(record))
                .findFirst()
                .orElse(null);
    }
}
