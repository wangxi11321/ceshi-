# IHospitalDataProvider 医院数据提供者接口设计方案

## 文档信息

| 项目 | 内容 |
|-----|------|
| 文档名称 | IHospitalDataProvider 接口设计方案 |
| 版本 | V1.0 |
| 创建日期 | 2026-05-13 |
| 作者 | 技术架构组 |
| 依赖文档 | TECHNICAL_PROPOSAL_REVIEW.md、HOSPITAL_DATA_INTEGRATION_SPEC.md |
| 状态 | 待评审 |

---

## 1. 设计背景与目标

### 1.1 背景

当前系统通过 `PatientDataSourceStrategy` 策略模式支持 JSON 文件和单一数据库两种数据源。随着平台需要接入多家医院，每家医院的 HIS 系统在数据库类型（SQL Server / MySQL / Oracle）、表结构、字段命名、接入方式（JDBC直连 / REST API / 文件导入）等方面存在显著差异，现有接口已无法满足多医院、多接入方式的扩展需求。

### 1.2 设计目标

| 目标 | 说明 |
|------|------|
| **多医院支持** | 同时管理多家医院的数据源，每家医院独立配置、独立连接 |
| **多接入方式** | 支持 JDBC 直连、REST API、文件导入三种接入方式，可平滑扩展 |
| **字段映射** | 将医院异构字段自动映射为平台标准字段（基于 `HOSPITAL_DATA_INTEGRATION_SPEC.md`） |
| **数据校验** | 对提取的数据进行完整性、一致性、格式正确性校验 |
| **错误可恢复** | 提供分级错误信息和恢复建议，支持自动重试 |
| **向后兼容** | 与现有 `PatientDataSourceStrategy` 体系共存，渐进式迁移 |

### 1.3 与现有架构的关系

```
现有架构                              扩展后架构
─────────                            ─────────
PatientDataSourceStrategy           IHospitalDataProvider (新)
    ├── JsonPatientDS                  ├── JdbcDataProvider
    └── DatabasePatientDS              ├── ApiDataProvider
                                       └── FileDataProvider
                                       
PatientDataSourceStrategyManager    HospitalDataProviderManager (新)
    └── 单例管理                          └── 多医院实例管理 + 连接池
                                       
PatientServiceImpl                  HospitalDataServiceImpl (新)
    └── 委托策略查询                      └── 委托Provider提取 + 字段映射 + 校验
```

**迁移策略**：现有 `PatientDataSourceStrategy` 保持不变，新增 `IHospitalDataProvider` 作为独立体系运行。`PatientServiceImpl` 中新增 `HospitalDataProvider` 调用分支，通过配置开关控制使用新旧体系。

---

## 2. 核心接口定义

### 2.1 IHospitalDataProvider 接口

