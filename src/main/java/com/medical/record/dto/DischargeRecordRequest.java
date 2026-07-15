package com.medical.record.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 出院记录信息请求DTO
 * <p>
 * 用于HIS系统获取指定住院记录的详细病历信息
 * 对应接口：POST /api/v1/emr/discharge/record
 * <p>
 * 文档版本：v1.2
 * 最后更新：2026-03-27
 *
 * @author System
 * @version 1.0.0
 */
@Data
public class DischargeRecordRequest {

    /**
     * 模板ID
     * 用于区分不同的病历文书格式
     * 长度限制：1-50字符
     */
    @NotBlank(message = "模板ID不能为空")
    @Size(min = 1, max = 50, message = "模板ID长度必须在1-50字符之间")
    @JsonProperty("template_id")
    private String templateId;

    /**
     * 首页序号（SYXH）
     * 住院首页的唯一流水号
     * 长度限制：1-30字符，唯一性校验
     */
    @NotBlank(message = "首页序号不能为空")
    @Size(min = 1, max = 30, message = "首页序号长度必须在1-30字符之间")
    private String syxh;
}
