# Controller 层批量操作功能设计方案

## 文档信息

| 项目 | 内容 |
|-----|------|
| 文档名称 | Controller 层批量操作功能设计方案 |
| 版本 | V1.0 |
| 创建日期 | 2026-05-13 |
| 依赖文档 | MEDICAL_RECORD_CONTAINER_REUSE_EVALUATION.md、IHOSPITAL_DATA_PROVIDER_DESIGN.md、IHOSPITAL_DATA_PROVIDER_INTEGRATION_PLAN.md、TECHNICAL_PROPOSAL_REVIEW.md |
| 状态 | **待讨论** |

---

## 1. 现状分析

### 1.1 现有 Controller 概览

| Controller | 路径前缀 | 响应包装 | 是否已有批量 | 备注 |
|-----------|---------|---------|:---:|------|
| PatientController | `/api/patient` | `Result<T>` | ❌ | 仅支持单 syxh 查询 |
| MedicalRecordController | `/api/medical-records` | `ResponseEntity<List>` | ❌ | 直接注入 Mapper，架构不规范 |
| MedicalRecordExportController | `/api/medical-records/export` | `ResponseEntity<String>` | ⚠️ | 按日期范围批量导出（异步） |
| DiagnosisController | `/api/v1/diagnoses` | `Map<String,String>` | ❌ | 仅支持单 syxh 查询 |
| CodingCompareController | `/api/coding-compare` | `Map<String,Object>` | ✅ | 已有 `patIdList` 批量对比 |
| DischargeRecordController | `/api/discharge-record` | `Result<T>` | ❌ | 仅支持单 syxh |
| EmrDischargeRecordController | `/api/v1/emr/discharge` | `ApiResponse<T>` | ❌ | 仅支持单 syxh |
| HistoricalDataExportController | `/api/historical-export` | `Map<String,Object>` | ✅ | 按年月批量导出 + 进度追踪 |

### 1.2 现有问题

1. **响应包装不统一**：`Result<T>`、`ApiResponse<T>`、`Map<String,Object>`、`ResponseEntity<String>` 四种格式混用
2. **批量能力缺失**：除 `CodingCompareController` 外，其余 Controller 均只支持单条操作
3. **MedicalRecordController 架构问题**：直接注入 Mapper 层，绕过了 Service 层，不符合分层架构
4. **无并发控制**：现有批量处理（如 `MedicalRecordServiceImpl.processMedicalRecordsInBatches`）是串行逐批处理，未利用并行能力

### 1.3 现有批量处理模式（可参考）

`MedicalRecordServiceImpl` 中已有的分批模式：

```java
// 使用 Guava Lists.partition 分批，每批 50 条
List<List<Patients>> patientBatches = Lists.partition(patients, 50);

for (List<Patients> batch : patientBatches) {
    List<CaseCoding> batchResults = medicalRecordQueryService
            .processMedicalRecords(batch, startDate, endDate, dataProcessingService)
            .join();
    allResults.addAll(batchResults);
}
```

`CodingCompareController` 中已有的批量接口模式：

```java
@PostMapping("/compare")
public ResponseEntity<Map<String, Object>> compareCoding(
        @RequestBody Map<String, List<String>> request) {
    List<String> patIdList = request.get("patIdList");
    // ... 批量处理
    response.put("total", compareResults.size());
    response.put("mismatchCount", mismatchCount);
    response.put("data", compareResults);
}
```

---

## 2. 批量操作场景梳理

### 2.1 场景分类

```
┌──────────────────────────────────────────────────────────────┐
│                    批量操作场景分类                            │
├──────────────┬──────────────┬──────────────┬─────────────────┤
│  批量查询     │  批量处理     │  批量导出     │  批量对比       │
├──────────────┼──────────────┼──────────────┼─────────────────┤
│ 批量查患者    │ 批量生成出院  │ 按ID列表导出  │ 编码对比(已有)  │
│ 批量查诊断    │   记录       │ 按日期导出    │ 三方对比(已有)  │
│ 批量查病历    │ 批量预测编码  │   (已有)     │                │
│              │              │ 按ID导出      │                │
└──────────────┴──────────────┴──────────────┴─────────────────┘
```

