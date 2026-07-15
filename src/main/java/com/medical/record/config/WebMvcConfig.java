package com.medical.record.config;

import com.medical.record.interceptor.TokenAuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类
 * 配置拦截器
 * 
 * @author System
 * @version 1.0.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private TokenAuthInterceptor tokenAuthInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 添加Token认证拦截器，拦截需要认证的接口
        registry.addInterceptor(tokenAuthInterceptor)
                .addPathPatterns("/api/v1/diagnoses", "/api/v1/emr/discharge/**")
                .order(1);
    }
}
