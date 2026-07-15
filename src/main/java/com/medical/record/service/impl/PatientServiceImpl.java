package com.medical.record.service.impl;

import com.medical.record.common.PageResult;
import com.medical.record.config.PatientDataSourceConfig;
import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.SearchPatientPageRequest;
import com.medical.record.service.IPatientService;
import com.medical.record.service.source.PatientDataSourceStrategy;
import com.medical.record.service.source.PatientDataSourceStrategyManager;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 患者信息服务实现类
 * 应用策略模式：委托数据访问操作给具体的数据源策略实现
 *
 * 设计说明：
 * 1. 策略模式：将数据访问逻辑封装在不同的策略类中，支持灵活切换数据源
 * 2. 享元模式：使用缓存存储已查询的患者信息，减少重复查询
 * 3. 模板方法模式：定义统一的查询流程，具体查询由策略类实现
 * 4. 配置化：从yml配置文件读取默认数据源类型，支持多环境配置
 */
@Service
public class PatientServiceImpl implements IPatientService {

    private static final Logger logger = LoggerFactory.getLogger(PatientServiceImpl.class);

    /**
     * 错误消息：数据源策略未找到
     */
    private static final String ERROR_STRATEGY_NOT_FOUND = "未找到数据源策略: {}";

    /**
     * 错误消息：IO异常
     */
    private static final String ERROR_IO_EXCEPTION = "{}时发生IO异常";

    /**
     * 错误消息：通用异常
     */
    private static final String ERROR_GENERAL_EXCEPTION = "{}时发生异常";

    /**
     * 信息消息：配置加载
     */
    private static final String INFO_CONFIG_LOADED = "从配置文件加载患者数据源类型: {}";

    private final PatientDataSourceStrategyManager strategyManager;

    private final PatientDataSourceConfig patientDataSourceConfig;

    private final Map<String, CaseCoding> patientCache;

    private String currentSource;

    @Autowired
    public PatientServiceImpl(PatientDataSourceStrategyManager strategyManager,
                             PatientDataSourceConfig patientDataSourceConfig) {
        this.strategyManager = strategyManager;
        this.patientDataSourceConfig = patientDataSourceConfig;
        this.patientCache = new ConcurrentHashMap<>();
        // 从配置文件读取默认数据源类型
        this.currentSource = this.patientDataSourceConfig.getDataSource();
        logger.info(INFO_CONFIG_LOADED, currentSource);
    }

    @Override
    public CaseCoding getPatientBySyxh(String syxh) {
        logger.info("根据首页序号获取患者信息，syxh: {}", syxh);
        validateSyxh(syxh);

        // 1. 缓存查询：优先从缓存获取
        // CaseCoding cachedPatient = patientCache.get(syxh);
        // if (cachedPatient != null) {
        //     logger.debug("从缓存获取患者信息，syxh: {}", syxh);
        //     return cachedPatient;
        // }

        // 2. 执行查询并缓存结果
        return executeWithStrategy(
                strategy -> {
                    try {
                        return strategy.getPatientBySyxh(syxh);
                    } catch (IOException e) {
                        throw new DataAccessException("获取患者信息失败", e);
                    }
                },
                result -> {
                    if (result != null) {
                        cachePatient(result);
                    }
                },
                "获取患者信息"
        );
    }

    @Override
    public List<CaseCoding> searchPatientsByParams(Map<String, String> params) {
        logger.info("多条件搜索患者，参数: {}", params);
        validateParams(params);

        return executeWithStrategy(
                strategy -> {
                    try {
                        return strategy.searchPatientsByParams(params);
                    } catch (IOException e) {
                        throw new DataAccessException("搜索患者失败", e);
                    }
                },
                result -> {
                    if (result != null ) {
                        result.forEach(this::cachePatient);
                    }
                },
                "多条件搜索患者"
        );
    }

    @Override
    public CaseCoding searchPatients(String keyword) {
        logger.info("搜索患者，关键字: {}", keyword);
        validateKeyword(keyword);

        return executeWithStrategy(
                strategy -> {
                    try {
                        return strategy.searchPatients(keyword);
                    } catch (IOException e) {
                        throw new DataAccessException("搜索患者失败", e);
                    }
                },
                result -> {
                    if (result != null && result.getPatId() != null) {
                        cachePatient(result);
                    }
                },
                "关键字搜索患者"
        );
    }

    @Override
    public CaseCoding getAllPatients() {
        logger.info("获取所有患者");

        return executeWithStrategyAndDefault(
                strategy -> {
                    try {
                        return strategy.getAllPatients();
                    } catch (IOException e) {
                        throw new DataAccessException("获取所有患者失败", e);
                    }
                },
                () -> null,
                "获取所有患者"
        );
    }

    @Override
    public List<CaseCoding> getAllPatientsList() {
        logger.info("获取所有患者列表");

        return executeWithStrategyAndDefault(
                strategy -> {
                    try {
                        return strategy.getAllPatientsList();
                    } catch (IOException e) {
                        throw new DataAccessException("获取所有患者列表失败", e);
                    }
                },
                List::of,
                "获取所有患者列表"
        );
    }

