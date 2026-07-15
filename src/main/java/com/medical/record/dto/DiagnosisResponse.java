package com.medical.record.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 诊断信息响应DTO
 * 对应接口文档中的响应结构
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class DiagnosisResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 诊断信息
     */
    private DiagnosesData Diagnoses;

    /**
     * 诊断数据内部类
     */
    @Data
    public static class DiagnosesData implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 主要诊断（必存在）
         */
        private DiagnosisInfo Main;

        /**
         * 其他诊断列表（可能为空数组）
         */
        private List<DiagnosisInfo> Others;

        /**
         * 构造函数
         */
        public DiagnosesData() {
            this.Others = new ArrayList<>();
        }

        /**
         * 构造函数
         * 
         * @param main 主要诊断
         * @param others 其他诊断列表
         */
        public DiagnosesData(DiagnosisInfo main, List<DiagnosisInfo> others) {
            this.Main = main;
            this.Others = others != null ? others : new ArrayList<>();
        }
    }

    /**
     * 构造函数
     */
    public DiagnosisResponse() {
        this.Diagnoses = new DiagnosesData();
    }

    /**
     * 构造函数
     * 
     * @param diagnoses 诊断数据
     */
    public DiagnosisResponse(DiagnosesData diagnoses) {
        this.Diagnoses = diagnoses;
    }
}
