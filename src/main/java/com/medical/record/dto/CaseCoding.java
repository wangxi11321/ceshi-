package com.medical.record.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.medical.record.entity.Diagnoses;
import com.medical.record.entity.ExamResult;
import com.medical.record.entity.EcgResult;
import com.medical.record.entity.Procedures;
import com.medical.record.entity.TempMedicalOrders;
import com.medical.record.entity.UncategorizedSurgeries;
import com.medical.record.entity.RisResults;

import java.util.List;
import java.util.Map;

public class CaseCoding {

    @JsonProperty("PatId")
    private String patId;

    @JsonProperty("Blh")
    private String blh;

    @JsonProperty("Hzxm")
    private String name;

    @JsonProperty("MedicalNum")
    private String medicalNum;

    @JsonProperty("Xsnl")
    private String xsnl;

    @JsonProperty("Sex")
    private String sex;

    @JsonProperty("Ryrq")
    private String ryrq;

    @JsonProperty("OutHospTime")
    private String outHospTime;

    @JsonProperty("Ryksmc")
    private String ryksmc;

    @JsonProperty("Cyksmc")
    private String cyksmc;

    private String bqmc;

    private String ysdm;

    @JsonProperty("Diagnoses")
    private Diagnoses diagnoses;

    @JsonProperty("Procedures")
    private List<Procedures> procedures;

    @JsonProperty("InHospRecord")
    private Map<String, String> inHospRecord;

    @JsonProperty("OutHospRecord")
    private Map<String, String> outHospRecord;

    @JsonProperty("OperationRecords")
    private Map<String, String> operationRecords;

    @JsonProperty("TransferInRecord")
    private Map<String, String> transferInRecord;

    @JsonProperty("TransferOutRecord")
    private Map<String, String> transferOutRecord;

    @JsonProperty("InvasiveProcedureRecord")
    private Map<String, String> invasiveProcedureRecord;

    @JsonProperty("ChiefWardRoundRecord")
    private Map<String, String> chiefWardRoundRecord;

    @JsonProperty("AssociateChiefWardRoundRecord")
    private Map<String, String> associateChiefWardRoundRecord;

    @JsonProperty("CesareanSectionRecord")
    private Map<String, String> cesareanSectionRecord;

    @JsonProperty("VaginalDeliveryRecord")
    private Map<String, String> vaginalDeliveryRecord;

    @JsonProperty("DaySurgery24hRecord")
    private Map<String, String> daySurgery24hRecord;

    @JsonProperty("DeathWithin24hRecord")
    private Map<String, String> deathWithin24hRecord;

    @JsonProperty("CriticalValueRecord")
    private Map<String, String> criticalValueRecord;

    @JsonProperty("RescueRecord")
    private Map<String, String> rescueRecord;

    @JsonProperty("BloodTransfusionRecord")
    private Map<String, String> bloodTransfusionRecord;

    @JsonProperty("TempMedicalOrders")
    private List<TempMedicalOrders> tempMedicalOrders;

    @JsonProperty("RisResults")
    private List<RisResults> risResults;

    @JsonProperty("PathologyResult")
    private List<RisResults> pathologyResult;

    @JsonProperty("ExamResults")
    private ExamResultStructure examResults;

    @JsonProperty("UncategorizedSurgeries")
    private List<UncategorizedSurgeries> uncategorizedSurgeries;

    @JsonProperty("UnregisteredProcedures")
    private List<Procedures> unregisteredProcedures;

    @JsonProperty("EcgResults")
    private List<EcgResult> ecgResults;

