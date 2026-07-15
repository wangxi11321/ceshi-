package com.medical.record.service.source;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据源策略管理器
 * 负责管理多个数据源策略，支持运行时切换数据源
 * 应用单例模式与策略模式结合
 */
@Component
public class PatientDataSourceStrategyManager {

    private static final Logger logger = LoggerFactory.getLogger(PatientDataSourceStrategyManager.class);

    private final Map<String, PatientDataSourceStrategy> strategyMap = new ConcurrentHashMap<>();

    private PatientDataSourceStrategy defaultStrategy;

    @Autowired
    @Qualifier("jsonDataSource")
    private PatientDataSourceStrategy jsonDataSource;

    @Autowired
    @Qualifier("databaseDataSource")
    private PatientDataSourceStrategy databaseDataSource;

    @PostConstruct
    public void init() {
        // 注册所有数据源策略
        if (jsonDataSource != null) {
            strategyMap.put(jsonDataSource.getSourceType(), jsonDataSource);
            logger.info("注册JSON数据源策略");
        }

        if (databaseDataSource != null) {
            strategyMap.put(databaseDataSource.getSourceType(), databaseDataSource);
            logger.info("注册数据库数据源策略");
        }

        // 设置默认数据源
        this.defaultStrategy = jsonDataSource != null ? jsonDataSource : databaseDataSource;
        if (this.defaultStrategy != null) {
            logger.info("默认数据源设置为: {}", this.defaultStrategy.getSourceType());
        }
    }

    /**
     * 获取指定类型的数据源策略
     * @param sourceType 数据源类型
     * @return 数据源策略
     */
    public PatientDataSourceStrategy getStrategy(String sourceType) {
        PatientDataSourceStrategy strategy = strategyMap.get(sourceType);
        if (strategy == null) {
            logger.warn("未找到数据源策略: {}，使用默认策略", sourceType);
            return defaultStrategy;
        }
        return strategy;
    }

    /**
     * 获取当前默认数据源策略
     * @return 当前默认数据源策略
     */
    public PatientDataSourceStrategy getDefaultStrategy() {
        return defaultStrategy;
    }

    /**
     * 检查指定数据源策略是否存在
     * @param sourceType 数据源类型
     * @return 是否存在
     */
    public boolean hasStrategy(String sourceType) {
        return strategyMap.containsKey(sourceType);
    }

    /**
     * 获取所有已注册的数据源类型
     * @return 数据源类型列表
     */
    public java.util.List<String> getAvailableSources() {
        return new java.util.ArrayList<>(strategyMap.keySet());
    }
}