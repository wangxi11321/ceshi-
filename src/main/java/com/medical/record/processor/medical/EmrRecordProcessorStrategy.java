package com.medical.record.processor.medical;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.EmrRecord;


/**
 * 电子病历记录处理器策略接口
 * 定义处理不同类型电子病历记录的策略
 */
public interface EmrRecordProcessorStrategy {

    /**
     * 判断记录是否匹配此策略
     * 
     * @param record 电子病历记录
     * @return 是否匹配
     */
    boolean matches(EmrRecord record);

    /**
     * 判断是否应该过滤此记录
     * 
     * @param record 电子病历记录
     * @return 是否应该过滤
     */
    boolean shouldFilter(EmrRecord record);

    /**
     * 将记录添加到病例对象中
     * 
     * @param caseItem 病例对象
     * @param record 电子病历记录
     */
    void addToCaseItem(CaseCoding caseItem, EmrRecord record);

    /**
     * 获取记录类型名称
     * 
     * @return 记录类型名称
     */
    String getRecordTypeName();
}