### 2.2 优先级排序

| 优先级 | 场景 | 理由 |
|:---:|------|------|
| P0 | **批量患者查询** | 最基础需求，其他批量操作的前置步骤 |
| P0 | **批量诊断查询** | 编码对比、出院记录生成的前置步骤 |
| P1 | **批量出院记录生成** | 医院日常运营高频需求 |
| P1 | **批量编码预测** | AI 编码场景的核心需求 |
| P2 | **批量导出（按ID列表）** | 补充现有按日期导出的不足 |

---

## 3. 核心设计决策

### 3.1 决策一：统一响应包装 → 推荐 `Result<T>`

**现状**：4 种响应格式混用。

**推荐**：统一使用 `Result<T>`，理由：
- `PatientController`、`DischargeRecordController` 已使用 `Result<T>`
- `GlobalExceptionHandler` 返回 `Result<Void>`
- `Result<T>` 结构简洁（code + message + data），足够覆盖所有场景
- `ApiResponse<T>` 多了 timestamp/duration 字段，适合对外 OpenAPI，不适合内部管理接口

**改造范围**：
- `CodingCompareController`：`Map<String,Object>` → `Result<CodingCompareBatchResponse>`
- `DiagnosisController`：`Map<String,String>` → `Result<DiagnosisResponse>`
- `EmrDischargeRecordController`：`ApiResponse<T>` → 保留（这是对外接口，有特殊规范）
- `MedicalRecordExportController`：`ResponseEntity<String>` → `Result<ExportTaskResponse>`

### 3.2 决策二：批量接口的请求体格式

**推荐格式**：

```json
{
    "syxhList": ["202401150001", "202401150002", "202401150003"],
    "options": {
        "includeSensitiveInfo": false,
        "maxConcurrency": 10
    }
}
```

**设计理由**：
- `syxhList` 作为核心参数，与 `CodingCompareController` 的 `patIdList` 风格一致
- `options` 为可选扩展字段，承载非核心配置（如并发数、是否含敏感信息）
- 单次请求 syxh 数量上限：**200 条**（防止内存溢出和数据库压力）

### 3.3 决策三：批量接口的响应体格式

**推荐格式**（以批量患者查询为例）：

```json
{
    "code": 200,
    "message": "批量查询完成",
    "data": {
        "total": 3,
        "successCount": 2,
        "failureCount": 1,
        "results": [
            {
                "syxh": "202401150001",
                "status": "SUCCESS",
                "data": { /* CaseCoding 对象 */ }
            },
            {
                "syxh": "202401150002",
                "status": "SUCCESS",
                "data": { /* CaseCoding 对象 */ }
            },
            {
                "syxh": "202401150003",
                "status": "FAILURE",
                "errorCode": "NOT_FOUND",
                "errorMessage": "未找到该患者记录"
            }
        ]
    }
}
```

**设计理由**：
- **部分成功语义**：批量操作不应因单条失败而全部回滚，每条独立返回状态
- **可追溯**：每条结果绑定 syxh，前端可精确展示哪条成功、哪条失败
- **统计摘要**：`total` / `successCount` / `failureCount` 便于前端快速展示进度

### 3.4 决策四：同步 vs 异步

| 场景 | 模式 | 理由 |
|------|:---:|------|
| 批量查询（≤50条） | **同步** | 响应时间可控（< 30s），前端可等待 |
| 批量查询（>50条） | **异步** | 返回 taskId，前端轮询进度 |
| 批量处理/导出 | **异步** | 处理时间长，必须异步 |
| 批量对比 | **同步** | 已有实现，保持兼容 |

**异步模式参考**（复用 `HistoricalDataExportController` 的进度追踪模式）：

```
POST /api/patient/batch          → 返回 { "taskId": "uuid", "status": "PROCESSING" }
GET  /api/patient/batch/{taskId} → 返回 { "status": "COMPLETED", "result": {...} }
```

---

## 4. 新增通用组件设计

### 4.1 BatchOperationRequest（通用批量请求体）

