package com.medical.record.processor.batch;

import com.medical.record.dto.CaseCoding;
import com.medical.record.processor.batch.config.BatchThreadPoolConfig;
import com.medical.record.processor.dictionary.DataDictionaryBuilder;
import com.medical.record.processor.single.CaseCodingProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 批处理管理器 - 简化版本
 * 负责协调和管理批量数据处理，使用线程池进行并行处理
 */
@Component
public class BatchProcessingManager {

    private static final Logger logger = LoggerFactory.getLogger(BatchProcessingManager.class);

    // 默认线程池配置
    private static final int DEFAULT_CORE_POOL_SIZE = Runtime.getRuntime().availableProcessors();

    // 批处理配置
    private static final int MIN_BATCH_SIZE = 50;
    private static final int MAX_BATCH_SIZE = 1000;
    private static final int DEFAULT_RETRY_COUNT = 3;
    private static final long RETRY_DELAY_MS = 1000;

    // 线程池配置
    @Autowired
    private BatchThreadPoolConfig threadPoolConfig;

    // 处理统计
    private final AtomicInteger totalProcessedCount = new AtomicInteger(0);
    private final AtomicInteger totalErrorCount = new AtomicInteger(0);
    private volatile boolean isShutdown = false;

    @Autowired
    private DataDictionaryBuilder dictionaryBuilder;

    @Autowired
    private CaseCodingProcessor caseCodingProcessor;

    /**
     * 初始化线程池
     */
    private ThreadPoolExecutor initializeThreadPool() {
        return threadPoolConfig.initializeThreadPool();
    }

    /**
     * 处理批量数据
     * @param caseCodingList 病例编码列表
     * @param emrRecords 电子病历记录列表
     * @param diagCodes 诊断编码列表
     * @param procedures 手术操作列表
     * @param medicalOrders 医嘱列表
     * @param risResults 检查结果列表
     * @param pathologyResults 病理结果列表
     * @param examResults 检验结果项列表
     * @param uncategorizedSurgeries 未归档手术记录列表
     * @param ecgResults 心电图结果列表
     * @param unregisteredProcedures 未登记手术操作列表
     */
    public BatchProcessingResult processBatchData(List<CaseCoding> caseCodingList,
                                                 List<com.medical.record.entity.EmrRecord> emrRecords,
                                                 List<com.medical.record.entity.MainCode> diagCodes,
                                                 List<com.medical.record.entity.Procedures> procedures,
                                                 List<com.medical.record.entity.TempMedicalOrders> medicalOrders,
                                                 List<com.medical.record.entity.RisResults> risResults,
                                                 List<com.medical.record.entity.RisResults> pathologyResults,
                                                 List<com.medical.record.entity.ExamResult> examResults,
                                                 List<com.medical.record.entity.UncategorizedSurgeries> uncategorizedSurgeries,
                                                 List<com.medical.record.entity.EcgResult> ecgResults,
                                                 List<com.medical.record.entity.Procedures> unregisteredProcedures) {

        // 初始化线程池
        initializeThreadPool();

        // 创建批处理上下文
        String batchId = UUID.randomUUID().toString();
        BatchContext context = new BatchContext(batchId, caseCodingList.size());

        logger.info("开始批量处理{}个病例的数据，批次ID: {}", caseCodingList.size(), batchId);

        long startTime = System.currentTimeMillis();

        try {
            // 构建所有需要的字典
            logger.debug("开始构建数据字典...");
            DataDictionaryBuilder.DictionaryContainer dictionaries = dictionaryBuilder.buildAllDictionaries(
                    emrRecords, diagCodes, procedures, medicalOrders, risResults, pathologyResults, examResults, uncategorizedSurgeries, ecgResults, unregisteredProcedures);

            long dictBuildTime = System.currentTimeMillis() - startTime;
            logger.debug("数据字典构建完成，耗时: {}ms", dictBuildTime);

            // 执行批处理
            BatchProcessingResult result = processBatchesWithThreadPool(caseCodingList, dictionaries, context);

            long totalTime = System.currentTimeMillis() - startTime;
            logger.info("完成{}个病例的批量数据处理，批次ID: {}, 成功: {}, 失败: {}, 总耗时: {}ms",
                caseCodingList.size(), batchId, result.getSuccessCount(),
                result.getErrorCount(), totalTime);

            return result;

        } catch (Exception e) {
            logger.error("批处理发生异常，批次ID: {}", batchId, e);
            throw new RuntimeException("批处理失败: " + e.getMessage(), e);
        }
    }

