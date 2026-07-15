package com.medical.record.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.record.common.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * Token认证拦截器
 * 验证请求头中的Bearer Token
 * 
 * @author System
 * @version 1.0.0
 */
@Component
public class TokenAuthInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(TokenAuthInterceptor.class);

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    // 从配置文件读取是否启用Token认证
    @Value("${api.auth.enabled:true}")
    private boolean authEnabled;

    // 从配置文件读取有效的Token列表
    @Value("${api.auth.valid-tokens:}")
    private List<String> validTokens;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 如果Token认证未启用，直接放行
        if (!authEnabled) {
            logger.debug("Token认证未启用，放行请求");
            return true;
        }

        // 获取Authorization请求头
        String authHeader = request.getHeader(AUTHORIZATION_HEADER);

        logger.debug("Token认证拦截器，请求路径: {}", request.getRequestURI());

        // 验证Authorization请求头是否存在
        if (authHeader == null || authHeader.isEmpty()) {
            logger.warn("未提供Authorization请求头");
            sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
            return false;
        }

        // 验证Bearer Token格式
        if (!authHeader.startsWith(BEARER_PREFIX)) {
            logger.warn("Authorization请求头格式错误: {}", authHeader);
            sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
            return false;
        }

        // 提取Token
        String token = authHeader.substring(BEARER_PREFIX.length());

        // 验证Token是否有效
        if (!isValidToken(token)) {
            logger.warn("Token无效或已过期: {}", maskToken(token));
            sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
            return false;
        }

        logger.info("Token认证成功");
        return true;
    }

    /**
     * 验证Token是否有效
     * 
     * @param token 访问令牌
     * @return 是否有效
     */
    private boolean isValidToken(String token) {
        // 如果validTokens为空或未配置，则允许所有Token通过（仅用于开发测试）
        if (validTokens == null || validTokens.isEmpty()) {
            logger.warn("Token列表未配置，允许所有Token通过（开发模式）");
            return true;
        }

        // 检查Token是否在有效Token列表中
        for (String validToken : validTokens) {
            if (validToken != null && validToken.equals(token)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 发送错误响应
     * <p>
     * 使用统一的ApiResponse格式返回认证错误信息，包含：
     * - code: 401（未授权）
     * - message: 错误信息
     * - data: null
     * - timestamp: ISO 8601格式时间戳
     * - duration: 0（拦截器处理不计入业务耗时）
     *
     * @param response HTTP响应对象
     * @param statusCode HTTP状态码
     * @param errorMessage 错误信息
     */
    private void sendErrorResponse(HttpServletResponse response, int statusCode, String errorMessage) throws Exception {
        response.setStatus(statusCode);
        response.setContentType("application/json;charset=UTF-8");

        // 使用统一的ApiResponse格式返回认证失败信息
        ApiResponse<Void> errorResponse = ApiResponse.unauthorized(errorMessage);

        ObjectMapper objectMapper = new ObjectMapper();
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }

    /**
     * 遮蔽Token（用于日志输出）
     * 
     * @param token 原始Token
     * @return 遮蔽后的Token
     */
    private String maskToken(String token) {
        if (token == null || token.length() <= 8) {
            return "***";
        }
        return token.substring(0, 4) + "****" + token.substring(token.length() - 4);
    }
}