```java
package com.medical.record.common;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;

/**
 * 通用批量操作请求体
 *
 * <p>所有批量接口统一使用此请求体，通过泛型 options 承载各接口特有配置。
 */
public class BatchOperationRequest {

    /** 首页序号列表（必填，最多 200 条） */
    @NotEmpty(message = "syxhList 不能为空")
    @Size(max = 200, message = "单次批量操作最多支持 200 条")
    private List<String> syxhList;

    /** 扩展选项（可选），如并发数、是否含敏感信息等 */
    private Map<String, Object> options;

    // getters / setters
}
```

### 4.2 BatchOperationResult（通用批量响应体）

```java
package com.medical.record.common;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用批量操作响应体
 *
 * <p>每条记录独立返回状态，支持部分成功语义。
 *
 * @param <T> 单条结果的数据类型
 */
public class BatchOperationResult<T> {

    /** 请求总数 */
    private int total;

    /** 成功数 */
    private int successCount;

    /** 失败数 */
    private int failureCount;

    /** 逐条结果列表 */
    private List<BatchItemResult<T>> results;

    public BatchOperationResult() {
        this.results = new ArrayList<>();
    }

    public void addSuccess(String syxh, T data) {
        this.results.add(BatchItemResult.success(syxh, data));
        this.total++;
        this.successCount++;
    }

    public void addFailure(String syxh, String errorCode, String errorMessage) {
        this.results.add(BatchItemResult.failure(syxh, errorCode, errorMessage));
        this.total++;
        this.failureCount++;
    }

    // getters
}
```

### 4.3 BatchItemResult（单条结果）

```java
package com.medical.record.common;

/**
 * 批量操作中单条记录的结果
 *
 * @param <T> 成功时的数据类型
 */
public class BatchItemResult<T> {

    /** 首页序号 */
    private String syxh;

    /** 状态：SUCCESS / FAILURE */
    private String status;

    /** 成功时的数据 */
    private T data;

    /** 失败时的错误码 */
    private String errorCode;

    /** 失败时的错误信息 */
    private String errorMessage;

    public static <T> BatchItemResult<T> success(String syxh, T data) {
        BatchItemResult<T> result = new BatchItemResult<>();
        result.syxh = syxh;
        result.status = "SUCCESS";
        result.data = data;
        return result;
    }

    public static <T> BatchItemResult<T> failure(String syxh, String errorCode, String errorMessage) {
        BatchItemResult<T> result = new BatchItemResult<>();
        result.syxh = syxh;
        result.status = "FAILURE";
        result.errorCode = errorCode;
        result.errorMessage = errorMessage;
        return result;
    }

    // getters
}
```

### 4.4 BatchTaskStatus（异步任务状态）

```java
package com.medical.record.common;

import java.time.LocalDateTime;

/**
 * 批量异步任务状态
 *
 * <p>用于大批量操作（>50条）的异步模式，前端轮询此状态。
 */
public class BatchTaskStatus {

    /** 任务ID */
    private String taskId;

    /** 任务状态：PENDING / PROCESSING / COMPLETED / FAILED */
    private String status;

    /** 总条数 */
    private int totalCount;

    /** 已完成条数 */
    private int completedCount;

    /** 成功条数 */
    private int successCount;

    /** 失败条数 */
    private int failureCount;

    /** 完成百分比 */
    private double completionPercentage;

    /** 任务创建时间 */
    private LocalDateTime createdAt;

    /** 任务完成时间 */
    private LocalDateTime completedAt;

    /** 结果（仅 COMPLETED 状态时有值） */
    private BatchOperationResult<?> result;

    // getters / setters
}
```

---

## 5. 各 Controller 批量接口设计

### 5.1 PatientController — 批量患者查询（P0）

```
POST /api/patient/batch
```

**请求体**：
```json
{
    "syxhList": ["202401150001", "202401150002"],
    "options": {
        "includeSensitiveInfo": false
    }
}
```

**响应体**（同步模式，≤50条）：
```json
{
    "code": 200,
    "message": "批量查询完成",
    "data": {
        "total": 2,
        "successCount": 2,
        "failureCount": 0,
        "results": [
            {
                "syxh": "202401150001",
                "status": "SUCCESS",
                "data": { /* CaseCoding（已过滤敏感信息） */ }
            },
            {
                "syxh": "202401150002",
                "status": "SUCCESS",
                "data": { /* CaseCoding */ }
            }
        ]
    }
}
```

