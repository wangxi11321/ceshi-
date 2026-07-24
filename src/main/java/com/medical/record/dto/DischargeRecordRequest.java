package com.medical.record.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DischargeRecordRequest {

    @NotBlank(message = "模板ID不能为空")
    @Size(min = 1, max = 50, message = "模板ID长度必须在1-50字符之间")
    @JsonProperty("template_id")
    private String templateId;

    @NotBlank(message = "首页序号不能为空")
    @Size(min = 1, max = 30, message = "首页序号长度必须在1-30字符之间")
    private String syxh;

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getSyxh() {
        return syxh;
    }

    public void setSyxh(String syxh) {
        this.syxh = syxh;
    }
}