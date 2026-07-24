package com.medical.record.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DiagnosisResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private DiagnosesData Diagnoses;

    public static class DiagnosesData implements Serializable {

        private static final long serialVersionUID = 1L;

        private DiagnosisInfo Main;
        private List<DiagnosisInfo> Others;

        public DiagnosesData() {
            this.Others = new ArrayList<>();
        }

        public DiagnosesData(DiagnosisInfo main, List<DiagnosisInfo> others) {
            this.Main = main;
            this.Others = others != null ? others : new ArrayList<>();
        }

        public DiagnosisInfo getMain() { return Main; }
        public void setMain(DiagnosisInfo main) { Main = main; }
        public List<DiagnosisInfo> getOthers() { return Others; }
        public void setOthers(List<DiagnosisInfo> others) { Others = others; }
    }

    public DiagnosisResponse() {
        this.Diagnoses = new DiagnosesData();
    }

    public DiagnosisResponse(DiagnosesData diagnoses) {
        this.Diagnoses = diagnoses;
    }

    public DiagnosesData getDiagnoses() { return Diagnoses; }
    public void setDiagnoses(DiagnosesData diagnoses) { Diagnoses = diagnoses; }
}