    public String getPatId() { return patId; }
    public void setPatId(String patId) { this.patId = patId; }
    public String getBlh() { return blh; }
    public void setBlh(String blh) { this.blh = blh; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMedicalNum() { return medicalNum; }
    public void setMedicalNum(String medicalNum) { this.medicalNum = medicalNum; }
    public String getXsnl() { return xsnl; }
    public void setXsnl(String xsnl) { this.xsnl = xsnl; }
    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }
    public String getRyrq() { return ryrq; }
    public void setRyrq(String ryrq) { this.ryrq = ryrq; }
    public String getOutHospTime() { return outHospTime; }
    public void setOutHospTime(String outHospTime) { this.outHospTime = outHospTime; }
    public String getRyksmc() { return ryksmc; }
    public void setRyksmc(String ryksmc) { this.ryksmc = ryksmc; }
    public String getCyksmc() { return cyksmc; }
    public void setCyksmc(String cyksmc) { this.cyksmc = cyksmc; }
    public String getBqmc() { return bqmc; }
    public void setBqmc(String bqmc) { this.bqmc = bqmc; }
    public String getYsdm() { return ysdm; }
    public void setYsdm(String ysdm) { this.ysdm = ysdm; }
    public Diagnoses getDiagnoses() { return diagnoses; }
    public void setDiagnoses(Diagnoses diagnoses) { this.diagnoses = diagnoses; }
    public List<Procedures> getProcedures() { return procedures; }
    public void setProcedures(List<Procedures> procedures) { this.procedures = procedures; }
    public Map<String, String> getInHospRecord() { return inHospRecord; }
    public void setInHospRecord(Map<String, String> inHospRecord) { this.inHospRecord = inHospRecord; }
    public Map<String, String> getOutHospRecord() { return outHospRecord; }
    public void setOutHospRecord(Map<String, String> outHospRecord) { this.outHospRecord = outHospRecord; }
    public Map<String, String> getOperationRecords() { return operationRecords; }
    public void setOperationRecords(Map<String, String> operationRecords) { this.operationRecords = operationRecords; }
    public Map<String, String> getTransferInRecord() { return transferInRecord; }
    public void setTransferInRecord(Map<String, String> transferInRecord) { this.transferInRecord = transferInRecord; }
    public Map<String, String> getTransferOutRecord() { return transferOutRecord; }
    public void setTransferOutRecord(Map<String, String> transferOutRecord) { this.transferOutRecord = transferOutRecord; }
    public Map<String, String> getInvasiveProcedureRecord() { return invasiveProcedureRecord; }
    public void setInvasiveProcedureRecord(Map<String, String> invasiveProcedureRecord) { this.invasiveProcedureRecord = invasiveProcedureRecord; }
    public Map<String, String> getChiefWardRoundRecord() { return chiefWardRoundRecord; }
    public void setChiefWardRoundRecord(Map<String, String> chiefWardRoundRecord) { this.chiefWardRoundRecord = chiefWardRoundRecord; }
    public Map<String, String> getAssociateChiefWardRoundRecord() { return associateChiefWardRoundRecord; }
    public void setAssociateChiefWardRoundRecord(Map<String, String> associateChiefWardRoundRecord) { this.associateChiefWardRoundRecord = associateChiefWardRoundRecord; }
    public Map<String, String> getCesareanSectionRecord() { return cesareanSectionRecord; }
    public void setCesareanSectionRecord(Map<String, String> cesareanSectionRecord) { this.cesareanSectionRecord = cesareanSectionRecord; }
    public Map<String, String> getVaginalDeliveryRecord() { return vaginalDeliveryRecord; }
    public void setVaginalDeliveryRecord(Map<String, String> vaginalDeliveryRecord) { this.vaginalDeliveryRecord = vaginalDeliveryRecord; }
    public Map<String, String> getDaySurgery24hRecord() { return daySurgery24hRecord; }
    public void setDaySurgery24hRecord(Map<String, String> daySurgery24hRecord) { this.daySurgery24hRecord = daySurgery24hRecord; }
    public Map<String, String> getDeathWithin24hRecord() { return deathWithin24hRecord; }
    public void setDeathWithin24hRecord(Map<String, String> deathWithin24hRecord) { this.deathWithin24hRecord = deathWithin24hRecord; }
    public Map<String, String> getCriticalValueRecord() { return criticalValueRecord; }
    public void setCriticalValueRecord(Map<String, String> criticalValueRecord) { this.criticalValueRecord = criticalValueRecord; }
    public Map<String, String> getRescueRecord() { return rescueRecord; }
    public void setRescueRecord(Map<String, String> rescueRecord) { this.rescueRecord = rescueRecord; }
    public Map<String, String> getBloodTransfusionRecord() { return bloodTransfusionRecord; }
    public void setBloodTransfusionRecord(Map<String, String> bloodTransfusionRecord) { this.bloodTransfusionRecord = bloodTransfusionRecord; }
    public List<TempMedicalOrders> getTempMedicalOrders() { return tempMedicalOrders; }
    public void setTempMedicalOrders(List<TempMedicalOrders> tempMedicalOrders) { this.tempMedicalOrders = tempMedicalOrders; }
    public List<RisResults> getRisResults() { return risResults; }
    public void setRisResults(List<RisResults> risResults) { this.risResults = risResults; }
    public List<RisResults> getPathologyResult() { return pathologyResult; }
    public void setPathologyResult(List<RisResults> pathologyResult) { this.pathologyResult = pathologyResult; }
    public ExamResultStructure getExamResults() { return examResults; }
    public void setExamResults(ExamResultStructure examResults) { this.examResults = examResults; }
    public List<UncategorizedSurgeries> getUncategorizedSurgeries() { return uncategorizedSurgeries; }
    public void setUncategorizedSurgeries(List<UncategorizedSurgeries> uncategorizedSurgeries) { this.uncategorizedSurgeries = uncategorizedSurgeries; }
    public List<Procedures> getUnregisteredProcedures() { return unregisteredProcedures; }
    public void setUnregisteredProcedures(List<Procedures> unregisteredProcedures) { this.unregisteredProcedures = unregisteredProcedures; }
    public List<EcgResult> getEcgResults() { return ecgResults; }
    public void setEcgResults(List<EcgResult> ecgResults) { this.ecgResults = ecgResults; }
}