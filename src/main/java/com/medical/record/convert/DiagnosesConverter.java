package com.medical.record.convert;

import com.medical.record.dto.PredictionResponse;
import com.medical.record.entity.Diagnoses;
import com.medical.record.entity.MainCode;
import com.sun.tools.javac.Main;

import java.util.ArrayList;
import java.util.List;

public class DiagnosesConverter {


    public static PredictionResponse.Diagnoses convertToDiagnoses(Diagnoses diagnoses) {

        if (diagnoses == null) {
            return null;
        }
        PredictionResponse.Diagnoses responseDiagnoses = new PredictionResponse.Diagnoses();
        if (diagnoses.getMain() != null) {
            PredictionResponse.MainDiagnosis mainDiagnosis = convertMainCodeToMainDiagnosis(diagnoses.getMain());
            responseDiagnoses.setMain(mainDiagnosis);
        }

        if (diagnoses.getOthers() != null && !diagnoses.getOthers().isEmpty()) {
            List<PredictionResponse.OtherDiagnosis> otherDiagnoses = convertMainCodesToOtherDiagnosis(diagnoses.getOthers());
            responseDiagnoses.setOthers(otherDiagnoses);
        }
        return responseDiagnoses;
    }

    public static PredictionResponse.MainDiagnosis convertMainCodeToMainDiagnosis(MainCode mainCode) {

        PredictionResponse.MainDiagnosis mainDiagnosis = new PredictionResponse.MainDiagnosis();
        if (mainCode != null) {
            mainDiagnosis.setCode(mainCode.getCode());
            mainDiagnosis.setName(mainCode.getName());
        }
        return mainDiagnosis;
    }

    public static List<PredictionResponse.OtherDiagnosis> convertMainCodesToOtherDiagnosis(List<MainCode> mainCodes) {
        List<PredictionResponse.OtherDiagnosis> otherDiagnoses = new ArrayList<>();

        if (mainCodes != null) {
            for (MainCode mainCode : mainCodes) {
                PredictionResponse.OtherDiagnosis otherDiagnosis = new PredictionResponse.OtherDiagnosis();
                otherDiagnosis.setCode(mainCode.getCode());
                otherDiagnosis.setName(mainCode.getName());
                otherDiagnoses.add(otherDiagnosis);
            }
        }
        return otherDiagnoses;
    }
}
