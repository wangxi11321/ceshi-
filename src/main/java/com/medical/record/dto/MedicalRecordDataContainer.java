package com.medical.record.dto;

import com.medical.record.entity.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 医疗记录数据容器
 * 用于封装从数据库获取的所有医疗记录数据
 *
 * @author System
 * @version 1.0.0
 */
public class MedicalRecordDataContainer {

    private List<MainCode> diagnosisList;
    private List<Procedures> proceduresList;
    private List<EmrRecord> emrRecordsList;
    private List<TempMedicalOrders> medicalOrdersList;
    private List<RisResults> risReportsList;
    private List<RisResults> pathologyReportsList;
    private List<ExamResult> examResultsList;

    private List<UncategorizedSurgeries> uncategorizedSurgeriesList;
    private List<EcgResult> ecgResultsList;
    private List<Procedures> unregisteredProceduresList;

    public MedicalRecordDataContainer() {
        this.diagnosisList = new ArrayList<>();
        this.proceduresList = new ArrayList<>();
        this.emrRecordsList = new ArrayList<>();
        this.medicalOrdersList = new ArrayList<>();
        this.risReportsList = new ArrayList<>();
        this.pathologyReportsList = new ArrayList<>();
        this.examResultsList = new ArrayList<>();
        this.uncategorizedSurgeriesList = new ArrayList<>();
        this.ecgResultsList = new ArrayList<>();
        this.unregisteredProceduresList = new ArrayList<>();
    }

    public List<MainCode> getDiagnosisList() {
        return diagnosisList;
    }

    public void setDiagnosisList(List<MainCode> diagnosisList) {
        this.diagnosisList = diagnosisList;
    }

    public List<Procedures> getProceduresList() {
        return proceduresList;
    }

    public void setProceduresList(List<Procedures> proceduresList) {
        this.proceduresList = proceduresList;
    }

    public List<EmrRecord> getEmrRecordsList() {
        return emrRecordsList;
    }

    public void setEmrRecordsList(List<EmrRecord> emrRecordsList) {
        this.emrRecordsList = emrRecordsList;
    }

    public List<TempMedicalOrders> getMedicalOrdersList() {
        return medicalOrdersList;
    }

    public void setMedicalOrdersList(List<TempMedicalOrders> medicalOrdersList) {
        this.medicalOrdersList = medicalOrdersList;
    }

    public List<RisResults> getRisReportsList() {
        return risReportsList;
    }

    public void setRisReportsList(List<RisResults> risReportsList) {
        this.risReportsList = risReportsList;
    }

    public List<RisResults> getPathologyReportsList() {
        return pathologyReportsList;
    }

    public void setPathologyReportsList(List<RisResults> pathologyReportsList) {
        this.pathologyReportsList = pathologyReportsList;
    }

    public List<ExamResult> getExamResultsList() {
        return examResultsList;
    }

    public void setExamResultsList(List<ExamResult> examResultsList) {
        this.examResultsList = examResultsList;
    }

    public boolean isEmpty() {
        return diagnosisList.isEmpty() && proceduresList.isEmpty() && emrRecordsList.isEmpty()
                && medicalOrdersList.isEmpty() && risReportsList.isEmpty() && pathologyReportsList.isEmpty()
                && examResultsList.isEmpty() && ecgResultsList.isEmpty() && uncategorizedSurgeriesList.isEmpty()
                && unregisteredProceduresList.isEmpty();
    }

    public int getTotalCount() {
        return diagnosisList.size() + proceduresList.size() + emrRecordsList.size()
                + medicalOrdersList.size() + risReportsList.size() + pathologyReportsList.size()
                + examResultsList.size() + ecgResultsList.size() + uncategorizedSurgeriesList.size()
                + unregisteredProceduresList.size();
    }

    public List<UncategorizedSurgeries> getUncategorizedSurgeriesList() {
        return uncategorizedSurgeriesList;
    }

    public void setUncategorizedSurgeriesList(List<UncategorizedSurgeries> uncategorizedSurgeriesList) {
        this.uncategorizedSurgeriesList = uncategorizedSurgeriesList;
    }

    public List<EcgResult> getEcgResultsList() {
        return ecgResultsList;
    }

    public void setEcgResultsList(List<EcgResult> ecgResultsList) {
        this.ecgResultsList = ecgResultsList;
    }

    public List<Procedures> getUnregisteredProceduresList() {
        return unregisteredProceduresList;
    }

    public void setUnregisteredProceduresList(List<Procedures> unregisteredProceduresList) {
        this.unregisteredProceduresList = unregisteredProceduresList;
    }
}
