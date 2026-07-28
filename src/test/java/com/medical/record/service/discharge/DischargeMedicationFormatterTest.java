package com.medical.record.service.discharge;

import com.medical.record.entity.TempMedicalOrders;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DischargeMedicationFormatterTest {

    private final DischargeMedicationFormatter formatter = new DischargeMedicationFormatter();

    @Test
    void formatsStructuredDischargeMedicationWithoutTitleOrYznr() {
        TempMedicalOrders inhaledDrug = medication(
                "◇布地格福吸入气雾剂(倍择瑞)", "2", "揿",
                "02", "08,16", "吸入");
        TempMedicalOrders oralDrug = medication(
                "★肺力咳合剂", "20", "ml",
                "03", "08,12,16", "口服");

        assertEquals(
                "◇布地格福吸入气雾剂(倍择瑞) 2揿 一天两次\n" +
                        "★肺力咳合剂 20ml 口服 一天三次",
                formatter.format(List.of(inhaledDrug, oralDrug)));
    }

    @Test
    void ignoresNonDischargeMedicationOrders() {
        TempMedicalOrders regularOrder = medication(
                "普通住院医嘱", "1", "片",
                "01", "08", "口服");
        regularOrder.setOrderType("2");

        assertEquals(null, formatter.format(List.of(regularOrder)));
    }

    private TempMedicalOrders medication(
            String name,
            String dose,
            String unit,
            String frequencyCode,
            String executionTimes,
            String routeName) {
        TempMedicalOrders order = new TempMedicalOrders();
        order.setOrderType("12");
        order.setDrugName(name);
        order.setSingleDose(new BigDecimal(dose));
        order.setDoseUnit(unit);
        order.setFrequencyCode(frequencyCode);
        order.setExecutionTimes(executionTimes);
        order.setRouteName(routeName);
        order.setOperationOrderContent("不应使用的拼接文本");
        return order;
    }
}