```java
package com.medical.record.platform.provider;

import com.medical.record.platform.model.*;
import com.medical.record.platform.exception.DataProviderException;

import java.util.List;
import java.util.Map;

/**
 * 医院数据提供者接口
 *
 * <p>核心设计原则：
 * <ul>
 *   <li>策略模式：每种接入方式（JDBC/API/File）对应一个实现类</li>
 *   <li>生命周期管理：initialize → extract → close 三段式生命周期</li>
 *   <li>数据标准化：原始数据通过字段映射引擎转换为平台标准格式</li>
 *   <li>错误分级：区分可恢复错误与不可恢复错误，提供恢复建议</li>
 * </ul>
 *
 * <p>使用示例：
 * <pre>{@code
 * IHospitalDataProvider provider = new JdbcDataProvider();
 * provider.initialize(config);
 * ConnectionTestResult testResult = provider.testConnection();
 * if (testResult.isSuccess()) {
 *     RawPatientData data = provider.extractPatientData("202401150001");
 * }
 * provider.close();
 * }</pre>
 *
 * @author 技术架构组
 * @version 1.0.0
 * @see JdbcDataProvider
 * @see ApiDataProvider
 * @see FileDataProvider
 */
public interface IHospitalDataProvider {

    // ==================== 生命周期管理 ====================

    /**
     * 初始化数据提供者
     *
     * <p>执行连接建立、资源分配等初始化操作。调用方必须在调用任何数据提取方法前
     * 先调用此方法。重复调用时，实现类应先关闭已有资源再重新初始化。
     *
     * @param config 数据源配置（包含连接信息、字段映射、校验规则等）
     * @throws DataProviderException 初始化失败时抛出（如连接超时、配置无效）
     */
    void initialize(HospitalDataSourceConfig config) throws DataProviderException;

    /**
     * 关闭数据提供者，释放所有资源
     *
     * <p>关闭后该实例不可再使用，需重新调用 initialize 才能恢复。
     * 实现类必须确保幂等性——重复调用 close 不会抛出异常。
     */
    void close();

    /**
     * 判断数据提供者是否已初始化并就绪
     *
     * @return true 表示已初始化且连接正常
     */
    boolean isReady();

    // ==================== 元信息查询 ====================

    /**
     * 获取提供者类型标识
     *
     * @return 类型标识，如 "jdbc"、"rest_api"、"file"
     */
    String getProviderType();

    /**
     * 获取当前关联的医院编码
     *
     * @return 医院编码，未初始化时返回 null
     */
    String getHospitalCode();

    /**
     * 获取数据源中可用的表/视图列表
     *
     * <p>用于配置向导中展示医院数据库结构，帮助用户选择正确的表。
     *
     * @return 表信息列表（表名、类型、备注等）
     * @throws DataProviderException 查询失败时抛出
     */
    List<TableInfo> getAvailableTables() throws DataProviderException;

    /**
     * 获取指定表的字段列表
     *
     * <p>用于字段映射配置时展示医院表的字段结构。
     *
     * @param tableName 表名或视图名
     * @return 字段信息列表（字段名、类型、长度、是否可空等）
     * @throws DataProviderException 查询失败或表不存在时抛出
     */
    List<FieldInfo> getTableFields(String tableName) throws DataProviderException;

    // ==================== 连接测试 ====================

    /**
     * 测试数据源连接是否可用
     *
     * <p>执行轻量级连接测试（如 SELECT 1），验证网络连通性和认证信息。
     * 此方法不会修改任何数据。
     *
     * @return 连接测试结果（含耗时、错误详情、恢复建议）
     */
    ConnectionTestResult testConnection();

    // ==================== 数据提取 ====================

    /**
     * 提取单个患者的全部医疗数据
     *
     * <p>根据配置的字段映射规则，从医院数据源中提取指定患者的：
     * <ul>
     *   <li>患者基本信息（PATIENTS）</li>
     *   <li>诊断信息（DIAGNOSIS）</li>
     *   <li>手术操作（PROCEDURES）</li>
     *   <li>电子病历（EMR_RECORD）</li>
     *   <li>医嘱信息（MEDICAL_ORDERS）</li>
     *   <li>检查报告（RIS_RESULTS）</li>
     *   <li>检验结果（EXAM_RESULT）</li>
     *   <li>病理报告（PATHOLOGY_REPORT）</li>
     *   <li>心电图（ECG_RESULT）</li>
     *   <li>未归档手术（UNCATEGORIZED_SURGERIES）</li>
     * </ul>
     *
     * <p>返回的 RawPatientData 中，字段名已通过映射引擎转换为平台标准字段名，
     * 但数据类型仍为原始类型（均为 String），后续由 DataQualityValidator 校验。
     *
     * @param syxh 首页序号（患者当次就诊唯一标识）
     * @return 标准化后的患者原始数据容器
     * @throws DataProviderException 数据提取失败时抛出
     */
    RawPatientData extractPatientData(String syxh) throws DataProviderException;

    /**
     * 批量提取多个患者的医疗数据
     *
     * <p>实现类应尽可能使用批量查询优化性能（如 IN 查询），而非逐条调用
     * extractPatientData。对于不支持批量查询的数据源（如 REST API），
     * 可降级为并发逐条查询。
     *
     * @param syxhList 首页序号列表
     * @return 患者数据列表，顺序与输入一致
     * @throws DataProviderException 批量提取失败时抛出
     */
    List<RawPatientData> extractBatchPatientData(List<String> syxhList) throws DataProviderException;

    /**
     * 提取指定数据类型的单表数据
     *
     * <p>用于按需提取场景（如仅需诊断数据），避免全量提取的性能开销。
     *
     * @param syxh      首页序号
     * @param tableType 数据类型（对应 DataTableType 枚举）
     * @return 单表原始数据（字段名已标准化）
     * @throws DataProviderException 提取失败时抛出
     */
    RawTableData extractTableData(String syxh, DataTableType tableType) throws DataProviderException;

    // ==================== 数据校验 ====================

    /**
     * 对已提取的患者数据执行质量校验
     *
     * <p>校验内容包括：
     * <ul>
     *   <li>必填字段完整性</li>
     *   <li>日期格式正确性</li>
     *   <li>枚举值合法性（如性别仅允许"男"/"女"）</li>
     *   <li>ICD编码格式校验</li>
     *   <li>数据逻辑一致性（如出院日期≥入院日期）</li>
     * </ul>
     *
     * @param data 待校验的患者数据
     * @return 校验报告（含通过/失败状态、逐字段错误详情）
     */
    ValidationReport validateData(RawPatientData data);

    // ==================== 统计信息 ====================

    /**
     * 获取数据提供者的运行统计信息
     *
     * @return 统计信息（查询次数、平均耗时、错误次数等）
     */
    ProviderStatistics getStatistics();
}
```

### 2.2 接口方法分类说明

| 分类 | 方法 | 职责 |
|------|------|------|
| **生命周期** | `initialize` / `close` / `isReady` | 管理数据源连接的全生命周期 |
| **元信息** | `getProviderType` / `getHospitalCode` / `getAvailableTables` / `getTableFields` | 提供数据源结构信息，支撑配置向导 |
| **连接测试** | `testConnection` | 验证连接可用性，轻量级操作 |
| **数据提取** | `extractPatientData` / `extractBatchPatientData` / `extractTableData` | 核心业务——从医院数据源提取并标准化数据 |
| **数据校验** | `validateData` | 对提取结果进行质量校验 |
| **统计监控** | `getStatistics` | 提供运行指标，支撑运维监控 |

---

## 3. 数据模型定义

### 3.1 HospitalDataSourceConfig（数据源配置）

