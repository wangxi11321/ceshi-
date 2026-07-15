package com.medical.record.processor.medical;

import com.google.common.collect.Lists;
import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.TempMedicalOrders;
import com.medical.record.entity.UncategorizedSurgeries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 未分类手术处理器
 * 专门用于处理UncategorizedSurgeries数据
 */
@Component
public class UncategorizedSurgeriesProcessor extends AbstractDataProcessor {

    private static final Logger logger = LoggerFactory.getLogger(UncategorizedSurgeriesProcessor.class);

    /**
     * 获取处理器优先级
     * 优先级越小，执行顺序越靠前
     *
     * @return 优先级值
     */
    @Override
    public int getPriority() {
        return 9; // 优先级设置为5，与其他处理器保持合理的执行顺序
    }

    /**
     * 获取处理器名称
     *
     * @return 处理器名称
     */
    @Override
    public String getProcessorName() {
        return "UncategorizedSurgeriesProcessor";
    }

    /**
     * 获取处理器描述
     *
     * @return 处理器描述
     */
    @Override
    public String getDescription() {
        return "未分类手术处理器";
    }

    /**
     * 获取数据字典键
     * 用于从上下文中获取对应的数据字典
     *
     * @return 数据字典键（ProcessorType枚举）
     */
    @Override
    public ProcessorType getDictionaryKey() {
        return ProcessorType.UNCATEGORIZED_SURGERIES; // 使用手术数据处理器的字典键
    }

    /**
     * 处理数据的核心方法
     *
     * @param caseItem 病例对象
     * @param dataMap 数据字典
     * @return 是否处理成功
     */
    @Override
    protected boolean process(CaseCoding caseItem, Map<String, ?> dataMap) {
        try {
            if (caseItem == null) {
                logger.warn("病例对象为空，无法处理未分类手术");
                return false;
            }

            Map<String, List<UncategorizedSurgeries>> uncategorizedSurgeriesDict = (Map<String, List<UncategorizedSurgeries>>) dataMap;

            processSurgeries(caseItem, uncategorizedSurgeriesDict);

            return true;
        } catch (Exception e) {
            logger.error("处理未分类手术时发生异常", e);
            return false;
        }
    }

    private void processSurgeries(CaseCoding caseItem, Map<String, List<UncategorizedSurgeries>> uncategorizedSurgeriesDict) {
//        if (CollectionUtils.isEmpty(uncategorizedSurgeriesDict)) {
//            logger.warn("数据字典为空，无法处理未分类手术");
//            return;
//        }

        List<UncategorizedSurgeries> uncategorizedSurgeries = uncategorizedSurgeriesDict.get(caseItem.getPatId());
        if(CollectionUtils.isEmpty(uncategorizedSurgeries)){
            caseItem.setUncategorizedSurgeries(new ArrayList<>());
            return;
        }
        //按照手术日期 Djrq 升序排序
        uncategorizedSurgeries.sort(Comparator.comparing(UncategorizedSurgeries::getDjrq));
        if (CollectionUtils.isEmpty(uncategorizedSurgeries)) {
            logger.warn("病例{}数据字典为空，无法处理未分类手术", caseItem.getPatId());
            return;
        }

        caseItem.setUncategorizedSurgeries(uncategorizedSurgeries);
    }

    /**
     * 清理资源
     */
    @Override
    public void cleanup() {
        // 清理资源，例如：关闭连接、释放内存等
        logger.debug("清理未分类手术处理器资源");
    }
}
