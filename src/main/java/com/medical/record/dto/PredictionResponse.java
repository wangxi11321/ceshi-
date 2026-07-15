package com.medical.record.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Python服务预测响应DTO
 * 用于接收Python服务返回的预测编码结果
 */
public class PredictionResponse {
    
    /**
     * 请求是否成功
     */
    @JsonProperty("success")
    private boolean success;
    
    /**
     * 诊断信息
     */
    @JsonProperty("diagnoses")
    private Diagnoses diagnoses;
    
    /**
     * 原始响应内容
     */
    @JsonProperty("raw_content")
    private String rawContent;
    
    /**
     * 推理内容
     */
    @JsonProperty("reasoning_content")
    private String reasoningContent;
    
    /**
     * 输入文本
     */
    @JsonProperty("input_text")
    private String inputText;
    
    /**
     * 输入token数量
     */
    @JsonProperty("input_token_count")
    private int inputTokenCount;
    
    /**
     * 错误信息
     */
    @JsonProperty("error")
    private String error;
    
    /**
     * 处理耗时（秒）
     */
    @JsonProperty("time_cost")
    private double timeCost;
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Diagnoses getDiagnoses() {
        return diagnoses;
    }

    public void setDiagnoses(Diagnoses diagnoses) {
        this.diagnoses = diagnoses;
    }

    public String getRawContent() {
        return rawContent;
    }

    public void setRawContent(String rawContent) {
        this.rawContent = rawContent;
    }

    public String getReasoningContent() {
        return reasoningContent;
    }

    public void setReasoningContent(String reasoningContent) {
        this.reasoningContent = reasoningContent;
    }

    public String getInputText() {
        return inputText;
    }

    public void setInputText(String inputText) {
        this.inputText = inputText;
    }

    public int getInputTokenCount() {
        return inputTokenCount;
    }

    public void setInputTokenCount(int inputTokenCount) {
        this.inputTokenCount = inputTokenCount;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public double getTimeCost() {
        return timeCost;
    }

    public void setTimeCost(double timeCost) {
        this.timeCost = timeCost;
    }
    
    // 为了保持向后兼容，提供获取主要诊断和其他诊断的方法
    public MainDiagnosis getMain() {
        return diagnoses != null ? diagnoses.getMain() : null;
    }
    
    public List<OtherDiagnosis> getOthers() {
        return diagnoses != null ? diagnoses.getOthers() : null;
    }

    /**
     * 诊断信息内部类
     */
    public static class Diagnoses {
        /**
         * 主要诊断信息
         */
        @JsonProperty("main")
        private MainDiagnosis main;
        
        /**
         * 其他诊断列表
         */
        @JsonProperty("others")
        private List<OtherDiagnosis> others;

        public MainDiagnosis getMain() {
            return main;
        }

        public void setMain(MainDiagnosis main) {
            this.main = main;
        }

        public List<OtherDiagnosis> getOthers() {
            return others;
        }

        public void setOthers(List<OtherDiagnosis> others) {
            this.others = others;
        }
    }

    /**
     * 主要诊断内部类
     */
    public static class MainDiagnosis {
        @JsonProperty("Name")
        private String name;
        
        @JsonProperty("Code")
        private String code;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }

    /**
     * 其他诊断内部类
     */
    public static class OtherDiagnosis {
        @JsonProperty("Name")
        private String name;
        
        @JsonProperty("Code")
        private String code;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }
}