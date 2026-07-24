package com.medical.record.entity;

import java.io.Serializable;

public class TempMedicalOrders implements Serializable {

    private static final long serialVersionUID = 1L;

    private String patId;
    private String operationOrderTime;
    private String operationOrderContent;

    public String getPatId() {
        return patId;
    }

    public void setPatId(String patId) {
        this.patId = patId;
    }

    public String getOperationOrderTime() {
        return operationOrderTime;
    }

    public void setOperationOrderTime(String operationOrderTime) {
        this.operationOrderTime = operationOrderTime;
    }

    public String getOperationOrderContent() {
        return operationOrderContent;
    }

    public void setOperationOrderContent(String operationOrderContent) {
        this.operationOrderContent = operationOrderContent;
    }
}