```java
package com.medical.record.platform.model;

import java.util.List;
import java.util.Map;

/**
 * 医院数据源配置
 *
 * <p>包含连接信息、字段映射规则、数据校验规则等完整配置。
 * 一份配置对应一家医院的一个接入方式。
 */
public class HospitalDataSourceConfig {

    /** 医院编码（唯一标识） */
    private String hospitalCode;

    /** 医院名称 */
    private String hospitalName;

    /** 接入方式：jdbc / rest_api / file */
    private String providerType;

    // ---- JDBC 直连配置 ----
    /** 数据库类型：mysql / sqlserver / oracle */
    private String databaseType;
    /** JDBC 连接 URL */
    private String jdbcUrl;
    /** 数据库用户名 */
    private String username;
    /** 数据库密码（加密存储） */
    private String password;
    /** 驱动类名 */
    private String driverClassName;

    // ---- REST API 配置 ----
    /** API 基础 URL */
    private String apiBaseUrl;
    /** 认证 Token */
    private String apiToken;
    /** 单次请求超时（秒） */
    private int apiTimeout;

    // ---- 文件导入配置 ----
    /** 文件根目录路径 */
    private String fileBasePath;
    /** 文件编码 */
    private String fileEncoding;

    // ---- 通用配置 ----
    /** 连接超时（秒） */
    private int connectionTimeout;
    /** 查询超时（秒） */
    private int queryTimeout;
    /** 最大重试次数 */
    private int maxRetries;
    /** 重试间隔（毫秒） */
    private long retryDelayMs;

    /** 表级映射配置（平台标准表 → 医院实际表） */
    private List<TableMappingConfig> tableMappings;

    /** 全局转换规则（如日期格式统一转换） */
    private List<TransformRule> globalTransformRules;

    // getters / setters 省略
}
```

### 3.2 TableMappingConfig（表映射配置）

```java
package com.medical.record.platform.model;

import java.util.List;

/**
 * 表级映射配置
 *
 * <p>定义一张平台标准表与医院实际表/视图的对应关系及字段映射。
 */
public class TableMappingConfig {

    /** 平台标准表名（如 "PATIENTS"） */
    private String platformTable;

    /** 医院实际表名或视图名 */
    private String hospitalTable;

    /** 是否使用视图（true=视图, false=基表） */
    private boolean useView;

    /** 数据表类型枚举 */
    private DataTableType tableType;

    /** 额外过滤条件（如 "yzzt = 2"） */
    private String filterCondition;

    /** 字段级映射列表 */
    private List<FieldMappingConfig> fieldMappings;

    // getters / setters 省略
}
```

### 3.3 FieldMappingConfig（字段映射配置）

```java
package com.medical.record.platform.model;

/**
 * 字段级映射配置
 *
 * <p>定义平台标准字段与医院实际字段的对应关系及转换规则。
 */
public class FieldMappingConfig {

    /** 平台标准字段名（如 "SYXH"） */
    private String platformField;

    /** 医院实际字段名（如 "PATIENT_ID"） */
    private String hospitalField;

    /** 字段数据类型：string / date / number / text */
    private String fieldType;

    /** 是否必填 */
    private boolean required;

    /** 默认值（当医院字段为 NULL 时使用） */
    private String defaultValue;

    /** 转换规则列表（如日期格式转换、字典映射等） */
    private List<TransformRule> transformRules;

    /** 字段说明 */
    private String description;

    // getters / setters 省略
}
```

### 3.4 TransformRule（转换规则）

```java
package com.medical.record.platform.model;

import java.util.Map;

/**
 * 数据转换规则
 *
 * <p>支持三种转换类型：
 * <ul>
 *   <li>FORMAT：格式转换（如日期 yyyyMMdd → yyyy-MM-dd）</li>
 *   <li>DICT：字典映射（如 1→男, 2→女）</li>
 *   <li>EXPRESSION：表达式计算（如年龄=当前年份-出生年份）</li>
 * </ul>
 */
public class TransformRule {

    /** 规则类型：FORMAT / DICT / EXPRESSION */
    private String ruleType;

    /** 源格式模式（FORMAT类型使用，如 "yyyyMMdd"） */
    private String sourcePattern;

    /** 目标格式模式（FORMAT类型使用，如 "yyyy-MM-dd"） */
    private String targetPattern;

    /** 字典映射表（DICT类型使用，如 {"1":"男", "2":"女"}） */
    private Map<String, String> dictMapping;

    /** 表达式（EXPRESSION类型使用） */
    private String expression;

    /** 规则描述 */
    private String description;

    // getters / setters 省略
}
```

### 3.5 RawPatientData（标准化患者原始数据）

```java
package com.medical.record.platform.model;

import java.util.List;
import java.util.Map;

/**
 * 标准化患者原始数据容器
 *
 * <p>字段名已通过映射引擎转换为平台标准字段名，但值仍为原始字符串类型。
 * 后续由 DataQualityValidator 进行类型校验和格式校验。
 *
 * <p>与现有 MedicalRecordDataContainer 的区别：
 * <ul>
 *   <li>MedicalRecordDataContainer：存储已解析的强类型实体对象</li>
 *   <li>RawPatientData：存储标准化后的原始字符串数据，尚未解析为实体</li>
 * </ul>
 */
public class RawPatientData {

    /** 首页序号 */
    private String syxh;

    /** 患者基本信息（单条记录，Map<标准字段名, 原始值>） */
    private Map<String, String> patientInfo;

    /** 诊断信息列表 */
    private List<Map<String, String>> diagnosisList;

    /** 手术操作列表 */
    private List<Map<String, String>> proceduresList;

    /** 电子病历列表 */
    private List<Map<String, String>> emrRecordsList;

    /** 医嘱信息列表 */
    private List<Map<String, String>> medicalOrdersList;

    /** 检查报告列表 */
    private List<Map<String, String>> risReportsList;

    /** 病理报告列表 */
    private List<Map<String, String>> pathologyReportsList;

    /** 检验结果列表 */
    private List<Map<String, String>> examResultsList;

    /** 心电图结果列表 */
    private List<Map<String, String>> ecgResultsList;

    /** 未归档手术列表 */
    private List<Map<String, String>> uncategorizedSurgeriesList;

    /** 数据提取耗时（毫秒） */
    private long extractionDurationMs;

    /** 各表数据量统计 */
    private Map<String, Integer> recordCounts;

    /**
     * 判断是否所有数据列表均为空
     */
    public boolean isEmpty() {
        return (diagnosisList == null || diagnosisList.isEmpty())
            && (proceduresList == null || proceduresList.isEmpty())
            && (emrRecordsList == null || emrRecordsList.isEmpty())
            && (medicalOrdersList == null || medicalOrdersList.isEmpty())
            && (risReportsList == null || risReportsList.isEmpty())
            && (pathologyReportsList == null || pathologyReportsList.isEmpty())
            && (examResultsList == null || examResultsList.isEmpty())
            && (ecgResultsList == null || ecgResultsList.isEmpty())
            && (uncategorizedSurgeriesList == null || uncategorizedSurgeriesList.isEmpty());
    }

    // getters / setters 省略
}
```