    /**
     * 使用线程池处理批次数据
     *
     * @param caseCodingList 病例编码列表
     * @param dictionaries 数据字典容器
     * @param context 批处理上下文
     */
    private BatchProcessingResult processBatchesWithThreadPool(List<CaseCoding> caseCodingList,
                                                              DataDictionaryBuilder.DictionaryContainer dictionaries,
                                                              BatchContext context) {

        // 计算批次大小
        int batchSize = Math.max(MIN_BATCH_SIZE, Math.min(MAX_BATCH_SIZE,
            caseCodingList.size() / (threadPoolConfig.getCorePoolSize() * 2)));

        logger.debug("使用批次大小: {}", batchSize);

        // 分批处理
        List<CompletableFuture<BatchResult>> futures = new ArrayList<>();

        ThreadPoolExecutor executor = initializeThreadPool();

        for (int i = 0; i < caseCodingList.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, caseCodingList.size());
            List<CaseCoding> batch = caseCodingList.subList(i, endIndex);

            // 使用CompletableFuture支持异步处理
            CompletableFuture<BatchResult> future = CompletableFuture.supplyAsync(() -> {
                return processBatchWithRetry(batch, dictionaries, context);
            }, executor);

            futures.add(future);
        }

        // 等待所有批次完成并收集结果
        return collectBatchResults(futures, context);
    }

    /**
     * 处理单个批次，支持重试机制
     */
    private BatchResult processBatchWithRetry(List<CaseCoding> batch,
                                              DataDictionaryBuilder.DictionaryContainer dictionaries,
                                              BatchContext context) {

        int batchIndex = context.getNextBatchIndex();
        int retryCount = 0;

        while (retryCount <= DEFAULT_RETRY_COUNT) {
            try {
                logger.debug("处理批次 {}/{}，大小: {}, 重试次数: {}",
                    batchIndex, context.getTotalBatches(), batch.size(), retryCount);

                BatchResult result = processBatchSequentially(batch, dictionaries, context);

                if (retryCount > 0) {
                    logger.info("批次 {} 在第 {} 次重试后成功处理", batchIndex, retryCount);
                }

                return result;

            } catch (Exception e) {
                retryCount++;
                logger.warn("批次 {} 处理失败，重试次数: {}/{}, 错误: {}",
                    batchIndex, retryCount, DEFAULT_RETRY_COUNT, e.getMessage());

                if (retryCount > DEFAULT_RETRY_COUNT) {
                    logger.error("批次 {} 处理失败，已达到最大重试次数", batchIndex, e);
                    return new BatchResult(batchIndex, batch.size(), 0, batch.size(), e);
                }

                // 重试前等待
                try {
                    Thread.sleep(RETRY_DELAY_MS * retryCount);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("批次处理被中断", ie);
                }
            }
        }

        // 不应该到达这里
        throw new RuntimeException("批次处理逻辑异常");
    }

    /**
     * 顺序处理单个批次的数据
     */
    private BatchResult processBatchSequentially(List<CaseCoding> batch,
                                                 DataDictionaryBuilder.DictionaryContainer dictionaries,
                                                 BatchContext context) {

        int batchIndex = context.getCurrentBatchIndex();
        int successCount = 0;
        int errorCount = 0;

        for (CaseCoding caseItem : batch) {
            try {
                // 使用CaseCodingProcessor处理单个病例
                caseCodingProcessor.processCaseItem(caseItem, dictionaries);
                successCount++;
                totalProcessedCount.incrementAndGet();

                // 更新进度
                context.incrementProcessedCount();

                // 定期记录进度
                if (context.getProcessedCount() % 100 == 0) {
                    double progress = (double) context.getProcessedCount() / context.getTotalItems() * 100;
                    logger.debug("批处理进度: {:.2f}% ({}/{})",
                        progress, context.getProcessedCount(), context.getTotalItems());
                }

            } catch (Exception e) {
                errorCount++;
                totalErrorCount.incrementAndGet();

                logger.error("处理病例 {} 时发生错误", caseItem.getPatId(), e);

                // 继续处理其他病例，不中断整个批处理
            }
        }

        logger.debug("批次 {} 处理完成，成功: {}, 失败: {}", batchIndex, successCount, errorCount);

        return new BatchResult(batchIndex, batch.size(), successCount, errorCount, null);
    }

    /**
     * 收集批处理结果
     */
    private BatchProcessingResult collectBatchResults(List<CompletableFuture<BatchResult>> futures,
                                                      BatchContext context) {

        int totalSuccess = 0;
        int totalErrors = 0;
        List<Throwable> errors = new ArrayList<>();

        try {
            // 等待所有批次完成
            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0]));

            // 设置超时时间，避免无限等待
            allFutures.get(30, TimeUnit.MINUTES);

            // 收集结果
            for (CompletableFuture<BatchResult> future : futures) {
                try {
                    BatchResult result = future.get();
                    totalSuccess += result.getSuccessCount();
                    totalErrors += result.getErrorCount();

                    if (result.getError() != null) {
                        errors.add(result.getError());
                    }
                } catch (ExecutionException e) {
                    logger.error("批处理执行异常", e.getCause());
                    errors.add(e.getCause());
                    totalErrors++;
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("批处理被中断", e);
            throw new RuntimeException("批处理被中断", e);
        } catch (TimeoutException e) {
            logger.error("批处理超时", e);
            throw new RuntimeException("批处理超时", e);
        } catch (Exception e) {
            logger.error("批处理收集结果异常", e);
            throw new RuntimeException("批处理结果收集失败", e);
        }

        return new BatchProcessingResult(
            context.getTotalItems(), totalSuccess, totalErrors, errors
        );
    }

    /**
     * 获取总体处理统计
     */
    public ProcessingStatistics getProcessingStatistics() {
        return new ProcessingStatistics(
            totalProcessedCount.get(),
            totalErrorCount.get()
        );
    }

    /**
     * 关闭批处理管理器资源
     */
    public void shutdown() {
        logger.info("开始关闭批处理管理器...");
        isShutdown = true;

        // 线程池的关闭由BatchThreadPoolConfig的@PreDestroy方法处理
        // 这里只需要标记管理器为关闭状态

        logger.info("批处理管理器已关闭");
    }

    /**
     * 批处理上下文
     */
    private static class BatchContext {
        private final String batchId;
        private final int totalItems;
        private final AtomicInteger processedCount = new AtomicInteger(0);
        private final AtomicInteger batchIndex = new AtomicInteger(0);

        public BatchContext(String batchId, int totalItems) {
            this.batchId = batchId;
            this.totalItems = totalItems;
        }

        public String getBatchId() { return batchId; }
        public int getTotalItems() { return totalItems; }
        public int getProcessedCount() { return processedCount.get(); }
        public void incrementProcessedCount() { processedCount.incrementAndGet(); }
        public int getCurrentBatchIndex() { return batchIndex.get(); }
        public int getNextBatchIndex() { return batchIndex.incrementAndGet(); }
        public int getTotalBatches() { return (int) Math.ceil((double) totalItems / MAX_BATCH_SIZE); }
    }

    /**
     * 批处理结果
     */
    private static class BatchResult {
        private final int batchIndex;
        private final int totalItems;
        private final int successCount;
        private final int errorCount;
        private final Throwable error;

        public BatchResult(int batchIndex, int totalItems, int successCount, int errorCount, Throwable error) {
            this.batchIndex = batchIndex;
            this.totalItems = totalItems;
            this.successCount = successCount;
            this.errorCount = errorCount;
            this.error = error;
        }

        // Getter方法
        public int getBatchIndex() { return batchIndex; }
        public int getTotalItems() { return totalItems; }
        public int getSuccessCount() { return successCount; }
        public int getErrorCount() { return errorCount; }
        public Throwable getError() { return error; }
    }

    /**
     * 批处理结果 - 公共API
     */
    public static class BatchProcessingResult {
        private final int totalItems;
        private final int successCount;
        private final int errorCount;
        private final List<Throwable> errors;

        public BatchProcessingResult(int totalItems, int successCount, int errorCount, List<Throwable> errors) {
            this.totalItems = totalItems;
            this.successCount = successCount;
            this.errorCount = errorCount;
            this.errors = new ArrayList<>(errors);
        }

        // Getter方法
        public int getTotalItems() { return totalItems; }
        public int getSuccessCount() { return successCount; }
        public int getErrorCount() { return errorCount; }
        public List<Throwable> getErrors() { return new ArrayList<>(errors); }
        public boolean hasErrors() { return !errors.isEmpty(); }
        public double getSuccessRate() { return totalItems > 0 ? (double) successCount / totalItems : 0; }
    }

    /**
     * 处理统计信息
     */
    public static class ProcessingStatistics {
        private final long totalProcessed;
        private final long totalErrors;

        public ProcessingStatistics(long totalProcessed, long totalErrors) {
            this.totalProcessed = totalProcessed;
            this.totalErrors = totalErrors;
        }

        // Getter方法
        public long getTotalProcessed() { return totalProcessed; }
        public long getTotalErrors() { return totalErrors; }
        public double getErrorRate() {
            return totalProcessed > 0 ? (double) totalErrors / totalProcessed : 0;
        }
    }
}