**Controller 伪代码**：
```java
@PostMapping("/batch")
public ResponseEntity<Result<BatchOperationResult<CaseCoding>>> batchGetPatients(
        @Valid @RequestBody BatchOperationRequest request) {

    List<String> syxhList = request.getSyxhList();

    // >50 条走异步
    if (syxhList.size() > 50) {
        String taskId = patientService.submitBatchQueryTask(syxhList, request.getOptions());
        return ResponseEntity.accepted()
                .body(Result.success("任务已提交", taskId));
    }

    // ≤50 条同步处理
    BatchOperationResult<CaseCoding> result = patientService.batchGetPatients(syxhList);
    return ResponseEntity.ok(Result.success("批量查询完成", result));
}
```

### 5.2 PatientController — 批量任务进度查询（P0）

```
GET /api/patient/batch/{taskId}
```

**响应体**：
```json
{
    "code": 200,
    "message": "查询成功",
    "data": {
        "taskId": "uuid-xxx",
        "status": "PROCESSING",
        "totalCount": 150,
        "completedCount": 80,
        "successCount": 78,
        "failureCount": 2,
        "completionPercentage": 53.3
    }
}
```

### 5.3 DiagnosisController — 批量诊断查询（P0）

```
POST /api/v1/diagnoses/batch
```

**请求体**：同 `BatchOperationRequest`

**响应体**：
```json
{
    "code": 200,
    "message": "批量查询完成",
    "data": {
        "total": 2,
        "successCount": 2,
        "failureCount": 0,
        "results": [
            {
                "syxh": "202401150001",
                "status": "SUCCESS",
                "data": { /* DiagnosisResponse */ }
            }
        ]
    }
}
```

### 5.4 DischargeRecordController — 批量出院记录生成（P1）

```
POST /api/discharge-record/batch
```

**说明**：出院记录生成涉及 AI 模型调用，耗时较长，**强制异步模式**。

**请求体**：
```json
{
    "syxhList": ["202401150001", "202401150002"],
    "options": {
        "maxConcurrency": 5
    }
}
```

**响应体**（立即返回）：
```json
{
    "code": 202,
    "message": "批量生成任务已提交",
    "data": {
        "taskId": "uuid-xxx"
    }
}
```

**进度查询**：
```
GET /api/discharge-record/batch/{taskId}
```

### 5.5 CodingCompareController — 保持现有接口，统一响应格式（P2）

现有接口功能完整，仅需将 `Map<String,Object>` 替换为 `Result<T>`：

```java
// 改造前
@PostMapping("/compare")
public ResponseEntity<Map<String, Object>> compareCoding(...)

// 改造后
@PostMapping("/compare")
public ResponseEntity<Result<CodingCompareBatchResponse>> compareCoding(...)
```

### 5.6 MedicalRecordExportController — 增加按 ID 列表导出（P2）

```
POST /api/medical-records/export/by-id-list
```

**请求体**：
```json
{
    "syxhList": ["202401150001", "202401150002"],
    "options": {
        "exportFormat": "json",
        "includeAllTables": true
    }
}
```

---

## 6. Service 层改造设计

### 6.1 IPatientService 新增方法

```java
public interface IPatientService {

    // ... 现有方法保持不变 ...

    /**
     * 批量查询患者信息（同步，≤50条）
     *
     * @param syxhList 首页序号列表
     * @return 批量操作结果（含逐条成功/失败状态）
     */
    BatchOperationResult<CaseCoding> batchGetPatients(List<String> syxhList);

    /**
     * 提交批量查询任务（异步，>50条）
     *
     * @param syxhList 首页序号列表
     * @param options  扩展选项
     * @return 任务ID
     */
    String submitBatchQueryTask(List<String> syxhList, Map<String, Object> options);

    /**
     * 查询批量任务进度
     *
     * @param taskId 任务ID
     * @return 任务状态
     */
    BatchTaskStatus getBatchTaskStatus(String taskId);
}
```