### 3.6 RawTableData（单表原始数据）

```java
package com.medical.record.platform.model;

import java.util.List;
import java.util.Map;

/**
 * 单表标准化原始数据
 *
 * <p>用于按需提取场景，仅包含指定类型的数据。
 */
public class RawTableData {

    /** 首页序号 */
    private String syxh;

    /** 数据表类型 */
    private DataTableType tableType;

    /** 数据行列表（每行为 Map<标准字段名, 原始值>） */
    private List<Map<String, String>> rows;

    /** 数据行数 */
    private int rowCount;

    // getters / setters 省略
}
```

### 3.7 DataTableType（数据表类型枚举）

```java
package com.medical.record.platform.model;

/**
 * 平台标准数据表类型枚举
 *
 * <p>与 HOSPITAL_DATA_INTEGRATION_SPEC.md 中定义的10张表一一对应。
 */
public enum DataTableType {

    /** 患者基本信息表 */
    PATIENTS("PATIENTS", "患者基本信息表", true),

    /** 诊断信息表 */
    DIAGNOSIS("DIAGNOSIS", "诊断信息表", true),

    /** 手术操作表 */
    PROCEDURES("PROCEDURES", "手术操作表", true),

    /** 电子病历表 */
    EMR_RECORD("EMR_RECORD", "电子病历表", true),

    /** 医嘱信息表 */
    MEDICAL_ORDERS("MEDICAL_ORDERS", "医嘱信息表", true),

    /** 检查报告表 */
    RIS_RESULTS("RIS_RESULTS", "检查报告表", true),

    /** 检验结果表 */
    EXAM_RESULT("EXAM_RESULT", "检验结果表", true),

    /** 病理报告表 */
    PATHOLOGY_REPORT("PATHOLOGY_REPORT", "病理报告表", true),

    /** 心电图结果表 */
    ECG_RESULT("ECG_RESULT", "心电图结果表", true),

    /** 未归档手术表 */
    UNCATEGORIZED_SURGERIES("UNCATEGORIZED_SURGERIES", "未归档手术表", false);

    private final String tableName;
    private final String description;
    private final boolean required;

    DataTableType(String tableName, String description, boolean required) {
        this.tableName = tableName;
        this.description = description;
        this.required = required;
    }

    public String getTableName() { return tableName; }
    public String getDescription() { return description; }
    public boolean isRequired() { return required; }
}
```

### 3.8 TableInfo / FieldInfo（元信息模型）

```java
package com.medical.record.platform.model;

import java.util.List;

/**
 * 数据库表/视图信息
 */
public class TableInfo {

    /** 表名 */
    private String tableName;

    /** 表类型：TABLE / VIEW */
    private String tableType;

    /** 表备注 */
    private String remark;

    /** 字段列表 */
    private List<FieldInfo> fields;

    // getters / setters 省略
}

/**
 * 数据库字段信息
 */
public class FieldInfo {

    /** 字段名 */
    private String fieldName;

    /** 字段数据类型（JDBC类型名） */
    private String dataType;

    /** 字段长度 */
    private int columnSize;

    /** 是否可为 NULL */
    private boolean nullable;

    /** 是否为主键 */
    private boolean primaryKey;

    /** 默认值 */
    private String defaultValue;

    /** 字段备注 */
    private String remark;

    // getters / setters 省略
}
```

### 3.9 ConnectionTestResult（连接测试结果）

```java
package com.medical.record.platform.model;

/**
 * 连接测试结果
 */
public class ConnectionTestResult {

    /** 测试是否成功 */
    private boolean success;

    /** 测试耗时（毫秒） */
    private long durationMs;

    /** 数据库版本信息（成功时） */
    private String databaseVersion;

    /** 错误码（失败时） */
    private String errorCode;

    /** 错误描述（失败时） */
    private String errorMessage;

    /** 错误详情（失败时，含堆栈摘要） */
    private String errorDetail;

    /** 恢复建议 */
    private String recoverySuggestion;

    /** 是否可重试 */
    private boolean retryable;

    // 工厂方法
    public static ConnectionTestResult success(long durationMs, String dbVersion) {
        ConnectionTestResult r = new ConnectionTestResult();
        r.success = true;
        r.durationMs = durationMs;
        r.databaseVersion = dbVersion;
        return r;
    }

    public static ConnectionTestResult failure(String errorCode, String errorMessage,
                                                String errorDetail, String recoverySuggestion,
                                                boolean retryable) {
        ConnectionTestResult r = new ConnectionTestResult();
        r.success = false;
        r.errorCode = errorCode;
        r.errorMessage = errorMessage;
        r.errorDetail = errorDetail;
        r.recoverySuggestion = recoverySuggestion;
        r.retryable = retryable;
        return r;
    }

    // getters 省略
}
```

### 3.10 ValidationReport（数据校验报告）

