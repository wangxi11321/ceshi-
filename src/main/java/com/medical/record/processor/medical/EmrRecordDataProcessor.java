package com.medical.record.processor.medical;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.EmrRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 电子病历记录数据处理器
 * 负责处理电子病历记录，包括入院记录、出院记录、死亡记录和手术记录
 * 使用策略模式处理不同类型的记录，避免大量if-else判断
 */
@Component
public class EmrRecordDataProcessor extends AbstractDataProcessor {

    private static final Logger logger = LoggerFactory.getLogger(EmrRecordDataProcessor.class);

    /**
     * 处理器优先级
     */
    private static final int PROCESSOR_PRIORITY = 3;

    /**
     * 处理器名称
     */
    private static final String PROCESSOR_NAME = "EmrRecordDataProcessor";

    /**
     * 处理器描述
     */
    private static final String PROCESSOR_DESCRIPTION = "处理器负责处理电子病历记录，包括入院、出院、死亡和手术记录的分类和过滤";

    /**
     * 日志消息：未找到匹配策略
     */
    private static final String LOG_NO_MATCHING_STRATEGY = "未找到匹配的策略，跳过记录: {}";

    /**
     * 日志消息：记录被过滤
     */
    private static final String LOG_RECORD_FILTERED = "记录被过滤: {} - {}";

    /**
     * 日志消息：处理成功
     */
    private static final String LOG_PROCESS_SUCCESS = "成功处理{}记录: {}";

    /**
     * 日志消息：处理失败
     */
    private static final String LOG_PROCESS_FAILED = "处理{}记录失败: {}";

    /**
     * 日志消息：数据处理失败
     */
    private static final String LOG_DATA_PROCESS_FAILED = "电子病历数据处理失败: {}";

    private final EmrRecordStrategyFactory strategyFactory;

    @Autowired
    public EmrRecordDataProcessor(EmrRecordStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    @Override
    public int getPriority() {
        return PROCESSOR_PRIORITY;
    }

    @Override
    public String getProcessorName() {
        return PROCESSOR_NAME;
    }

    @Override
    public String getDescription() {
        return PROCESSOR_DESCRIPTION;
    }

    @Override
    public ProcessorType getDictionaryKey() {
        return ProcessorType.EMR_RECORD;
    }

    @Override
    @SuppressWarnings("unchecked")
    protected boolean process(CaseCoding caseItem, Map<String, ?> dataMap) {
        try {
            Map<String, List<EmrRecord>> emrRecordDict = (Map<String, List<EmrRecord>>) dataMap;
            processEmrRecords(caseItem, emrRecordDict);
            return true;
        } catch (Exception e) {
            logger.error(LOG_DATA_PROCESS_FAILED, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理电子病历记录数据
     * 使用策略模式处理不同类型的记录
     * 
     * @param caseItem 病例对象
     * @param emrRecordDict 电子病历记录字典
     */
    public void processEmrRecords(CaseCoding caseItem, Map<String, List<EmrRecord>> emrRecordDict) {
        List<EmrRecord> patientRecords = emrRecordDict.get(caseItem.getPatId());
        if (patientRecords == null || patientRecords.isEmpty()) {
            return;
        }

        // 获取所有策略
        List<EmrRecordProcessorStrategy> strategies = strategyFactory.getAllStrategies();

        // 遍历每条记录，使用匹配的策略处理
        for (EmrRecord record : patientRecords) {
            processSingleEmrRecord(caseItem, record, strategies);
        }
    }

    /**
     * 处理单个电子病历记录
     * 使用策略模式，避免大量的if-else判断
     * 
     * @param caseItem 病例对象
     * @param record 电子病历记录
     * @param strategies 所有处理策略
     */
    private void processSingleEmrRecord(CaseCoding caseItem, EmrRecord record, 
                                       List<EmrRecordProcessorStrategy> strategies) {
        // 查找匹配的策略
        EmrRecordProcessorStrategy matchedStrategy = findMatchingStrategy(strategies, record);

        if (matchedStrategy == null) {
            logger.debug(LOG_NO_MATCHING_STRATEGY, record.getMbkmc());
            return;
        }

        // 判断是否应该过滤
        if (matchedStrategy.shouldFilter(record)) {
            logger.debug(LOG_RECORD_FILTERED, matchedStrategy.getRecordTypeName(), record.getWjjgmc());
            return;
        }

        // 将记录添加到病例对象中
        addRecordToCaseItem(caseItem, record, matchedStrategy);
    }

    /**
     * 查找匹配的策略
     * 
     * @param strategies 策略列表
     * @param record 病历记录
     * @return 匹配的策略，如果没有则返回null
     */
    private EmrRecordProcessorStrategy findMatchingStrategy(
            List<EmrRecordProcessorStrategy> strategies, 
            EmrRecord record) {
        return strategies.stream()
                .filter(strategy -> strategy.matches(record))
                .findFirst()
                .orElse(null);
    }

    /**
     * 将记录添加到病例对象
     * 
     * @param caseItem 病例对象
     * @param record 病历记录
     * @param strategy 处理策略
     */
    private void addRecordToCaseItem(CaseCoding caseItem, EmrRecord record, 
                                     EmrRecordProcessorStrategy strategy) {
        try {
            strategy.addToCaseItem(caseItem, record);
            logger.debug(LOG_PROCESS_SUCCESS, strategy.getRecordTypeName(), record.getWjjgmc());
        } catch (Exception e) {
            logger.error(LOG_PROCESS_FAILED, strategy.getRecordTypeName(), record.getWjjgmc(), e);
        }
    }
}
