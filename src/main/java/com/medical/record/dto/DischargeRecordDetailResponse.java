package com.medical.record.dto;

public class DischargeRecordDetailResponse {

    private String template_id;
    private String syxh;
    private DldmField brief_history;
    private DldmField auxiliary_exams;
    private DldmField admission_diag;
    private DldmField treatment_course;
    private DldmField discharge_condition;
    private DldmField discharge_symptoms_signs;
    private DldmField discharge_advice;

    public String getTemplate_id() {
        return template_id;
    }

    public void setTemplate_id(String template_id) {
        this.template_id = template_id;
    }

    public String getSyxh() {
        return syxh;
    }

    public void setSyxh(String syxh) {
        this.syxh = syxh;
    }

    public DldmField getBrief_history() {
        return brief_history;
    }

    public void setBrief_history(DldmField brief_history) {
        this.brief_history = brief_history;
    }

    public DldmField getAuxiliary_exams() {
        return auxiliary_exams;
    }

    public void setAuxiliary_exams(DldmField auxiliary_exams) {
        this.auxiliary_exams = auxiliary_exams;
    }

    public DldmField getAdmission_diag() {
        return admission_diag;
    }

    public void setAdmission_diag(DldmField admission_diag) {
        this.admission_diag = admission_diag;
    }

    public DldmField getTreatment_course() {
        return treatment_course;
    }

    public void setTreatment_course(DldmField treatment_course) {
        this.treatment_course = treatment_course;
    }

    public DldmField getDischarge_condition() {
        return discharge_condition;
    }

    public void setDischarge_condition(DldmField discharge_condition) {
        this.discharge_condition = discharge_condition;
    }

    public DldmField getDischarge_symptoms_signs() {
        return discharge_symptoms_signs;
    }

    public void setDischarge_symptoms_signs(DldmField discharge_symptoms_signs) {
        this.discharge_symptoms_signs = discharge_symptoms_signs;
    }

    public DldmField getDischarge_advice() {
        return discharge_advice;
    }

    public void setDischarge_advice(DldmField discharge_advice) {
        this.discharge_advice = discharge_advice;
    }
}