```java
package com.medical.record.platform.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据质量校验报告
 */
public class ValidationReport {

    /** 校验是否全部通过 */
    private boolean passed;

    /** 校验总项数 */
    private int totalChecks;

    /** 通过项数 */
    private int passedChecks;

    /** 警告项数 */
    private int warningChecks;

    /** 错误项数 */
    private int errorChecks;

    /** 逐项校验结果 */
    private List<ValidationItem> items = new ArrayList<>();

    /**
     * 添加校验项
     */
    public void addItem(ValidationItem item) {
        items.add(item);
        totalChecks++;
        switch (item.getLevel()) {
            case PASS:  passedChecks++; break;
            case WARN:  warningChecks++; break;
            case ERROR: errorChecks++; break;
        }
    }

    /**
     * 汇总校验结果
     */
    public void summarize() {
        this.passed = (errorChecks == 0);
    }

    // getters 省略
}

/**
 * 单条校验结果项
 */
class ValidationItem {

    public enum Level { PASS, WARN, ERROR }

    /** 校验级别 */
    private Level level;

    /** 所属数据表 */
    private String tableName;

    /** 所属字段 */
    private String fieldName;

    /** 校验规则描述 */
    private String rule;

    /** 实际值 */
    private String actualValue;

    /** 期望值/规则 */
    private String expectedValue;

    /** 错误消息 */
    private String message;

    // getters / setters 省略
}
```

### 3.11 ProviderStatistics（运行统计）

```java
package com.medical.record.platform.model;

import java.time.LocalDateTime;

/**
 * 数据提供者运行统计
 */
public class ProviderStatistics {

    /** 医院编码 */
    private String hospitalCode;

    /** 提供者类型 */
    private String providerType;

    /** 初始化时间 */
    private LocalDateTime initTime;

    /** 总查询次数 */
    private long totalQueries;

    /** 成功查询次数 */
    private long successQueries;

    /** 失败查询次数 */
    private long failedQueries;

    /** 平均查询耗时（毫秒） */
    private long avgQueryDurationMs;

    /** 最后一次查询时间 */
    private LocalDateTime lastQueryTime;

    /** 最后一次错误信息 */
    private String lastErrorMessage;

    /** 当前连接状态 */
    private boolean connected;

    // getters / setters 省略
}
```

---

## 4. 错误处理机制

### 4.1 异常体系设计

```
RuntimeException
    └── DataProviderException (平台自定义基类)
            ├── ConnectionException         连接异常（可重试）
            │     ├── ConnectionTimeoutException
            │     └── AuthenticationException
            ├── DataExtractionException     数据提取异常
            │     ├── PatientNotFoundException
            │     ├── TableNotFoundException
            │     └── FieldMappingException
            ├── ValidationException         数据校验异常
            └── ConfigurationException      配置异常（不可重试）
```

### 4.2 DataProviderException 基类

```java
package com.medical.record.platform.exception;

/**
 * 数据提供者异常基类
 *
 * <p>所有数据提供者抛出的异常均继承此类，便于上层统一捕获和处理。
 * 包含错误码、恢复建议、是否可重试等关键信息。
 */
public class DataProviderException extends RuntimeException {

    /** 错误码（如 "CONN_TIMEOUT"、"PATIENT_NOT_FOUND"） */
    private final String errorCode;

    /** 医院编码 */
    private final String hospitalCode;

    /** 是否可重试 */
    private final boolean retryable;

    /** 建议重试间隔（毫秒） */
    private final long retryDelayMs;

    /** 恢复建议 */
    private final String recoverySuggestion;

    public DataProviderException(String errorCode, String message,
                                  String hospitalCode, boolean retryable,
                                  long retryDelayMs, String recoverySuggestion) {
        super(message);
        this.errorCode = errorCode;
        this.hospitalCode = hospitalCode;
        this.retryable = retryable;
        this.retryDelayMs = retryDelayMs;
        this.recoverySuggestion = recoverySuggestion;
    }

    public DataProviderException(String errorCode, String message,
                                  String hospitalCode, boolean retryable,
                                  long retryDelayMs, String recoverySuggestion,
                                  Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.hospitalCode = hospitalCode;
        this.retryable = retryable;
        this.retryDelayMs = retryDelayMs;
        this.recoverySuggestion = recoverySuggestion;
    }

    // getters
    public String getErrorCode() { return errorCode; }
    public String getHospitalCode() { return hospitalCode; }
    public boolean isRetryable() { return retryable; }
    public long getRetryDelayMs() { return retryDelayMs; }
    public String getRecoverySuggestion() { return recoverySuggestion; }
}
```

### 4.3 具体异常类

