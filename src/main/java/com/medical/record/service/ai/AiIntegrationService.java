package com.medical.record.service.ai;

import com.medical.record.dto.ai.AiServiceRequest;
import com.medical.record.dto.ai.AiServiceResponse;

/**
 * AI集成服务接口
 * 定义与AI服务交互的标准接口
 * 
 * 设计说明：
 * 1. 统一的AI服务调用接口
 * 2. 支持超时处理和错误恢复
 * 3. 适配不同的AI服务提供商
 * 
 * @author System
 * @version 1.0.0
 */
public interface AiIntegrationService {

    /**
     * 调用AI服务进行分析
     * 
     * @param request AI服务请求
     * @return AI服务响应
     */
    AiServiceResponse analyze(AiServiceRequest request);

    /**
     * 获取智能诊断建议
     * 
     * @param request AI服务请求
     * @return 包含诊断建议的响应
     */
    AiServiceResponse getDiagnosisSuggestion(AiServiceRequest request);

    /**
     * 分析患者数据趋势
     * 
     * @param request AI服务请求
     * @return 包含趋势分析的响应
     */
    AiServiceResponse analyzeTrend(AiServiceRequest request);

    /**
     * 检测异常指标
     * 
     * @param request AI服务请求
     * @return 包含异常检测结果的响应
     */
    AiServiceResponse detectAnomaly(AiServiceRequest request);

    /**
     * 评估患者风险
     * 
     * @param request AI服务请求
     * @return 包含风险评估的响应
     */
    AiServiceResponse assessRisk(AiServiceRequest request);

    /**
     * 获取治疗建议
     * 
     * @param request AI服务请求
     * @return 包含治疗建议的响应
     */
    AiServiceResponse getTreatmentRecommendation(AiServiceRequest request);

    /**
     * 检查AI服务健康状态
     * 
     * @return true-服务正常，false-服务异常
     */
    boolean isServiceHealthy();

    /**
     * 获取AI服务版本信息
     * 
     * @return 版本信息
     */
    String getServiceVersion();
}
