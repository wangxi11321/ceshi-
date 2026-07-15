package com.medical.record.filter;

import com.medical.record.enums.RecordType;
import com.medical.record.filter.impl.DefaultRecordFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 记录过滤器工厂
 * 统一管理所有记录类型的过滤器实例
 */
@Component
public class RecordFilterFactory {

    private static final Logger logger = LoggerFactory.getLogger(RecordFilterFactory.class);

    private final Map<RecordType, RecordFilter> filterMap;

    public RecordFilterFactory(
            @Value("${medical.record.filters.in-record:文档内容, , 日期, 医师签名：}") String inRecordConfig,
            @Value("${medical.record.filters.out-record:文档内容, 上级医师签名：, 上级医师签名, 医师签名：, 医师签名, 记录日期：, 记录日期, 温馨提示}") String outRecordConfig,
            @Value("${medical.record.filters.operation-record:文档内容, 手术者, 助手, 麻醉者, 医师签名}") String operationRecordConfig,
            @Value("${medical.record.filters.transfer-in-record:文档内容}") String transferInRecordConfig,
            @Value("${medical.record.filters.transfer-out-record:文档内容}") String transferOutRecordConfig,
            @Value("${medical.record.filters.invasive-procedure-record:操作名称, 操作经过}") String invasiveProcedureRecordConfig,
            @Value("${medical.record.filters.consultation-application-record:目前诊断}") String consultationApplicationRecordConfig,
            @Value("${medical.record.filters.chief-ward-round-record:文档内容}") String chiefWardRoundRecordConfig,
            @Value("${medical.record.filters.associate-chief-ward-round-record:文档内容}") String associateChiefWardRoundRecordConfig,
            @Value("${medical.record.filters.cesarean-section-record:手术名称：,术前病程, 术后诊断：}") String cesareanSectionRecordConfig,
            @Value("${medical.record.filters.vaginal-delivery-record:产后诊断：}") String vaginalDeliveryRecordConfig,
            @Value("${medical.record.filters.day-surgery-24h-record:文档内容, 医师签名：, 文档内容}") String daySurgery24hRecordConfig,
            @Value("${medical.record.filters.death-within-24h-record:医师签名：, 文档内容, 上级医师签名：}") String deathWithin24hRecordConfig,
            @Value("${medical.record.filters.critical-value-record:文档内容}") String criticalValueRecordConfig,
            @Value("${medical.record.filters.rescue-record:抢救措施：, 病情变化情况：, 注意事项：}") String rescueRecordConfig,
            @Value("${medical.record.filters.blood-transfusion-record:文档内容}") String bloodTransfusionRecordConfig) {

        this.filterMap = new EnumMap<>(RecordType.class);

        initFilter(RecordType.IN_HOSPITAL, inRecordConfig);
        initFilter(RecordType.OUT_HOSPITAL, outRecordConfig);
        initFilter(RecordType.OPERATION, operationRecordConfig);
        initFilter(RecordType.TRANSFER_IN, transferInRecordConfig);
        initFilter(RecordType.TRANSFER_OUT, transferOutRecordConfig);
        initFilter(RecordType.INVASIVE_PROCEDURE, invasiveProcedureRecordConfig);
        initFilter(RecordType.CONSULTATION_APPLICATION, consultationApplicationRecordConfig);
        initFilter(RecordType.CHIEF_WARD_ROUND, chiefWardRoundRecordConfig);
        initFilter(RecordType.ASSOCIATE_CHIEF_WARD_ROUND, associateChiefWardRoundRecordConfig);
        initFilter(RecordType.CESAREAN_SECTION, cesareanSectionRecordConfig);
        initFilter(RecordType.VAGINAL_DELIVERY, vaginalDeliveryRecordConfig);
        initFilter(RecordType.DAY_SURGERY_24H, daySurgery24hRecordConfig);
        initFilter(RecordType.DEATH_WITHIN_24H, deathWithin24hRecordConfig);
        initFilter(RecordType.CRITICAL_VALUE, criticalValueRecordConfig);
        initFilter(RecordType.RESCUE_RECORD, rescueRecordConfig);
        initFilter(RecordType.BLOOD_TRANSFUSION, bloodTransfusionRecordConfig);

        logInitializedFilters();
    }

    private void initFilter(RecordType recordType, String config) {
        RecordFilter filter = new DefaultRecordFilter(recordType, config);
        filterMap.put(recordType, filter);
        logger.debug("初始化过滤器: {}, 过滤条件: {}", recordType.getDisplayName(), filter.getFilters());
    }

    private void logInitializedFilters() {
        logger.info("记录过滤器初始化完成，共{}个过滤器", filterMap.size());
        filterMap.forEach((type, filter) ->
            logger.info("  - {} ({}个过滤条件)", type.getDisplayName(), filter.getFilters().size())
        );
    }

    /**
     * 根据记录类型获取过滤器
     * @param recordType 记录类型
     * @return 过滤器实例
     */
    public RecordFilter getFilter(RecordType recordType) {
        RecordFilter filter = filterMap.get(recordType);
        if (filter == null) {
            logger.warn("未找到记录类型 {} 的过滤器，返回默认过滤器", recordType.getDisplayName());
            return new DefaultRecordFilter(recordType);
        }
        return filter;
    }

    /**
     * 获取所有过滤器
     * @return 过滤器Map
     */
    public Map<RecordType, RecordFilter> getAllFilters() {
        return new EnumMap<>(filterMap);
    }

    /**
     * 判断记录是否应该被过滤
     * @param recordType 记录类型
     * @param recordName 记录名称
     * @return true表示应该过滤，false表示不过滤
     */
    public boolean shouldFilter(RecordType recordType, String recordName) {
        RecordFilter filter = getFilter(recordType);
        return filter.shouldFilter(recordName);
    }

    /**
     * 添加过滤条件
     * @param recordType 记录类型
     * @param filter 过滤条件
     */
    public void addFilter(RecordType recordType, String filter) {
        RecordFilter recordFilter = getFilter(recordType);
        recordFilter.addFilter(filter);
        logger.debug("为 {} 添加过滤条件: {}", recordType.getDisplayName(), filter);
    }

    /**
     * 移除过滤条件
     * @param recordType 记录类型
     * @param filter 过滤条件
     */
    public void removeFilter(RecordType recordType, String filter) {
        RecordFilter recordFilter = getFilter(recordType);
        recordFilter.removeFilter(filter);
        logger.debug("为 {} 移除过滤条件: {}", recordType.getDisplayName(), filter);
    }

    /**
     * 清空指定类型的过滤条件
     * @param recordType 记录类型
     */
    public void clearFilters(RecordType recordType) {
        RecordFilter recordFilter = getFilter(recordType);
        recordFilter.clearFilters();
        logger.debug("清空 {} 的所有过滤条件", recordType.getDisplayName());
    }

    /**
     * 获取指定类型的过滤条件列表
     * @param recordType 记录类型
     * @return 过滤条件列表
     */
    public List<String> getFilters(RecordType recordType) {
        RecordFilter filter = getFilter(recordType);
        return filter.getFilters();
    }
}
