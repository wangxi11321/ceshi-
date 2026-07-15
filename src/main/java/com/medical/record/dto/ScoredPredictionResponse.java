package com.medical.record.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * 带评分的预测响应DTO
 * 用于接收Python服务返回的带score的诊断编码结果
 * diagnoses.main 为数组，需要根据score选出最高分作为主诊断
 */
public class ScoredPredictionResponse {

    /**
     * 请求是否成功
     */
    @JsonProperty("success")
    private boolean success;

    /**
     * 诊断信息
     */
    @JsonProperty("diagnoses")
    private ScoredDiagnoses diagnoses;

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

    public ScoredDiagnoses getDiagnoses() {
        return diagnoses;
    }

    public void setDiagnoses(ScoredDiagnoses diagnoses) {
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

    /**
     * 带评分的诊断信息内部类
     */
    public static class ScoredDiagnoses {
        /**
         * 主要诊断列表（带score，需要从中选出最高分）
         */
        @JsonProperty("main")
        private List<ScoredDiagnosis> main;

        /**
         * 其他诊断列表
         */
        @JsonProperty("others")
        private List<ScoredDiagnosis> others;

        public List<ScoredDiagnosis> getMain() {
            return main;
        }

        public void setMain(List<ScoredDiagnosis> main) {
            this.main = main;
        }

        public List<ScoredDiagnosis> getOthers() {
            return others;
        }

        public void setOthers(List<ScoredDiagnosis> others) {
            this.others = others;
        }
    }

    /**
     * 带评分的诊断项内部类
     */
    public static class ScoredDiagnosis {
        @JsonProperty("Name")
        private String name;

        @JsonProperty("Code")
        private String code;

        @JsonProperty("score")
        private double score;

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

        public double getScore() {
            return score;
        }

        public void setScore(double score) {
            this.score = score;
        }
    }
}