### 6.2 PatientServiceImpl 批量查询实现（核心）

```java
@Override
public BatchOperationResult<CaseCoding> batchGetPatients(List<String> syxhList) {
    BatchOperationResult<CaseCoding> result = new BatchOperationResult<>();

    // 1. 分离：哪些走 HospitalDataProvider，哪些走现有策略
    List<String> hospitalSyxhList = new ArrayList<>();
    List<String> defaultSyxhList = new ArrayList<>();

    if (hospitalConfig.isEnabled() && hospitalProviderManager != null) {
        for (String syxh : syxhList) {
            String hospitalCode = hospitalProviderManager.resolveHospitalCode(syxh);
            if (hospitalCode != null) {
                hospitalSyxhList.add(syxh);
            } else {
                defaultSyxhList.add(syxh);
            }
        }
    } else {
        defaultSyxhList.addAll(syxhList);
    }

    // 2. 并行处理两路数据
    CompletableFuture<Void> hospitalFuture = CompletableFuture.runAsync(() -> {
        if (!hospitalSyxhList.isEmpty()) {
            batchGetFromHospitalProviders(hospitalSyxhList, result);
        }
    });

    CompletableFuture<Void> defaultFuture = CompletableFuture.runAsync(() -> {
        if (!defaultSyxhList.isEmpty()) {
            batchGetFromDefaultStrategy(defaultSyxhList, result);
        }
    });

    // 3. 等待两路完成
    CompletableFuture.allOf(hospitalFuture, defaultFuture).join();

    return result;
}

/**
 * 从医院数据提供者体系批量获取
 */
private void batchGetFromHospitalProviders(
        List<String> syxhList, BatchOperationResult<CaseCoding> result) {

    // 按医院分组
    Map<String, List<String>> groupedByHospital = syxhList.stream()
            .collect(Collectors.groupingBy(hospitalProviderManager::resolveHospitalCode));

    for (Map.Entry<String, List<String>> entry : groupedByHospital.entrySet()) {
        String hospitalCode = entry.getKey();
        List<String> batchList = entry.getValue();
        IHospitalDataProvider provider = hospitalProviderManager.getProvider(hospitalCode);

        if (provider == null || !provider.isReady()) {
            batchList.forEach(syxh -> result.addFailure(syxh,
                    "PROVIDER_UNAVAILABLE", "医院 " + hospitalCode + " 数据提供者不可用"));
            continue;
        }

        try {
            // ★ 调用 IHospitalDataProvider.extractBatchPatientData() ★
            List<RawPatientData> rawDataList = provider.extractBatchPatientData(batchList);

            for (RawPatientData rawData : rawDataList) {
                String syxh = rawData.getSyxh();
                try {
                    // 复用折中方案：RawPatientData → MedicalRecordDataContainer → CaseCoding
                    MedicalRecordDataContainer container =
                            rawDataConverter.toMedicalRecordDataContainer(rawData);
                    Patients patient = rawDataConverter.convertToPatient(rawData);

                    CaseCoding caseCoding = patientDataConverter.convertPatientToCaseCoding(patient);
                    DataDictionaryBuilder.DictionaryContainer dictionaries =
                            dataDictionaryBuilder.buildAllDictionaries(
                                    container.getEmrRecordsList(),
                                    container.getDiagnosisList(),
                                    container.getProceduresList(),
                                    container.getMedicalOrdersList(),
                                    container.getRisReportsList(),
                                    container.getPathologyReportsList(),
                                    container.getExamResultsList(),
                                    container.getUncategorizedSurgeriesList(),
                                    container.getEcgResultsList());
                    caseCodingProcessor.processCaseItem(caseCoding, dictionaries);

                    result.addSuccess(syxh, caseCoding);
                } catch (Exception e) {
                    logger.error("处理 syxh={} 失败", syxh, e);
                    result.addFailure(syxh, "PROCESSING_ERROR", e.getMessage());
                }
            }
        } catch (DataProviderException e) {
            batchList.forEach(syxh -> result.addFailure(syxh,
                    "EXTRACTION_ERROR", "批量提取失败: " + e.getMessage()));
        }
    }
}

/**
 * 从现有策略体系批量获取
 */
private void batchGetFromDefaultStrategy(
        List<String> syxhList, BatchOperationResult<CaseCoding> result) {

    for (String syxh : syxhList) {
        try {
            CaseCoding caseCoding = getPatientBySyxh(syxh); // 复用现有单条方法
            if (caseCoding != null) {
                result.addSuccess(syxh, caseCoding);
            } else {
                result.addFailure(syxh, "NOT_FOUND", "未找到该患者记录");
            }
        } catch (Exception e) {
            logger.error("查询 syxh={} 失败", syxh, e);
            result.addFailure(syxh, "QUERY_ERROR", e.getMessage());
        }
    }
}
```