```java
// ---- 连接异常（可重试） ----

/** 连接超时异常 */
public class ConnectionTimeoutException extends DataProviderException {
    public ConnectionTimeoutException(String hospitalCode, String detail) {
        super("CONN_TIMEOUT", "连接超时: " + detail, hospitalCode,
              true, 5000, "请检查网络连通性和防火墙规则，确认数据库地址和端口可访问");
    }
}

/** 认证失败异常 */
public class AuthenticationException extends DataProviderException {
    public AuthenticationException(String hospitalCode, String detail) {
        super("AUTH_FAILED", "认证失败: " + detail, hospitalCode,
              false, 0, "请检查数据库用户名和密码是否正确，确认账号未被锁定");
    }
}

// ---- 数据提取异常 ----

/** 患者未找到异常 */
public class PatientNotFoundException extends DataProviderException {
    public PatientNotFoundException(String hospitalCode, String syxh) {
        super("PATIENT_NOT_FOUND", "未找到患者数据，SYXH=" + syxh, hospitalCode,
              false, 0, "请确认该首页序号在HIS系统中存在，且数据未被归档或删除");
    }
}

/** 数据表未找到异常 */
public class TableNotFoundException extends DataProviderException {
    public TableNotFoundException(String hospitalCode, String tableName) {
        super("TABLE_NOT_FOUND", "数据表不存在: " + tableName, hospitalCode,
              false, 0, "请检查表名拼写和大小写，确认该表在当前数据库中存在。"
                       + "如使用视图，请确认视图已创建且当前用户有查询权限");
    }
}

/** 字段映射异常 */
public class FieldMappingException extends DataProviderException {
    public FieldMappingException(String hospitalCode, String platformField, String detail) {
        super("FIELD_MAPPING_ERROR",
              "字段映射失败，平台字段=" + platformField + ": " + detail,
              hospitalCode, false, 0,
              "请检查字段映射配置，确认医院字段名与平台标准字段名的对应关系正确");
    }
}

// ---- 配置异常（不可重试） ----

/** 配置无效异常 */
public class ConfigurationException extends DataProviderException {
    public ConfigurationException(String hospitalCode, String detail) {
        super("CONFIG_INVALID", "配置无效: " + detail, hospitalCode,
              false, 0, "请检查数据源配置的完整性和正确性，确保所有必填项均已填写");
    }
}
```

### 4.4 错误码规范

| 错误码 | HTTP状态码 | 含义 | 可重试 | 恢复建议 |
|--------|-----------|------|--------|---------|
| `CONN_TIMEOUT` | 504 | 连接超时 | 是 | 检查网络和防火墙 |
| `CONN_REFUSED` | 502 | 连接被拒绝 | 是 | 确认数据库服务运行中 |
| `AUTH_FAILED` | 401 | 认证失败 | 否 | 检查用户名密码 |
| `PATIENT_NOT_FOUND` | 404 | 患者不存在 | 否 | 确认SYXH正确 |
| `TABLE_NOT_FOUND` | 404 | 数据表不存在 | 否 | 检查表名拼写 |
| `FIELD_MAPPING_ERROR` | 422 | 字段映射失败 | 否 | 检查映射配置 |
| `CONFIG_INVALID` | 400 | 配置无效 | 否 | 检查配置完整性 |
| `DATA_FORMAT_ERROR` | 422 | 数据格式错误 | 否 | 检查源数据格式 |
| `QUERY_TIMEOUT` | 504 | 查询超时 | 是 | 优化SQL或增加超时时间 |
| `UNKNOWN_ERROR` | 500 | 未知错误 | 否 | 联系技术支持 |

### 4.5 全局异常处理

```java
package com.medical.record.platform.exception;

import com.medical.record.common.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 平台模块全局异常处理器
 *
 * <p>将 DataProviderException 及其子类转换为统一的 ApiResponse 格式，
 * 与现有 GlobalExceptionHandler 互补（现有处理器继续处理通用异常）。
 */
@RestControllerAdvice(basePackages = "com.medical.record.platform")
public class PlatformExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(PlatformExceptionHandler.class);

    @ExceptionHandler(ConnectionTimeoutException.class)
    public ResponseEntity<ApiResponse<Void>> handleConnectionTimeout(ConnectionTimeoutException e) {
        logger.error("[{}] 连接超时: {}", e.getHospitalCode(), e.getMessage());
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                .body(ApiResponse.gatewayTimeout(e.getRecoverySuggestion()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException e) {
        logger.warn("[{}] 认证失败: {}", e.getHospitalCode(), e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.unauthorized(e.getRecoverySuggestion()));
    }

    @ExceptionHandler(PatientNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handlePatientNotFound(PatientNotFoundException e) {
        logger.warn("[{}] 患者未找到: {}", e.getHospitalCode(), e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.notFound(e.getRecoverySuggestion()));
    }

    @ExceptionHandler(ConfigurationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConfigInvalid(ConfigurationException e) {
        logger.error("[{}] 配置无效: {}", e.getHospitalCode(), e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.badRequest(e.getRecoverySuggestion()));
    }

    @ExceptionHandler(DataProviderException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataProvider(DataProviderException e) {
        logger.error("[{}] 数据提供者异常 [{}]: {}",
                e.getHospitalCode(), e.getErrorCode(), e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(e.getRecoverySuggestion()));
    }
}
```

---

## 5. 提供者管理器设计

### 5.1 HospitalDataProviderManager

