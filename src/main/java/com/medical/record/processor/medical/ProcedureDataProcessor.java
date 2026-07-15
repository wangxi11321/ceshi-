package com.medical.record.processor.medical;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.Procedures;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 手术操作数据处理器
 * 负责处理手术和操作相关的数据
 */
@Component
public class ProcedureDataProcessor extends AbstractDataProcessor {

    private static final Logger logger = LoggerFactory.getLogger(ProcedureDataProcessor.class);

    @Override
    public int getPriority() {
        return 2; // 手术数据第二优先处理
    }

    @Override
    public String getProcessorName() {
        return "ProcedureDataProcessor";
    }

    @Override
    public String getDescription() {
        return "处理器负责处理手术和操作数据，包括手术排序和分类";
    }

    @Override
    public ProcessorType getDictionaryKey() {
        return ProcessorType.PROCEDURE;
    }

    @Override
    protected boolean process(CaseCoding caseItem, Map<String, ?> dataMap) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, List<Procedures>> procedureDict = (Map<String, List<Procedures>>) dataMap;
            processProcedures(caseItem, procedureDict);
            return true;
        } catch (Exception e) {
            logger.error("手术操作数据处理失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理手术操作数据
     *
     * @param caseItem 病例对象
     * @param procedureDict 手术操作字典
     */
    public void processProcedures(CaseCoding caseItem, Map<String, List<Procedures>> procedureDict) {
        List<Procedures> patientProcs = procedureDict.get(caseItem.getPatId());
        if (patientProcs != null) {
            // 按序号排序，确保手术顺序正确
            List<Procedures> sortedProcedures = patientProcs.stream()
                    .sorted(Comparator.comparing(Procedures::getOrd))
                    .collect(Collectors.toList());
            caseItem.setProcedures(sortedProcedures);
        } else {
            caseItem.setProcedures(new ArrayList<>());
        }
    }



}
