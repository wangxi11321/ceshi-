package com.medical.record.processor.medical;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.Procedures;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 未登记手术数据处理器
 * 负责处理未登记的手术操作相关的数据
 */
@Component
public class UnregisteredProcedureDataProcessor extends AbstractDataProcessor {

    private static final Logger logger = LoggerFactory.getLogger(UnregisteredProcedureDataProcessor.class);

    @Override
    public int getPriority() {
        return 10; // 未登记手术数据第十优先处理，在已登记手术之后
    }

    @Override
    public String getProcessorName() {
        return "UnregisteredProcedureDataProcessor";
    }

    @Override
    public String getDescription() {
        return "处理器负责处理未登记的手术和操作数据，包括手术排序和分类";
    }

    @Override
    public ProcessorType getDictionaryKey() {
        return ProcessorType.UNREGISTERED_PROCEDURE;
    }

    @Override
    protected boolean process(CaseCoding caseItem, Map<String, ?> dataMap) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, List<Procedures>> unregisteredProcedureDict = (Map<String, List<Procedures>>) dataMap;
            processUnregisteredProcedures(caseItem, unregisteredProcedureDict);
            return true;
        } catch (Exception e) {
            logger.error("未登记手术操作数据处理失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理未登记手术操作数据
     *
     * @param caseItem 病例对象
     * @param unregisteredProcedureDict 未登记手术操作字典
     */
    public void processUnregisteredProcedures(CaseCoding caseItem, Map<String, List<Procedures>> unregisteredProcedureDict) {
        List<Procedures> patientUnregisteredProcs = unregisteredProcedureDict.get(caseItem.getPatId());
        if (patientUnregisteredProcs != null) {
            // 按序号排序，确保手术顺序正确
            List<Procedures> sortedUnregisteredProcedures = patientUnregisteredProcs.stream()
                    .sorted(Comparator.comparing(Procedures::getOrd))
                    .collect(Collectors.toList());
            caseItem.setUnregisteredProcedures(sortedUnregisteredProcedures);
        } else {
            caseItem.setUnregisteredProcedures(new ArrayList<>());
        }
    }
}