```java
package com.medical.record.platform.provider;

import com.medical.record.platform.exception.ConfigurationException;
import com.medical.record.platform.exception.DataProviderException;
import com.medical.record.platform.model.HospitalDataSourceConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 医院数据提供者管理器
 *
 * <p>核心职责：
 * <ul>
 *   <li>管理多家医院的数据提供者实例（每医院一个实例）</li>
 *   <li>提供者实例的创建、初始化、缓存、销毁</li>
 *   <li>根据医院编码路由到对应的提供者</li>
 * </ul>
 *
 * <p>设计参考：现有 PatientDataSourceStrategyManager（单例管理 → 多实例管理）
 *
 * <p>线程安全：使用 ConcurrentHashMap 保证并发访问安全
 */
@Component
public class HospitalDataProviderManager {

    private static final Logger logger = LoggerFactory.getLogger(HospitalDataProviderManager.class);

    /** 医院编码 → 数据提供者实例 */
    private final Map<String, IHospitalDataProvider> providerCache = new ConcurrentHashMap<>();

    /** 医院编码 → 数据源配置 */
    private final Map<String, HospitalDataSourceConfig> configCache = new ConcurrentHashMap<>();

    /**
     * 注册（或更新）一家医院的数据提供者
     *
     * <p>如果该医院已有提供者实例，先关闭旧实例再创建新实例。
     *
     * @param config 医院数据源配置
     * @throws DataProviderException 初始化失败时抛出
     */
    public void registerProvider(HospitalDataSourceConfig config) throws DataProviderException {
        String hospitalCode = config.getHospitalCode();

        // 关闭已有实例
        IHospitalDataProvider existing = providerCache.remove(hospitalCode);
        if (existing != null) {
            safeClose(existing);
        }

        // 创建新实例
        IHospitalDataProvider provider = createProvider(config.getProviderType());
        provider.initialize(config);

        providerCache.put(hospitalCode, provider);
        configCache.put(hospitalCode, config);
        logger.info("医院 [{}] 数据提供者注册成功，类型={}", hospitalCode, config.getProviderType());
    }

    /**
     * 获取指定医院的提供者
     *
     * @param hospitalCode 医院编码
     * @return 数据提供者实例
     * @throws ConfigurationException 医院未注册时抛出
     */
    public IHospitalDataProvider getProvider(String hospitalCode) {
        IHospitalDataProvider provider = providerCache.get(hospitalCode);
        if (provider == null) {
            throw new ConfigurationException(hospitalCode, "医院未注册: " + hospitalCode);
        }
        if (!provider.isReady()) {
            throw new ConfigurationException(hospitalCode, "医院数据提供者未就绪: " + hospitalCode);
        }
        return provider;
    }

    /**
     * 移除指定医院的提供者
     */
    public void removeProvider(String hospitalCode) {
        IHospitalDataProvider provider = providerCache.remove(hospitalCode);
        configCache.remove(hospitalCode);
        if (provider != null) {
            safeClose(provider);
        }
        logger.info("医院 [{}] 数据提供者已移除", hospitalCode);
    }

    /**
     * 获取所有已注册的医院编码
     */
    public java.util.Set<String> getRegisteredHospitals() {
        return providerCache.keySet();
    }

    /**
     * 检查医院是否已注册
     */
    public boolean isRegistered(String hospitalCode) {
        return providerCache.containsKey(hospitalCode);
    }

    /**
     * 关闭所有提供者（应用关闭时调用）
     */
    public void shutdownAll() {
        providerCache.forEach((code, provider) -> {
            safeClose(provider);
            logger.info("医院 [{}] 数据提供者已关闭", code);
        });
        providerCache.clear();
        configCache.clear();
    }

    // ---- 私有方法 ----

    /** 根据类型创建提供者实例 */
    private IHospitalDataProvider createProvider(String providerType) {
        switch (providerType.toLowerCase()) {
            case "jdbc":
                return new JdbcDataProvider();
            case "rest_api":
                return new ApiDataProvider();
            case "file":
                return new FileDataProvider();
            default:
                throw new ConfigurationException(null,
                        "不支持的数据源类型: " + providerType + "，支持的类型: jdbc, rest_api, file");
        }
    }

    /** 安全关闭提供者（忽略异常） */
    private void safeClose(IHospitalDataProvider provider) {
        try {
            provider.close();
        } catch (Exception e) {
            logger.warn("关闭数据提供者时发生异常: {}", e.getMessage());
        }
    }
}
```

---

## 6. 扩展性设计

### 6.1 新增接入方式

只需实现 `IHospitalDataProvider` 接口并注册到 `HospitalDataProviderManager`：

```java
// 示例：新增 WebSocket 实时数据接入
public class WebSocketDataProvider implements IHospitalDataProvider {
    @Override
    public String getProviderType() { return "websocket"; }
    // ... 实现其他方法
}

// 在 HospitalDataProviderManager.createProvider() 中新增分支：
case "websocket":
    return new WebSocketDataProvider();
```

### 6.2 新增数据表类型

在 `DataTableType` 枚举中新增值即可，无需修改接口：

```java
// 示例：新增"护理记录表"
NURSING_RECORD("NURSING_RECORD", "护理记录表", false),
```

### 6.3 新增转换规则类型

在 `TransformRule.ruleType` 中新增类型，由 `FieldMappingEngine` 统一调度：

```java
// 示例：新增"正则提取"规则
case "REGEX":
    return regexExtractor.extract(value, rule.getSourcePattern());
```

### 6.4 与现有 PatientDataSourceStrategy 的桥接

```java
/**
 * 桥接适配器：将 IHospitalDataProvider 适配为 PatientDataSourceStrategy
 *
 * <p>使现有 PatientServiceImpl 可以透明地使用新的 HospitalDataProvider 体系。
 */
@Component
public class HospitalDataProviderAdapter implements PatientDataSourceStrategy {

    @Autowired
    private HospitalDataProviderManager providerManager;

    @Override
    public String getSourceType() {
        return "hospital_provider";
    }

    @Override
    public CaseCoding getPatientBySyxh(String syxh) throws IOException {
        // 从配置中获取当前活跃的医院编码
        String hospitalCode = getActiveHospitalCode();
        IHospitalDataProvider provider = providerManager.getProvider(hospitalCode);

        RawPatientData rawData = provider.extractPatientData(syxh);
        // 将 RawPatientData 转换为 CaseCoding（复用现有 PatientDataConverter）
        return patientDataConverter.convert(rawData);
    }
    // ... 其他方法类似
}
```

---

## 7. 数据流设计