### 6.3 与 IHospitalDataProvider.extractBatchPatientData 的对接

`extractBatchPatientData` 已在设计文档中定义，核心优化点：

```
单条模式（逐条调用）：
  for syxh in syxhList:
      SELECT * FROM PATIENTS WHERE SYXH = ?
      SELECT * FROM DIAGNOSIS WHERE SYXH = ?
      SELECT * FROM PROCEDURES WHERE SYXH = ?
      ... (9 张表 × N 个患者 = 9N 次查询)

批量模式（extractBatchPatientData）：
  SELECT * FROM PATIENTS WHERE SYXH IN (?, ?, ...)
  SELECT * FROM DIAGNOSIS WHERE SYXH IN (?, ?, ...)
  SELECT * FROM PROCEDURES WHERE SYXH IN (?, ?, ...)
  ... (9 张表 × 1 次批量查询 = 9 次查询)
```

**性能提升**：对于 50 个患者，数据库查询次数从 450 次降至 9 次。

---

## 7. 并发控制与性能设计

### 7.1 并发策略

```
                            ┌─────────────────────┐
                            │  batchGetPatients()  │
                            └──────────┬──────────┘
                                       │
                    ┌──────────────────┼──────────────────┐
                    ▼                                     ▼
        ┌───────────────────┐                 ┌───────────────────┐
        │ HospitalProvider  │                 │  DefaultStrategy  │
        │   并行处理          │                 │   并行处理          │
        └────────┬──────────┘                 └────────┬──────────┘
                 │                                     │
    ┌────────────┼────────────┐            ┌───────────┼───────────┐
    ▼            ▼            ▼            ▼           ▼           ▼
 医院A        医院B        医院C        syxh1       syxh2       syxh3
(批量IN查询) (批量IN查询) (批量IN查询)  (逐条查询)   (逐条查询)   (逐条查询)
```

### 7.2 线程池配置

```java
@Configuration
public class BatchOperationConfig {

    @Bean("batchOperationExecutor")
    public ExecutorService batchOperationExecutor() {
        return new ThreadPoolExecutor(
                4,                              // 核心线程数
                10,                             // 最大线程数
                60L, TimeUnit.SECONDS,          // 空闲线程存活时间
                new LinkedBlockingQueue<>(200), // 队列容量
                new ThreadPoolExecutor.CallerRunsPolicy() // 拒绝策略
        );
    }
}
```

### 7.3 超时控制

| 场景 | 超时时间 | 超时行为 |
|------|---------|---------|
| 单条查询 | 30s | 标记该条为 FAILURE，继续处理下一条 |
| 批量查询（≤50条） | 120s | 返回已完成的结果 + 超时未完成的标记为 FAILURE |
| 异步任务 | 30min | 标记任务为 FAILED，已完成的保留 |

---

## 8. 安全与风控

### 8.1 数量限制

| 限制项 | 阈值 | 说明 |
|--------|:---:|------|
| 单次请求 syxh 数量上限 | 200 | 防止内存溢出 |
| 同步模式上限 | 50 | 超过走异步 |
| 单用户并发任务数 | 3 | 防止资源独占 |
| 异步任务结果保留时间 | 24h | 过期自动清理 |

### 8.2 敏感信息处理

批量查询默认**不返回**敏感信息（出院记录、疾病诊断），与现有 `PatientController.filterSensitiveInfo()` 行为一致。如需返回，通过 `options.includeSensitiveInfo = true` 显式声明。

