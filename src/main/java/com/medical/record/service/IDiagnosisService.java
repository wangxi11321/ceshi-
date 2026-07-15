package com.medical.record.service;

import com.medical.record.dto.DiagnosisResponse;

/**
 * 诊断信息服务接口
 * 提供诊断信息查询功能
 * 
 * @author System
 * @version 1.0.0
 */
public interface IDiagnosisService {

    /**
     * 根据首页序号查询诊断信息
     * 
     * @param syxh 首页序号
     * @return 诊断信息响应
     */
    DiagnosisResponse getDiagnosisBySyxh(String syxh);
}
