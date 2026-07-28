package com.medical.record.entity;

import java.io.Serializable;
import java.math.BigDecimal;

public class TempMedicalOrders implements Serializable {

    private static final long serialVersionUID = 1L;

    private String patId;
    private String operationOrderTime;
    private String operationOrderContent;
    private String orderType;
    private String drugName;
    private BigDecimal singleDose;
    private String doseUnit;
    private String frequencyCode;
    private String executionTimes;
    private String routeCode;
    private String routeName;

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

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public String getDrugName() {
        return drugName;
    }

    public void setDrugName(String drugName) {
        this.drugName = drugName;
    }

    public BigDecimal getSingleDose() {
        return singleDose;
    }

    public void setSingleDose(BigDecimal singleDose) {
        this.singleDose = singleDose;
    }

    public String getDoseUnit() {
        return doseUnit;
    }

    public void setDoseUnit(String doseUnit) {
        this.doseUnit = doseUnit;
    }

    public String getFrequencyCode() {
        return frequencyCode;
    }

    public void setFrequencyCode(String frequencyCode) {
        this.frequencyCode = frequencyCode;
    }

    public String getExecutionTimes() {
        return executionTimes;
    }

    public void setExecutionTimes(String executionTimes) {
        this.executionTimes = executionTimes;
    }

    public String getRouteCode() {
        return routeCode;
    }

    public void setRouteCode(String routeCode) {
        this.routeCode = routeCode;
    }

    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }
}