```
┌─────────────────────────────────────────────────────────────────────┐
│                        HospitalDataProviderManager                   │
│  ┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐   │
│  │  hospital_001    │  │  hospital_002    │  │  hospital_003    │   │
│  │  (SQL Server)    │  │  (MySQL)         │  │  (REST API)      │   │
│  └────────┬─────────┘  └────────┬─────────┘  └────────┬─────────┘   │
│           │                     │                     │              │
│           ▼                     ▼                     ▼              │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │                    IHospitalDataProvider                      │    │
│  │                                                              │    │
│  │  1. 接收 SYXH                                                │    │
│  │  2. 根据 TableMappingConfig 确定要查询的医院表                 │    │
│  │  3. 根据 FieldMappingConfig 构建 SELECT 语句                  │    │
│  │  4. 执行查询，获取原始数据                                     │    │
│  │  5. 执行字段名映射（hospital_field → platform_field）          │    │
│  │  6. 执行转换规则（日期格式、字典映射等）                        │    │
│  │  7. 组装 RawPatientData                                      │    │
│  └──────────────────────────┬──────────────────────────────────┘    │
│                             │                                       │
│                             ▼                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │                    DataQualityValidator                       │    │
│  │  • 必填字段检查    • 日期格式校验    • 枚举值校验              │    │
│  │  • ICD编码格式    • 数据逻辑一致性   • 输出 ValidationReport   │    │
│  └──────────────────────────┬──────────────────────────────────┘    │
│                             │                                       │
│                             ▼                                       │
│                      RawPatientData                                 │
│                      (标准化后的原始数据)                             │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 8. 与现有系统的集成方案

### 8.1 包结构

```
src/main/java/com/medical/record/
├── platform/                          # 【新增】开放平台模块
│   ├── provider/                      # 数据提供者
│   │   ├── IHospitalDataProvider.java        # 提供者接口
│   │   ├── HospitalDataProviderManager.java  # 提供者管理器
│   │   └── impl/
│   │       ├── JdbcDataProvider.java         # JDBC实现
│   │       ├── ApiDataProvider.java          # REST API实现
│   │       └── FileDataProvider.java         # 文件导入实现
│   ├── mapping/                       # 字段映射引擎
│   │   ├── FieldMappingEngine.java
│   │   └── TransformRuleExecutor.java
│   ├── validation/                    # 数据校验
│   │   └── DataQualityValidator.java
│   ├── model/                         # 数据模型
│   │   ├── HospitalDataSourceConfig.java
│   │   ├── TableMappingConfig.java
│   │   ├── FieldMappingConfig.java
│   │   ├── TransformRule.java
│   │   ├── RawPatientData.java
│   │   ├── RawTableData.java
│   │   ├── DataTableType.java
│   │   ├── TableInfo.java
│   │   ├── FieldInfo.java
│   │   ├── ConnectionTestResult.java
│   │   ├── ValidationReport.java
│   │   └── ProviderStatistics.java
│   └── exception/                     # 异常体系
│       ├── DataProviderException.java
│       ├── ConnectionTimeoutException.java
│       ├── AuthenticationException.java
│       ├── PatientNotFoundException.java
│       ├── TableNotFoundException.java
│       ├── FieldMappingException.java
│       ├── ConfigurationException.java
│       └── PlatformExceptionHandler.java
```

### 8.2 配置开关

```yaml
# application.yml
medical:
  platform:
    # 是否启用新的 HospitalDataProvider 体系
    enabled: true
    # 默认数据提供者类型
    default-provider-type: jdbc
    # 提供者实例缓存过期时间（分钟）
    provider-cache-ttl: 30
```

---

## 9. 设计决策记录

| 决策 | 选项 | 选择 | 理由 |
|------|------|------|------|
| 接口粒度 | 粗粒度（一个方法提取全部数据）vs 细粒度（每表一个方法） | **混合**：主方法全量提取 + 辅助方法按表提取 | 全量提取满足主场景，按表提取满足按需场景 |
| 数据容器 | 复用 MedicalRecordDataContainer vs 新建 RawPatientData | **新建 RawPatientData** | 两者职责不同：Container存强类型实体，RawData存标准化原始字符串 |
| 异常设计 | 统一用 DataProviderException vs 每场景独立异常 | **独立异常子类** | 便于上层按异常类型做差异化处理（如重试策略） |
| 管理器模式 | 单例（如现有 StrategyManager）vs 多实例 | **多实例** | 每家医院独立连接，互不影响 |
| 配置存储 | 数据库 vs 配置文件 | **数据库** | 支持运行时动态修改，无需重启 |

---

## 10. 附录：接口方法速查表

| 方法签名 | 返回值 | 抛出异常 | 说明 |
|---------|--------|---------|------|
| `initialize(config)` | void | DataProviderException | 初始化连接 |
| `close()` | void | - | 释放资源（幂等） |
| `isReady()` | boolean | - | 检查就绪状态 |
| `getProviderType()` | String | - | 返回 "jdbc"/"rest_api"/"file" |
| `getHospitalCode()` | String | - | 返回医院编码 |
| `getAvailableTables()` | List\<TableInfo\> | DataProviderException | 获取可用表列表 |
| `getTableFields(name)` | List\<FieldInfo\> | DataProviderException | 获取表字段列表 |
| `testConnection()` | ConnectionTestResult | - | 测试连接（不抛异常） |
| `extractPatientData(syxh)` | RawPatientData | DataProviderException | 提取全量患者数据 |
| `extractBatchPatientData(list)` | List\<RawPatientData\> | DataProviderException | 批量提取 |
| `extractTableData(syxh, type)` | RawTableData | DataProviderException | 按表提取 |
| `validateData(data)` | ValidationReport | - | 数据校验（不抛异常） |
| `getStatistics()` | ProviderStatistics | - | 获取运行统计 |