package com.medical.record.service.discharge;

import com.medical.record.entity.TempMedicalOrders;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 将结构化出院带药医嘱格式化为病历可直接插入的文本。
 */
public class DischargeMedicationFormatter {

    private static final String DISCHARGE_MEDICATION_ORDER_TYPE = "12";

    public String format(List<TempMedicalOrders> orders) {
        if (orders == null || orders.isEmpty()) {
            return null;
        }

        Set<String> medicationLines = new LinkedHashSet<>();
        for (TempMedicalOrders order : orders) {
            if (order == null || !DISCHARGE_MEDICATION_ORDER_TYPE.equals(trim(order.getOrderType()))) {
                continue;
            }

            String line = formatMedication(order);
            if (line != null) {
                medicationLines.add(line);
            }
        }

        return medicationLines.isEmpty() ? null : String.join("\n", medicationLines);
    }

    private String formatMedication(TempMedicalOrders order) {
        String drugName = trim(order.getDrugName());
        if (drugName == null) {
            return null;
        }

        StringBuilder line = new StringBuilder(drugName);
        appendDose(line, order.getSingleDose(), order.getDoseUnit());

        String routeName = trim(order.getRouteName());
        if (routeName != null && !drugName.contains(routeName)) {
            line.append(' ').append(routeName);
        }

        String frequency = formatFrequency(order.getFrequencyCode(), order.getExecutionTimes());
        if (frequency != null) {
            line.append(' ').append(frequency);
        }
        return line.toString();
    }

    private void appendDose(StringBuilder line, BigDecimal singleDose, String doseUnit) {
        if (singleDose == null) {
            return;
        }

        line.append(' ').append(singleDose.stripTrailingZeros().toPlainString());
        String unit = trim(doseUnit);
        if (unit != null) {
            line.append(unit);
        }
    }

    private String formatFrequency(String frequencyCode, String executionTimes) {
        int executionsPerDay = countExecutionTimes(executionTimes);
        if (executionsPerDay > 0) {
            return "一天" + toChineseNumber(executionsPerDay) + "次";
        }

        String code = trim(frequencyCode);
        if ("01".equals(code)) {
            return "一天一次";
        }
        if ("02".equals(code)) {
            return "一天两次";
        }
        if ("03".equals(code)) {
            return "一天三次";
        }
        if ("04".equals(code)) {
            return "一天四次";
        }
        return null;
    }

    private int countExecutionTimes(String executionTimes) {
        String value = trim(executionTimes);
        if (value == null) {
            return 0;
        }

        int count = 0;
        for (String time : value.split(",")) {
            if (!time.trim().isEmpty()) {
                count++;
            }
        }
        return count;
    }

    private String toChineseNumber(int number) {
        return switch (number) {
            case 1 -> "一";
            case 2 -> "两";
            case 3 -> "三";
            case 4 -> "四";
            case 5 -> "五";
            case 6 -> "六";
            default -> String.valueOf(number);
        };
    }

    private String trim(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
