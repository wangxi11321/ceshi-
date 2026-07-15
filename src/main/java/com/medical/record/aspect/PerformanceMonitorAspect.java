package com.medical.record.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 性能监控切面
 * 实时监控API响应时间、错误率、请求量等关键指标
 *
 * 设计说明：
 * 1. 使用AOP实现无侵入式性能监控
 * 2. 记录请求处理时间和错误信息
 * 3. 支持阈值告警机制
 * 4. 统计请求量和响应时间分布
 *
 * @author System
 * @version 1.0.0
 */
@Aspect
@Component
public class PerformanceMonitorAspect {

    private static final Logger logger = LoggerFactory.getLogger(PerformanceMonitorAspect.class);
    private static final Logger performanceLogger = LoggerFactory.getLogger("PERFORMANCE_LOGGER");

    // 性能阈值配置（毫秒）
    private static final long WARNING_THRESHOLD_MS = 180000;  // 警告阈值
    private static final long ERROR_THRESHOLD_MS = 180000;   // 错误阈值
    private static final long CRITICAL_THRESHOLD_MS = 180000; // 严重阈值

    // 性能统计指标
    private final ConcurrentHashMap<String, ApiMetrics> metricsMap = new ConcurrentHashMap<>();

    /**
     * 监控Controller层方法
     */
    @Around("execution(* com.medical.record.controller..*(..))")
    public Object monitorController(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        Instant start = Instant.now();
        String requestId = java.util.UUID.randomUUID().toString();

        try {
            // 执行目标方法
            Object result = joinPoint.proceed();

            // 计算执行时间
            long duration = Duration.between(start, Instant.now()).toMillis();

            // 记录性能指标
            recordMetrics(methodName, duration, true);

            // 记录详细日志
            performanceLogger.info("[{}] {} 执行完成，耗时{}ms", requestId, methodName, duration);

            // 检查是否超过阈值
            checkThreshold(methodName, duration, requestId);

            return result;

        } catch (Exception e) {
            // 计算执行时间（即使异常也要记录）
            long duration = Duration.between(start, Instant.now()).toMillis();

            // 记录性能指标（标记为失败）
            recordMetrics(methodName, duration, false);

            // 记录错误日志
            performanceLogger.error("[{}] {} 执行失败，耗时{}ms，异常: {}",
                    requestId, methodName, duration, e.getMessage());

            throw e;
        }
    }

    /**
     * 监控Service层方法
     */
    @Around("execution(* com.medical.record.service..*(..))")
    public Object monitorService(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        Instant start = Instant.now();

        try {
            Object result = joinPoint.proceed();
            long duration = Duration.between(start, Instant.now()).toMillis();

            // 记录Service层性能（仅记录超过100ms的调用）
            if (duration > 100) {
                performanceLogger.debug("Service方法 {} 执行耗时{}ms", methodName, duration);
            }

            return result;

        } catch (Exception e) {
            long duration = Duration.between(start, Instant.now()).toMillis();
            performanceLogger.warn("Service方法 {} 执行失败，耗时{}ms", methodName, duration);
            throw e;
        }
    }

    /**
     * 记录性能指标
     */
    private void recordMetrics(String methodName, long duration, boolean success) {
        ApiMetrics metrics = metricsMap.computeIfAbsent(methodName, k -> new ApiMetrics());
        metrics.record(duration, success);
    }

    /**
     * 检查是否超过性能阈值
     */
    private void checkThreshold(String methodName, long duration, String requestId) {
        if (duration > CRITICAL_THRESHOLD_MS) {
            logger.error("[{}] 性能告警：{} 响应时间{}ms，超过严重阈值{}ms",
                    requestId, methodName, duration, CRITICAL_THRESHOLD_MS);
            // 这里可以触发告警通知（邮件/短信）
            sendAlert("CRITICAL", methodName, duration);
        } else if (duration > ERROR_THRESHOLD_MS) {
            logger.warn("[{}] 性能警告：{} 响应时间{}ms，超过错误阈值{}ms",
                    requestId, methodName, duration, ERROR_THRESHOLD_MS);
            sendAlert("ERROR", methodName, duration);
        } else if (duration > WARNING_THRESHOLD_MS) {
            logger.warn("[{}] 性能提示：{} 响应时间{}ms，超过警告阈值{}ms",
                    requestId, methodName, duration, WARNING_THRESHOLD_MS);
        }
    }

    /**
     * 发送告警通知
     */
    private void sendAlert(String level, String methodName, long duration) {
        // 实际实现中可以通过邮件、短信等方式发送告警
        logger.warn("发送性能告警通知 - 级别：{}，方法：{}，响应时间：{}ms", level, methodName, duration);
    }

    /**
     * 获取API性能指标
     */
    public ApiMetrics getMetrics(String methodName) {
        return metricsMap.get(methodName);
    }

    /**
     * 获取所有API性能指标
     */
    public ConcurrentHashMap<String, ApiMetrics> getAllMetrics() {
        return new ConcurrentHashMap<>(metricsMap);
    }

    /**
     * API性能指标类
     */
    public static class ApiMetrics {
        private final AtomicLong totalRequests = new AtomicLong(0);
        private final AtomicLong successfulRequests = new AtomicLong(0);
        private final AtomicLong failedRequests = new AtomicLong(0);
        private final AtomicLong totalResponseTime = new AtomicLong(0);
        private final AtomicLong maxResponseTime = new AtomicLong(0);
        private final AtomicLong minResponseTime = new AtomicLong(Long.MAX_VALUE);

        public void record(long duration, boolean success) {
            totalRequests.incrementAndGet();
            if (success) {
                successfulRequests.incrementAndGet();
            } else {
                failedRequests.incrementAndGet();
            }
            totalResponseTime.addAndGet(duration);

            // 更新最大响应时间
            long currentMax;
            do {
                currentMax = maxResponseTime.get();
            } while (duration > currentMax && !maxResponseTime.compareAndSet(currentMax, duration));

            // 更新最小响应时间
            long currentMin;
            do {
                currentMin = minResponseTime.get();
            } while (duration < currentMin && !minResponseTime.compareAndSet(currentMin, duration));
        }

        public long getTotalRequests() {
            return totalRequests.get();
        }

        public long getSuccessfulRequests() {
            return successfulRequests.get();
        }

        public long getFailedRequests() {
            return failedRequests.get();
        }

        public double getAverageResponseTime() {
            long total = totalRequests.get();
            return total > 0 ? (double) totalResponseTime.get() / total : 0;
        }

        public long getMaxResponseTime() {
            return maxResponseTime.get();
        }

        public long getMinResponseTime() {
            return minResponseTime.get() == Long.MAX_VALUE ? 0 : minResponseTime.get();
        }

        public double getSuccessRate() {
            long total = totalRequests.get();
            return total > 0 ? (double) successfulRequests.get() / total * 100 : 0;
        }

        public double getErrorRate() {
            long total = totalRequests.get();
            return total > 0 ? (double) failedRequests.get() / total * 100 : 0;
        }
    }
}