---

## 9. 待讨论问题

### 9.1 响应包装统一问题

当前 4 种响应格式是否需要统一为 `Result<T>`？特别是：
- `EmrDischargeRecordController` 使用 `ApiResponse<T>`（含 timestamp/duration），这是对外接口规范，是否保留？
- `CodingCompareController` 使用 `Map<String,Object>`，是否改造？

**建议**：
- 对内管理接口 → 统一 `Result<T>`
- 对外 OpenAPI（如 `EmrDischargeRecordController`）→ 保留 `ApiResponse<T>`
- `CodingCompareController` → 改造为 `Result<T>`

### 9.2 MedicalRecordController 重构问题

当前 `MedicalRecordController` 直接注入 Mapper，绕过了 Service 层。是否在本次批量改造中一并重构？

**建议**：单独提一个重构任务，不在本次批量改造中处理，避免改动范围过大。

### 9.3 批量操作的数据库连接池压力

批量 IN 查询（如 `WHERE SYXH IN (200个值)`）对数据库连接池有压力。是否需要：
- 限制 IN 子句的最大元素数（如 100）？
- 对超大批量自动拆分为多个 IN 查询？

**建议**：在 `extractBatchPatientData` 实现中内置分批逻辑（每批 100 个 syxh），对上层透明。

### 9.4 异步任务的持久化

异步任务状态当前设计为内存存储，服务重启后丢失。是否需要持久化到数据库或 Redis？

**建议**：首期内存存储即可，后续如有需要再接入 Redis。

---

## 10. 实施建议

### 10.1 分阶段实施

| 阶段 | 内容 | 预计改动 |
|:---:|------|---------|
| 第一阶段 | 新增通用组件（BatchOperationRequest/Result/ItemResult/TaskStatus） | 4 个新类 |
| 第二阶段 | PatientController 批量查询（同步 + 异步） | 1 个接口 + Service 层改造 |
| 第三阶段 | DiagnosisController 批量查询 | 1 个接口 + Service 层改造 |
| 第四阶段 | DischargeRecordController 批量生成 | 1 个接口 + 异步任务 |
| 第五阶段 | 响应格式统一（CodingCompareController 改造） | 接口签名变更 |

### 10.2 不影响现有接口

所有新增批量接口使用独立路径（`/batch` 后缀），**不修改任何现有接口的签名和行为**，确保向后兼容。

---

## 11. 文件变更清单

| 文件 | 操作 | 说明 |
|------|:---:|------|
| `common/BatchOperationRequest.java` | 新增 | 通用批量请求体 |
| `common/BatchOperationResult.java` | 新增 | 通用批量响应体 |
| `common/BatchItemResult.java` | 新增 | 单条批量结果 |
| `common/BatchTaskStatus.java` | 新增 | 异步任务状态 |
| `config/BatchOperationConfig.java` | 新增 | 批量操作线程池配置 |
| `controller/PatientController.java` | 修改 | 新增 `/batch`、`/batch/{taskId}` 接口 |
| `controller/DiagnosisController.java` | 修改 | 新增 `/batch` 接口 |
| `controller/DischargeRecordController.java` | 修改 | 新增 `/batch`、`/batch/{taskId}` 接口 |
| `controller/CodingCompareController.java` | 修改 | 响应格式统一为 `Result<T>` |
| `controller/MedicalRecordExportController.java` | 修改 | 新增 `/by-id-list` 接口 |
| `service/IPatientService.java` | 修改 | 新增 `batchGetPatients`、`submitBatchQueryTask`、`getBatchTaskStatus` |
| `service/impl/PatientServiceImpl.java` | 修改 | 实现批量查询逻辑 |
| `service/IDiagnosisService.java` | 修改 | 新增 `batchGetDiagnoses` |
| `service/impl/DiagnosisServiceImpl.java` | 修改 | 实现批量诊断查询 |
| `service/IDischargeRecordService.java` | 修改 | 新增 `submitBatchGenerateTask` |
| `service/impl/DischargeRecordServiceImpl.java` | 修改 | 实现批量生成逻辑 |