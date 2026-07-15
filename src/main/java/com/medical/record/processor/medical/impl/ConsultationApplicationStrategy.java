// package com.medical.record.processor.medical.impl;

// import com.medical.record.dto.CaseCoding;
// import com.medical.record.entity.EmrRecord;
// import com.medical.record.enums.RecordType;
// import com.medical.record.processor.medical.EmrRecordProcessorStrategy;
// import com.medical.record.service.FilterRecordService;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Component;

// import java.util.Map;

// /**
//  * 会诊申请单处理器策略
//  * 只保留"目前诊断"
//  */
// @Component
// public class ConsultationApplicationStrategy implements EmrRecordProcessorStrategy {

//     private static final String RECORD_TYPE_CONSULTATION = "会诊申请单";
//     private static final String FILTER_KEY = "目前诊断：";
//     private final FilterRecordService filterRecordService;

//     @Autowired
//     public ConsultationApplicationStrategy(FilterRecordService filterRecordService) {
//         this.filterRecordService = filterRecordService;
//     }

//     @Override
//     public boolean matches(EmrRecord record) {
//         return record.getMbkmc() != null && record.getMbkmc().contains(RECORD_TYPE_CONSULTATION);
//     }

//     @Override
//     public boolean shouldFilter(EmrRecord record) {
//         return filterRecordService.shouldFilter(RecordType.CONSULTATION_APPLICATION, record.getWjjgmc());
//     }

//     @Override
//     public void addToCaseItem(CaseCoding caseItem, EmrRecord record) {
//         Map<String, String> consultationRecord = caseItem.getConsultationApplicationRecord();
//         if (consultationRecord == null) {
//             consultationRecord = new java.util.HashMap<>();
//             caseItem.setConsultationApplicationRecord(consultationRecord);
//         }
        
//         if (FILTER_KEY.equals(record.getWjjgmc())) {
//             consultationRecord.put(FILTER_KEY, record.getWbnr());
//         }
//     }

//     @Override
//     public String getRecordTypeName() {
//         return "会诊申请单";
//     }
// }
