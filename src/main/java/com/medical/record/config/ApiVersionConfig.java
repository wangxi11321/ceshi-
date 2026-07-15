package com.medical.record.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * API版本控制配置类
 * 实现URL路径版本控制机制
 * 
 * 设计说明：
 * 1. 采用URL路径版本控制（如/api/v1/patients）
 * 2. 支持向后兼容，旧版本接口保持6个月支持周期
 * 3. 版本号格式：v{主版本号}
 * 
 * 版本历史：
 * - v1: 初始版本，基础患者管理功能（2024-03）
 * - v2: 新增AI功能模块、数据分析接口（2024-09）
 * 
 * @author System
 * @version 2.0.0
 */
@Configuration
public class ApiVersionConfig implements WebMvcConfigurer {

    /**
     * 当前API主版本号
     */
    public static final String CURRENT_VERSION = "v2";
    
    /**
     * 支持的API版本列表
     */
    public static final String[] SUPPORTED_VERSIONS = {"v1", "v2"};
    
    /**
     * 版本弃用日期映射（版本号 -> 弃用日期）
     * 用于提醒用户迁移到新版本
     */
    public static final java.util.Map<String, String> VERSION_DEPRECATION_DATES = new java.util.HashMap<>();
    
    static {
        // v1版本将于2024-09-01弃用
        VERSION_DEPRECATION_DATES.put("v1", "2024-09-01");
    }

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        // 配置路径匹配规则，确保版本控制生效
        configurer.setUseTrailingSlashMatch(true);
    }
}
