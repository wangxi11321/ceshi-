package com.medical.record.common;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

/**
 * 通用API响应封装类（扩展版）
 * <p>
 * 提供标准化的RESTful API响应结构，包含时间戳和处理耗时
 * 适用于HIS系统与电子病历系统对接的接口规范
 * <p>
 * 响应结构：
 * - code: 状态码（200-成功，404-未找到，500-服务器错误等）
 * - message: 返回消息描述
 * - data: 业务数据对象
 * - timestamp: 响应时间戳（ISO 8601格式）
 * - duration: 接口处理耗时（毫秒）
 * <p>
 * 文档版本：v1.2
 * 最后更新：2026-03-27
 *
 * @author System
 * @version 1.0.0
 * @param <T> 数据类型
 */
public class ApiResponse<T> {

    /**
     * 状态码
     * 200-成功，404-未找到，500-服务器错误等
     */
    private int code;

    /**
     * 返回消息描述
     */
    private String message;

    /**
     * 业务数据对象
     */
    private T data;

    /**
     * 响应时间戳（ISO 8601格式）
     * 例如："2024-03-27T09:30:00Z"
     */
    private String timestamp;

    /**
     * 接口处理耗时（毫秒）
     */
    private long duration;

    public ApiResponse() {
    }

    public ApiResponse(int code, String message, T data, String timestamp, long duration) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = timestamp;
        this.duration = duration;
    }

    // ==================== 成功响应工厂方法 ====================

    /**
     * 创建成功响应（无数据）
     *
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> success() {
        return (ApiResponse<T>) success(null, 0);
    }

    /**
     * 创建成功响应（带数据）
     *
     * @param data 业务数据
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> success(T data) {
        return success("操作成功", data, 0);
    }

    /**
     * 创建成功响应（带消息和数据）
     *
     * @param message 消息
     * @param data 业务数据
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return success(message, data, 0);
    }

    /**
     * 创建成功响应（完整参数）
     *
     * @param message 消息
     * @param data 业务数据
     * @param duration 处理耗时（毫秒）
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> success(String message, T data, long duration) {
        return new ApiResponse<>(200, message, data, generateTimestamp(), duration);
    }

    // ==================== 错误响应工厂方法 ====================

    /**
     * 创建错误响应
     *
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> error(String message) {
        return error(500, message, 0);
    }

    /**
     * 创建错误响应（带状态码）
     *
     * @param code 状态码
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> error(int code, String message) {
        return error(code, message, 0);
    }

    /**
     * 创建错误响应（完整参数）
     *
     * @param code 状态码
     * @param message 错误消息
     * @param duration 处理耗时（毫秒）
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    @SuppressWarnings("unchecked")
    public static <T> ApiResponse<T> error(int code, String message, long duration) {
        return (ApiResponse<T>) new ApiResponse<>(code, message, null, generateTimestamp(), duration);
    }

    // ==================== 特定状态码工厂方法 ====================

    /**
     * 创建参数错误响应（400）
     *
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> badRequest(String message) {
        return error(400, message, 0);
    }

    /**
     * 创建未授权响应（401）
     *
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> unauthorized(String message) {
        return error(401, message, 0);
    }

    /**
     * 创建禁止访问响应（403）
     *
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> forbidden(String message) {
        return error(403, message, 0);
    }

    /**
     * 创建未找到响应（404）
     *
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> notFound(String message) {
        return error(404, message, 0);
    }

    /**
     * 创建请求过多响应（429）
     *
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> tooManyRequests(String message) {
        return error(429, message, 0);
    }

    /**
     * 创建网关错误响应（502）
     *
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> badGateway(String message) {
        return error(502, message, 0);
    }

    /**
     * 创建服务不可用响应（503）
     *
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> serviceUnavailable(String message) {
        return error(503, message, 0);
    }

    /**
     * 创建网关超时响应（504）
     *
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse对象
     */
    public static <T> ApiResponse<T> gatewayTimeout(String message) {
        return error(504, message, 0);
    }

    // ==================== 工具方法 ====================

    /**
     * 生成ISO 8601格式的时间戳
     *
     * @return 时间戳字符串，例如："2024-03-27T09:30:00Z"
     */
    private static String generateTimestamp() {
        return DateTimeFormatter.ISO_INSTANT.format(Instant.now());
    }

    // ==================== Getter和Setter ====================

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    /**
     * 设置处理耗时并返回当前对象（链式调用）
     *
     * @param duration 处理耗时（毫秒）
     * @return 当前ApiResponse对象
     */
    public ApiResponse<T> withDuration(long duration) {
        this.duration = duration;
        return this;
    }

    @Override
    public String toString() {
        return "ApiResponse{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", timestamp='" + timestamp + '\'' +
                ", duration=" + duration +
                '}';
    }
}
