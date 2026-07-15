package com.medical.record.dto;

import lombok.Data;

/**
 * 集成CaseCoding类 and DischargeRecordResponse类
 */

@Data
public class CaseCodingAndRecord {
    private CaseCoding caseCoding;
    private DischargeRecordResponse dischargeRecordResponse;
}
