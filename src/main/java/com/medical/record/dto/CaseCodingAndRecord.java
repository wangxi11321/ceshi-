package com.medical.record.dto;

public class CaseCodingAndRecord {
    private CaseCoding caseCoding;
    private DischargeRecordResponse dischargeRecordResponse;

    public CaseCoding getCaseCoding() {
        return caseCoding;
    }

    public void setCaseCoding(CaseCoding caseCoding) {
        this.caseCoding = caseCoding;
    }

    public DischargeRecordResponse getDischargeRecordResponse() {
        return dischargeRecordResponse;
    }

    public void setDischargeRecordResponse(DischargeRecordResponse dischargeRecordResponse) {
        this.dischargeRecordResponse = dischargeRecordResponse;
    }
}