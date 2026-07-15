package com.medical.record.client;

import com.medical.record.config.PythonApiConfig;
import com.medical.record.exception.PythonServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/**
 * 重试机制组件.
 * 提供可配置的重试逻辑
 */
@Component
public class RetryExecutor {

    /**
     * 日志记录器.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(
            RetryExecutor.class);

    /**
     * 执行带有重试机制的操作.
     *
     * @param config        Python API配置，包含重试相关参数
     * @param operation     需要重试的操作
     * @param operationName 操作名称，用于日志记录
     * @param <T>           返回值类型
     * @return 操作结果
     * @throws PythonServiceException 当所有重试都失败时抛出异常
     */
    public <T> T executeWithRetry(
            final PythonApiConfig config,
            final Supplier<T> operation,
            final String operationName) throws PythonServiceException {
        int retryCount = 0;
        Exception lastException = null;

        while (retryCount <= config.getMaxRetries()) {
            try {
                LOGGER.debug("尝试执行{}，第{}次重试", operationName,
                        retryCount);
                final T result = operation.get();
                if (retryCount > 0) {
                    LOGGER.info("✅ {}在第{}次重试后成功", operationName,
                            retryCount);
                }
                return result;
            } catch (RuntimeException e) {
                // 解包RuntimeException以获取原始异常
                final Throwable cause = e.getCause();
                if (cause instanceof Exception) {
                    lastException = (Exception) cause;
                } else {
                    lastException = e;
                }
                LOGGER.warn("❌ {}第{}次尝试失败: {}", operationName,
                        retryCount, lastException.getMessage());
            } catch (Exception e) {
                lastException = e;
                LOGGER.warn("❌ {}第{}次尝试失败: {}", operationName,
                        retryCount, e.getMessage());
            }

            retryCount++;
            if (retryCount <= config.getMaxRetries()) {
                try {
                    Thread.sleep(config.getRetryInterval());
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new PythonServiceException(operationName + "被中断",
                            ie);
                }
            }
        }

        LOGGER.error("💥 {}失败，已达到最大重试次数: {}", operationName,
                config.getMaxRetries());
        throw new PythonServiceException(operationName + "失败，已达到最大重试次数",
                lastException);
    }
}