    @Override
    public PageResult<CaseCoding> searchPatientsByParamsPageable(SearchPatientPageRequest request) {
        logger.info("分页搜索患者，请求: {}", request);
        
        if (request == null || request.getParams() == null) {
            logger.warn("分页搜索参数为空");
            return PageResult.empty(1, 20);
        }

        int pageNum = request.getValidPageNum();
        int pageSize = request.getValidPageSize();

        // 1. 直接调用带分页参数的搜索方法
        List<CaseCoding> pageData = executeWithStrategy(
                strategy -> {
                    try {
                        // 调用带分页参数的方法
                        return strategy.searchPatientsByParams(request.getParams(), pageNum, pageSize);
                    } catch (IOException e) {
                        throw new DataAccessException("搜索患者失败", e);
                    }
                },
                result -> {
                    if (result != null) {
                        result.forEach(this::cachePatient);
                    }
                },
                "分页搜索患者"
        );
        
        if (pageData == null || pageData.isEmpty()) {
            logger.info("未找到符合条件的患者记录");
            return PageResult.empty(pageNum, pageSize);
        }

        // 2. 单独查询总数
        int total = executeWithStrategy(
                strategy -> {
                    try {
                        return strategy.countPatientsByParams(request.getParams());
                    } catch (IOException e) {
                        throw new DataAccessException("统计患者总数失败", e);
                    }
                },
                null,
                "统计患者总数"
        );

        logger.info("分页搜索完成，总记录数: {}，当前页: {}，页大小: {}，返回记录数: {}", 
                total, pageNum, pageSize, pageData.size());
        
        return PageResult.of(pageNum, pageSize, total, pageData);
    }

    @Override
    public String getQuerySource() {
        return currentSource;
    }

    @Override
    public void setQuerySource(String source) {
        logger.info("切换数据源: {} -> {}", currentSource, source);

        if (!strategyManager.hasStrategy(source)) {
            logger.warn("数据源策略不存在: {}，切换失败", source);
            return;
        }

        this.currentSource = source;
        clearCache();
        logger.info("数据源切换成功: {}", source);
    }

    /**
     * 获取患者缓存
     *
     * @return 患者缓存Map
     */
    public Map<String, CaseCoding> getPatientCache() {
        return patientCache;
    }

    /**
     * 使用数据源策略执行操作的模板方法
     * 统一处理策略获取、异常处理和资源管理
     *
     * @param <T>           返回类型
     * @param operation     具体的数据访问操作
     * @param postProcessor 结果后处理器（可为null）
     * @param operationName 操作名称（用于日志）
     * @return 操作结果
     */
    private <T> T executeWithStrategy(
            Function<PatientDataSourceStrategy, T> operation,
            java.util.function.Consumer<T> postProcessor,
            String operationName) {

        PatientDataSourceStrategy strategy = strategyManager.getStrategy(currentSource);
        if (strategy == null) {
            logger.error(ERROR_STRATEGY_NOT_FOUND, currentSource);
            return null;
        }

        try {
            T result = operation.apply(strategy);

            if (postProcessor != null) {
                postProcessor.accept(result);
            }

            return result;

        } catch (DataAccessException e) {
            logger.error(ERROR_IO_EXCEPTION, operationName, e);
            return null;
        } catch (Exception e) {
            logger.error(ERROR_GENERAL_EXCEPTION, operationName, e);
            return null;
        }
    }

    /**
     * 使用数据源策略执行操作的模板方法（带默认值）
     *
     * @param <T>            返回类型
     * @param operation      具体的数据访问操作
     * @param defaultValue   异常时的默认值提供者
     * @param operationName  操作名称（用于日志）
     * @return 操作结果
     */
    private <T> T executeWithStrategyAndDefault(
            Function<PatientDataSourceStrategy, T> operation,
            Supplier<T> defaultValue,
            String operationName) {

        PatientDataSourceStrategy strategy = strategyManager.getStrategy(currentSource);
        if (strategy == null) {
            logger.error(ERROR_STRATEGY_NOT_FOUND, currentSource);
            return defaultValue.get();
        }

        try {
            return operation.apply(strategy);
        } catch (DataAccessException e) {
            logger.error(ERROR_IO_EXCEPTION, operationName, e);
            return defaultValue.get();
        } catch (Exception e) {
            logger.error(ERROR_GENERAL_EXCEPTION, operationName, e);
            return defaultValue.get();
        }
    }

    /**
     * 验证首页序号参数
     *
     * @param syxh 首页序号
     * @throws IllegalArgumentException 如果参数无效
     */
    private void validateSyxh(String syxh) {
        if (StringUtils.isBlank(syxh)) {
            throw new IllegalArgumentException("首页序号不能为空");
        }
    }

    /**
     * 验证搜索参数
     *
     * @param params 搜索参数
     * @throws IllegalArgumentException 如果参数无效
     */
    private void validateParams(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            throw new IllegalArgumentException("搜索参数不能为空");
        }
    }

    /**
     * 验证关键字
     *
     * @param keyword 搜索关键字
     * @throws IllegalArgumentException 如果参数无效
     */
    private void validateKeyword(String keyword) {
        if (StringUtils.isBlank(keyword)) {
            throw new IllegalArgumentException("搜索关键字不能为空");
        }
    }

    /**
     * 缓存患者信息
     *
     * @param patient 患者信息
     */
    private void cachePatient(CaseCoding patient) {
        if (patient != null && patient.getPatId() != null) {
            patientCache.put(patient.getPatId(), patient);
            logger.debug("患者信息已缓存，patId: {}", patient.getPatId());
        }
    }

    /**
     * 清空缓存
     */
    private void clearCache() {
        patientCache.clear();
        logger.info("患者缓存已清空");
    }

    /**
     * 数据访问异常
     * 用于包装IOException为运行时异常，简化异常处理
     */
    private static class DataAccessException extends RuntimeException {
        DataAccessException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
