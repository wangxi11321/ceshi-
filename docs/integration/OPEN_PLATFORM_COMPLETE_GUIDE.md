# 医疗数据开放平台 - 完整技术文档

## 📋 目录

- [1. 平台概述](#1-平台概述)
- [2. 平台定位与架构](#2-平台定位与架构)
- [3. 医院侧数据接入（Inbound）](#3-医院侧数据接入inbound)
- [4. 商家侧API服务（Outbound）](#4-商家侧api服务outbound)
- [5. 平台网关设计](#5-平台网关设计)
- [6. 核心组件实现](#6-核心组件实现)
- [7. 数据标准化与质量](#7-数据标准化与质量)
- [8. 安全与合规体系](#8-安全与合规体系)
- [9. 性能优化策略](#9-性能优化策略)
- [10. 部署与运维](#10-部署与运维)
- [11. 开发者指南](#11-开发者指南)
- [12. 实施路线图](#12-实施路线图)
- [附录](#附录)

---

## 1. 平台概述

### 1.1 平台愿景

**医疗数据开放平台**是一个连接医院数据供给方与AI应用开发者的双向生态系统，致力于：

- **对医院**：提供低门槛、标准化的数据接入能力，帮助医院释放数据价值
- **对开发者**：提供安全、合规的医疗数据API服务，赋能AI医疗应用创新

### 1.2 背景与挑战

医疗行业面临两大痛点：

1. **数据孤岛**：各医院HIS系统异构，数据标准不统一，难以共享
2. **应用匮乏**：缺乏安全合规的数据开放机制，AI开发者难以获取高质量训练数据

本平台通过**双向开放架构**解决上述问题，构建医疗数据流通生态。

### 1.3 核心价值

| 角色 | 价值点 | 说明 |
|-----|--------|------|
| **医院侧** | 低门槛接入 | 支持JDBC/API/文件等多种方式，适配不同信息化水平 |
| | 数据标准化 | 自动映射和清洗，统一输出标准格式，字段映射可配置（配置中心或者配置文件） |
| | 安全可控 | 细粒度权限控制，数据不出院可选 |
| **开发者侧** | 快速获取数据 | 标准化OpenAPI，即插即用 |
| | 合规保障 | 自动脱敏、授权管理、使用审计 |
| | 生态赋能 | 丰富的数据维度，支持多种AI应用场景 |
| **平台侧** | 生态聚合 | 连接供需双方，形成数据流通闭环 |
| | 商业变现 | API计费、增值服务、数据 marketplace |

### 1.4 设计理念

- **双向开放**: 同时支持医院数据接入（Inbound）和开发者数据消费（Outbound）
- **标准化**: 统一数据模型、接口规范、安全协议
- **插件化**: 支持动态扩展数据提供者和API服务
- **安全合规**: 全流程数据脱敏、权限控制、审计追踪
- **高性能**: 支持高并发查询和批量数据处理

---

## 2. 平台定位与架构

### 2.1 平台架构图

```
┌──────────────────────────────────────────────────────────────────────┐
│                        医疗数据开放平台                                │
├──────────────────────────────────────────────────────────────────────┤
│                                                                        │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │                   API Gateway (平台网关)                      │   │
│  │  - 路由转发  - 鉴权认证  - 速率限制  - 负载均衡              │   │
│  └────────────────────┬─────────────────────┬──────────────────┘   │
│                       │                     │                       │
│          ┌────────────▼──────┐   ┌─────────▼────────────┐         │
│          │  Inbound Layer    │   │  Outbound Layer       │         │
│          │  (医院数据接入)    │   │  (开发者API服务)      │         │
│          ├───────────────────┤   ├──────────────────────┤         │
│          │ • 数据提供者管理   │   │ • OpenAPI接口        │         │
│          │ • 数据标准化引擎   │   │ • 数据脱敏服务       │         │
│          │ • 质量校验        │   │ • 权限控制           │         │
│          │ • 安全认证        │   │ • 计费配额           │         │
│          └────────┬──────────┘   └─────────┬────────────┘         │
│                   │                         │                      │
│          ┌────────▼─────────────────────────▼──────────┐          │
│          │         Core Processing Layer                │          │
│          │  (核心处理层)                                 │          │
│          ├─────────────────────────────────────────────┤          │
│          │ • MedicalRecordDataService                  │          │
│          │ • DataDictionaryBuilder                     │          │
│          │ • BatchProcessingManager                    │          │
│          │ • Cache Manager (Redis + Caffeine)          │          │
│          └────────┬────────────────────┬───────────────┘          │
│                   │                      │                        │
│          ┌────────▼──────┐    ┌─────────▼──────────┐             │
│          │ Storage Layer │    │ Developer Portal   │             │
│          │ (数据存储)     │    │ (开发者门户)        │             │
│          ├───────────────┤    ├────────────────────┤             │
│          │• 标准化数据库  │    │• API文档           │             │
│          │• 原始数据湖    │    │• SDK下载           │             │
│          │• 缓存集群     │    │• 控制台            │             │
│          │• 日志存储     │    │• 账单管理          │             │
│          └───────────────┘    └────────────────────┘             │
└──────────────────────────────────────────────────────────────────┘
         ▲                              ▲
         │                              │
    ┌────┴────┐                  ┌─────┴─────┐
    │ 医院侧   │                  │ 开发者侧   │
    │ Hospitals│                  │ Developers│
    └─────────┘                  └───────────┘
```

### 2.2 分层说明

#### 2.2.1 API网关层 (API Gateway)
- **职责**: 统一入口，流量管控
- **核心功能**:
  - 请求路由和转发
  - API鉴权和认证（JWT/OAuth2）
  - 速率限制和配额管理
  - 负载均衡和故障转移
  - 请求/响应日志记录
- **技术选型**: Spring Cloud Gateway

#### 2.2.2 接入层 (Access Layer)

**Inbound Layer（医院侧）**:
- **数据提供者管理**: 注册、配置、监控各医院数据源
- **数据标准化引擎**: 字段映射、编码转换、格式统一
- **质量校验**: 数据完整性、一致性检查
- **安全认证**: 医院身份验证、TLS加密

**Outbound Layer（开发者侧）**:
- **OpenAPI接口**: RESTful API服务
- **数据脱敏服务**: 自动移除/替换敏感信息
- **权限控制**: RBAC基于角色的访问控制
- **计费配额**: API调用次数统计、套餐管理

#### 2.2.3 核心处理层 (Core Processing Layer)
- **MedicalRecordDataService**: 统一数据查询服务
- **DataDictionaryBuilder**: 数据字典构建和缓存
- **BatchProcessingManager**: 批量数据处理引擎
- **Cache Manager**: Redis分布式缓存管理

#### 2.2.4 存储层 (Storage Layer)
- **标准化数据库**: 清洗后的标准医疗数据（保留1个月）
- **原始数据湖**: 保留原始数据用于追溯（保留1个月）
- **缓存**: Redis分布式缓存
- **审计日志**: 存储到MySQL数据库（保留1个月）

#### 2.2.5 开发者门户 (Developer Portal)
- **API文档**: Swagger/OpenAPI规范文档
- **SDK下载**: Java/Python/Go等多语言SDK
- **控制台**: API密钥管理、用量监控、账单查看
- **沙箱环境**: 测试环境和Mock数据

### 2.3 功能性目标

#### 2.3.1 医院侧（Inbound）

✅ **多源数据接入**：
- 数据库直连（JDBC/ODBC）
- REST API调用
- 文件导入（CSV/Excel/JSON）

✅ **数据标准化**：
- 自动字段映射和转换
- ICD编码标准化
- 数据质量校验
- 去重和清洗

✅ **安全管理**：
- 医院身份认证
- 数据传输加密
- 访问日志审计

#### 2.3.2 开发者侧（Outbound）

✅ **OpenAPI体系**：
- 患者数据查询API
- 批量数据导出API
- AI诊断辅助API
- 数据统计分析API

✅ **开发者服务**：
- API密钥管理
- 速率限制和配额
- 使用计费和账单
- 开发者门户和控制台

✅ **数据保护**：
- 自动脱敏（姓名、身份证等）
- 数据权限分级
- 使用审计和追溯
- 合规性检查

### 2.4 非功能性目标

| 指标 | 目标值 | 说明 |
|-----|--------|------|
| **性能** | | |
| 单患者查询响应时间 | < 2秒 | P95 |
| 批量查询（100人） | < 30秒 | P95 |
| API并发处理能力 | ≥ 100 QPS | 峰值 |
| **可用性** | | |
| 系统可用性 | ≥ 99.9% | 年度 |
| 数据准确率 | 100% | 完整性 |
| **安全** | | |
| 数据脱敏覆盖率 | 100% | 敏感字段 |
| 审计日志完整率 | 100% | 所有操作 |
| API鉴权成功率 | 100% | 非法请求拦截 |

---

## 3. 医院侧数据接入（Inbound）

### 3.1 接入架构

```
医院HIS系统
    │
    ▼
┌─────────────────┐
│  数据提供者      │ ◄── 选择接入方式
│  (DataProvider)  │     (JDBC/API/File)
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ 安全认证层       │ ◄── TLS + API Key
│ (Authentication)│
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ 数据标准化引擎   │ ◄── 字段映射 + 编码转换
│(Normalization)  │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ 质量校验引擎     │ ◄── 完整性 + 一致性检查
│ (Validation)    │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ 数据存储层       │ ◄── 写入标准化数据库
│   (Storage)     │
└─────────────────┘
```

### 3.2 支持的接入方式

| 接入方式 | 适用场景 | 技术要求 | 实施难度 |
|---------|---------|---------|----------|
| **JDBC直连** | 可访问医院数据库 | 提供只读账号 | ⭐⭐ |
| **REST API** | 医院有现成接口 | HTTPS + Token | ⭐⭐⭐ |
| **文件导入** | 定期导出CSV/Excel | SFTP/共享目录 | ⭐ |

### 3.3 数据提供者接口规范

#### 3.3.1 统一接口定义

> **设计理念**: 为支持各医院异构数据库的灵活适配，接口采用**配置驱动**模式。
> 核心思路：将字段映射规则外部化配置，通过动态映射引擎实现零代码适配。

```java
package com.medical.record.platform.provider;

/**
 * 医院数据提供者接口
 * 所有医院数据接入适配器必须实现此接口
 *
 * 设计说明：
 * 1. 支持多种接入方式：数据库直连、REST API、文件导入
 * 2. 通过配置中心管理字段映射，支持不同医院的异构表结构
 * 3. 内置动态SQL生成器，根据映射配置自动构建查询
 * 4. 支持MySQL、SQL Server、Oracle等多种数据库
 */
public interface IHospitalDataProvider {

    /**
     * 获取提供者类型
     * @return 类型标识: database, rest, file
     */
    String getProviderType();

    /**
     * 配置数据源
     * @param config 数据源配置（包含字段映射规则）
     */
    void configure(HospitalDataSourceConfig config);

    /**
     * 提取患者数据
     * @param syxh 首页序号
     * @return 原始患者数据
     */
    RawPatientData extractPatientData(String syxh);

    /**
     * 批量提取患者数据
     * @param syxhList 首页序号列表
     * @return 原始患者数据列表
     */
    List<RawPatientData> extractBatchPatientData(List<String> syxhList);

    /**
     * 测试连接是否正常
     * @return true=连接成功, false=连接失败
     */
    boolean testConnection();

    /**
     * 获取支持的数据库类型
     * @return 支持的数据库类型列表
     */
    default List<String> getSupportedDatabases() {
        return List.of("mysql", "sqlserver", "oracle");
    }

    /**
     * 关闭资源
     */
    void close();
}
```

#### 3.3.2 配置模型（增强版）

```java
@Data
public class HospitalDataSourceConfig {

    /**
     * 配置ID（唯一标识）
     */
    private String id;

    /**
     * 医院编码（平台分配）
     */
    private String hospitalCode;

    /**
     * 医院名称
     */
    private String hospitalName;

    /**
     * 数据源类型: database, rest, file
     */
    private String type;

    /**
     * 数据库类型: mysql, sqlserver, oracle
     * 用于生成兼容的SQL语句
     */
    private String databaseType;

    /**
     * 是否启用
     */
    private boolean enabled = true;

    /**
     * 连接属性（不同类型有不同的属性）
     */
    private Map<String, Object> properties;

    /**
     * 字段映射配置（核心：支持不同医院的异构字段）
     */
    private List<TableFieldMapping> tableMappings;

    /**
     * 全局转换规则
     * 例如日期格式转换、字典值映射等
     */
    private Map<String, TransformRule> globalTransforms;

    /**
     * 超时配置
     */
    private TimeoutConfig timeout;

    /**
     * 重试配置
     */
    private RetryConfig retry;
}

/**
 * 表字段映射配置
 * 定义平台标准表与医院实际表的字段映射关系
 */
@Data
public class TableFieldMapping {

    /**
     * 平台标准表名
     */
    private String platformTable;

    /**
     * 医院实际表名或视图名
     */
    private String hospitalTable;

    /**
     * 字段映射列表
     */
    private List<FieldMapping> fieldMappings;

    /**
     * 是否使用视图（平台自动生成视图SQL）
     */
    private boolean useView = false;
}

/**
 * 字段映射规则
 */
@Data
public class FieldMapping {

    /**
     * 平台标准字段名
     */
    private String platformField;

    /**
     * 医院实际字段名
     */
    private String hospitalField;

    /**
     * 字段类型: string, date, number, text
     */
    private String fieldType;

    /**
     * 是否必填
     */
    private boolean required = false;

    /**
     * 默认值（医院字段为空时使用）
     */
    private String defaultValue;

    /**
     * 转换规则（可选）
     */
    private TransformRule transform;
}

/**
 * 转换规则
 */
@Data
public class TransformRule {

    /**
     * 转换类型
     * - DATE_FORMAT: 日期格式转换
     * - DICTIONARY_MAP: 字典映射（如性别代码转换）
     * - STRING_REPLACE: 字符串替换
     * - TRIM: 去空格
     * - UPPER/LOWER: 大小写转换
     */
    private String type;

    /**
     * 转换参数（JSON格式）
     * 例如日期格式：{"inputFormat": "yyyyMMdd", "outputFormat": "yyyy-MM-dd"}
     */
    private Map<String, Object> params;

    /**
     * 字典映射表
     * 例如：{"M": "男", "F": "女", "1": "男", "2": "女"}
     */
    private Map<String, String> dictionary;
}
```

#### 3.3.3 动态SQL生成器

```java
package com.medical.record.platform.provider;

/**
 * 动态SQL生成器
 * 根据字段映射配置自动生成兼容不同数据库的SQL语句
 *
 * 支持的数据库：
 * - MySQL: STR_TO_DATE, DATE_FORMAT
 * - SQL Server: CONVERT, FORMAT
 * - Oracle: TO_CHAR, TO_DATE
 */
@Component
public class DynamicSqlGenerator {

    /**
     * 生成SELECT语句
     * 根据映射配置动态生成SQL
     *
     * @param config 医院数据源配置
     * @param platformTable 平台标准表名
     * @param conditionField 条件字段
     * @param conditionValue 条件值
     * @return 生成的SQL语句
     */
    public String generateSelectSql(
            HospitalDataSourceConfig config,
            String platformTable,
            String conditionField,
            String conditionValue) {

        TableFieldMapping tableMapping = findTableMapping(config, platformTable);
        if (tableMapping == null) {
            throw new RuntimeException("未找到表映射: " + platformTable);
        }

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ");

        // 构建SELECT字段列表
        for (int i = 0; i < tableMapping.getFieldMappings().size(); i++) {
            FieldMapping mapping = tableMapping.getFieldMappings().get(i);
            sql.append(buildSelectExpression(mapping, config));

            if (i < tableMapping.getFieldMappings().size() - 1) {
                sql.append(", ");
            }
        }

        sql.append(" FROM ").append(tableMapping.getHospitalTable());
        sql.append(" WHERE ").append(conditionField).append(" = '").append(conditionValue).append("'");

        return sql.toString();
    }

    /**
     * 构建SELECT表达式
     * 根据字段的转换规则生成SQL表达式
     */
    private String buildSelectExpression(FieldMapping mapping, HospitalDataSourceConfig config) {
        String hospitalField = mapping.getHospitalField();
        String platformField = mapping.getPlatformField();

        // 无转换规则：直接映射
        if (mapping.getTransform() == null) {
            return hospitalField + " AS " + platformField;
        }

        TransformRule transform = mapping.getTransform();

        switch (transform.getType()) {
            case "DATE_FORMAT":
                return buildDateFormatSql(hospitalField, platformField, transform, config.getDatabaseType());

            case "DICTIONARY_MAP":
                return buildDictionaryMapSql(hospitalField, platformField, transform);

            case "STRING_REPLACE":
                return buildStringReplaceSql(hospitalField, platformField, transform);

            case "TRIM":
                return "TRIM(" + hospitalField + ") AS " + platformField;

            default:
                return hospitalField + " AS " + platformField;
        }
    }

    /**
     * 构建日期格式转换SQL（根据数据库类型）
     */
    private String buildDateFormatSql(
            String hospitalField,
            String platformField,
            TransformRule transform,
            String databaseType) {

        String inputFormat = (String) transform.getParams().get("inputFormat");
        String outputFormat = (String) transform.getParams().get("outputFormat");

        switch (databaseType) {
            case "mysql":
                String mysqlFormat = toMysqlFormat(inputFormat);
                return "DATE_FORMAT(STR_TO_DATE(" + hospitalField + ", '" + mysqlFormat + "'), '%Y-%m-%d') AS " + platformField;

            case "sqlserver":
                return "CONVERT(VARCHAR(10), " + hospitalField + ", 23) AS " + platformField;

            case "oracle":
                return "TO_CHAR(" + hospitalField + ", 'YYYY-MM-DD') AS " + platformField;

            default:
                return hospitalField + " AS " + platformField;
        }
    }

    /**
     * 构建字典映射SQL
     */
    private String buildDictionaryMapSql(
            String hospitalField,
            String platformField,
            TransformRule transform) {

        Map<String, String> dictionary = transform.getDictionary();
        if (dictionary == null || dictionary.isEmpty()) {
            return hospitalField + " AS " + platformField;
        }

        StringBuilder caseSql = new StringBuilder();
        caseSql.append("CASE ");
        for (Map.Entry<String, String> entry : dictionary.entrySet()) {
            caseSql.append("WHEN ").append(hospitalField).append(" = '").append(entry.getKey())
                   .append("' THEN '").append(entry.getValue()).append("' ");
        }
        caseSql.append("ELSE ").append(hospitalField).append(" END AS ").append(platformField);

        return caseSql.toString();
    }

    private String toMysqlFormat(String format) {
        return format.replace("yyyy", "%Y")
                    .replace("MM", "%m")
                    .replace("dd", "%d");
    }
}
```

### 3.4 数据标准化引擎

#### 3.4.1 字段映射配置

> **重要更新**: 本节已升级为 **医院对接配置中心** 方案。
> 详细设计请参考: [医院对接配置中心 - 字段映射自动化方案](./HOSPITAL_INTEGRATION_CONFIG.md)

为解决各医院HIS系统表结构差异巨大的问题，平台提供 **动态字段映射引擎**：

**核心能力**:
1. ✅ **配置化映射**: 通过YAML/JSON配置字段映射关系，无需修改代码
2. ✅ **动态解析引擎**: 根据配置动态生成SQL查询，支持多种数据库
3. ✅ **自动视图生成**: 自动生成兼容视图SQL，医院无需修改原有系统
4. ✅ **可视化控制台**: Web界面进行映射配置和测试验证
5. ✅ **对接测试工具**: 自动验证映射正确性

**字段映射示例**:

```yaml
# 医院A的字段映射配置
hospital:
  id: "HOSPITAL_001"
  name: "江西省人民医院"
  database-type: "sqlserver"

  table-mappings:
    # 患者基本信息映射
    - platform-table: "PATIENTS"
      hospital-table: "VW_BRSYK"
      field-mappings:
        - platform-field: "SYXH"
          hospital-field: "ZYH"
          field-type: "string"
          required: true

        - platform-field: "SEX"
          hospital-field: "XB"
          field-type: "string"
          transform:
            type: "DICTIONARY_MAP"
            dictionary:
              "M": "男"
              "F": "女"
              "1": "男"
              "2": "女"

        - platform-field: "RYRQ"
          hospital-field: "RYRQ"
          field-type: "date"
          transform:
            type: "DATE_FORMAT"
            params:
              inputFormat: "yyyyMMdd"
              outputFormat: "yyyy-MM-dd"

    # 诊断信息映射
    - platform-table: "DIAGNOSIS"
      hospital-table: "VW_BRZDQK"
      field-mappings:
        - platform-field: "SYXH"
          hospital-field: "ZYH"
          field-type: "string"
          required: true

        - platform-field: "CODE"
          hospital-field: "ICD10"
          field-type: "string"
          required: true

        - platform-field: "NAME"
          hospital-field: "ZDMC"
          field-type: "string"
          required: true

        - platform-field: "FLAG"
          hospital-field: "ZDLX"
          field-type: "number"
          transform:
            type: "DICTIONARY_MAP"
            dictionary:
              "主要诊断": "0"
              "其他诊断": "1"
              "病理诊断": "2"
```

#### 3.4.2 编码标准化

> **遵循规范**: ICD编码标准化严格遵循《数据库表结构要求文档》规定。

```java
@Component
public class CodeStandardizationService {

    /**
     * ICD-10编码标准化
     * 遵循《数据库表结构要求文档》的编码规范
     */
    public String standardizeICD10(String rawCode) {
        // 去除空格和特殊字符
        String cleaned = rawCode.replaceAll("[\\s-]", "");

        // 验证编码格式（符合ICD-10标准）
        if (!isValidICD10(cleaned)) {
            logger.warn("无效ICD-10编码: {}", rawCode);
            return null;
        }

        // 转换为大写
        return cleaned.toUpperCase();
    }

    /**
     * ICD-9-CM-3手术编码标准化
     */
    public String standardizeICD9CM3(String rawCode) {
        String cleaned = rawCode.replaceAll("[\\s-]", "");
        if (!isValidICD9CM3(cleaned)) {
            logger.warn("无效ICD-9-CM-3编码: {}", rawCode);
            return null;
        }
        return cleaned.toUpperCase();
    }

    /**
     * 性别编码标准化
     * 支持多种输入格式，统一输出"男/女"
     */
    public String standardizeGender(String rawGender) {
        if (rawGender == null) {
            return null;
        }

        // 统一大小写后查找映射
        String normalized = rawGender.toUpperCase().trim();
        Map<String, String> mapping = Map.of(
            "M", "男", "MALE", "男", "1", "男",
            "F", "女", "FEMALE", "女", "2", "女",
            "男", "男", "女", "女"
        );

        // 先检查是否直接匹配
        if (mapping.containsKey(normalized)) {
            return mapping.get(normalized);
        }

        // 尝试模糊匹配
        if (normalized.contains("男") || normalized.contains("M")) {
            return "男";
        } else if (normalized.contains("女") || normalized.contains("F")) {
            return "女";
        }

        return rawGender;
    }

    /**
     * 日期格式标准化
     * 将各种日期格式统一转换为 yyyy-MM-dd
     */
    public String standardizeDate(String rawDate) {
        if (rawDate == null || rawDate.isEmpty()) {
            return null;
        }

        // 去除空格
        rawDate = rawDate.trim();

        // 尝试多种日期格式
        String[] patterns = {
            "yyyyMMdd", "yyyy-MM-dd", "yyyy/MM/dd",
            "yyyy.MM.dd", "yyyyMM", "yyyy-MM"
        };

        for (String pattern : patterns) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                LocalDate.parse(rawDate, formatter);
                return LocalDate.parse(rawDate, formatter).toString();
            } catch (Exception e) {
                // 尝试下一个格式
            }
        }

        // 如果无法解析，返回原值并记录警告
        logger.warn("无法解析日期格式: {}", rawDate);
        return rawDate;
    }
}
```

#### 3.4.3 标准化字段规范（来自《数据库表结构要求文档》）

平台标准字段严格遵循《数据库表结构要求文档》规定：

**核心关联字段**:

| 字段名 | 中文名 | 说明 | 类型 | 必填 |
|-------|--------|------|------|------|
| SYXH | 首页序号 | 患者就诊唯一标识，全平台统一使用此字段关联 | VARCHAR(50) | ✅ |
| BLH | 病案号 | 病案管理编号 | VARCHAR(50) | ✅ |

**必需数据表（10张）**:

| 序号 | 表名 | 说明 | 核心字段 |
|------|------|------|---------|
| 1 | PATIENTS | 患者基本信息表 | SYXH, HZXM, SEX, RYRQ |
| 2 | DIAGNOSIS | 诊断信息表 | SYXH, CODE, NAME, FLAG |
| 3 | PROCEDURES | 手术操作表 | SYXH, CODE, NAME, DATE |
| 4 | EMR_RECORD | 电子病历表 | SYXH, WJJGMC, WBNR |
| 5 | MEDICAL_ORDERS | 医嘱信息表 | PAT_ID, OPERATION_ORDER_TIME |
| 6 | RIS_RESULTS | 检查报告表 | PAT_ID, ITEM_NAME, ITEM_RESULT |
| 7 | EXAM_RESULT | 检验结果表 | SYXH, ITEM_CNAME, JYJG1 |
| 8 | PATHOLOGY_REPORT | 病理报告表 | PAT_ID, ITEM_RESULT |
| 9 | ECG_RESULT | 心电图结果表 | SYXH, DIAGNOSTIC_RESULT |
| 10 | UNCATEGORIZED_SURGERIES | 未归档手术表 | SYXH, SSMC, DJRQ |

**HIS系统常见字段映射对照**:

| 平台字段 | HIS常见字段名 | 说明 |
|---------|--------------|------|
| SYXH | PATIENT_ID, VISIT_ID, ZYH | 患者就诊ID |
| BLH | MEDICAL_RECORD_NO, BAH | 病案号 |
| HZXM | PATIENT_NAME, XM | 患者姓名 |
| SEX | GENDER, XB | 性别 |
| RYRQ | ADMISSION_DATE, RYRQ | 入院日期 |
| CYRQ | DISCHARGE_DATE, CYRQ | 出院日期 |
| RYKSMC | DEPARTMENT, KSMC | 科室名称 |

### 3.5 数据质量校验

#### 3.5.1 校验规则

> **校验原则**: 根据《数据库表结构要求文档》规定的字段类型和约束进行校验。

```java
@Component
public class DataQualityValidator {

    /**
     * 验证患者数据完整性
     * 严格遵循《数据库表结构要求文档》的字段约束
     */
    public ValidationResult validatePatient(RawPatientData data) {
        ValidationResult result = new ValidationResult();

        // ========== 必填字段检查 ==========
        if (StringUtils.isBlank(data.getSyxh())) {
            result.addError("SYXH(首页序号)不能为空", "REQUIRED_FIELD_MISSING");
        }
        if (StringUtils.isBlank(data.getHzxm())) {
            result.addError("HZXM(患者姓名)不能为空", "REQUIRED_FIELD_MISSING");
        }
        if (StringUtils.isBlank(data.getSex())) {
            result.addError("SEX(性别)不能为空", "REQUIRED_FIELD_MISSING");
        }
        if (StringUtils.isBlank(data.getRyrq())) {
            result.addError("RYRQ(入院日期)不能为空", "REQUIRED_FIELD_MISSING");
        }

        // ========== 字段格式校验 ==========
        // SYXH格式校验（应符合平台规范）
        if (!isValidSyxhFormat(data.getSyxh())) {
            result.addError("SYXH格式不正确", "INVALID_FORMAT");
        }

        // 性别格式校验（应为"男"或"女"）
        if (!isValidGender(data.getSex())) {
            result.addError("SEX(性别)格式错误，应为'男'或'女'", "INVALID_FORMAT");
        }

        // 日期格式检查
        if (!isValidDateFormat(data.getRyrq())) {
            result.addError("RYRQ(入院日期)格式错误，应为yyyy-MM-dd", "INVALID_DATE_FORMAT");
        }
        if (!isValidDateFormat(data.getCyrq())) {
            result.addError("CYRQ(出院日期)格式错误，应为yyyy-MM-dd", "INVALID_DATE_FORMAT");
        }

        // ========== 逻辑一致性检查 ==========
        // 出院日期不能早于入院日期
        if (isValidDate(data.getRyrq()) && isValidDate(data.getCyrq())) {
            if (data.getCyrq().before(data.getRyrq())) {
                result.addError("CYRQ(出院日期)不能早于RYRQ(入院日期)", "LOGIC_INCONSISTENCY");
            }
        }

        // 出生日期不能晚于当前日期
        if (isValidDate(data.getBirth())) {
            if (data.getBirth().isAfter(LocalDate.now())) {
                result.addError("BIRTH(出生日期)不能晚于当前日期", "LOGIC_INCONSISTENCY");
            }
        }

        // 入院日期不能超过当前日期一定范围（如5年）
        if (isValidDate(data.getRyrq())) {
            if (data.getRyrq().isBefore(LocalDate.now().minusYears(5))) {
                result.addWarning("RYRQ(入院日期)超过5年，数据可能已过期");
            }
        }

        return result;
    }

    /**
     * 验证诊断数据
     */
    public ValidationResult validateDiagnosis(Diagnosis diagnosis) {
        ValidationResult result = new ValidationResult();

        // 必填字段检查
        if (StringUtils.isBlank(diagnosis.getSyxh())) {
            result.addError("SYXH(首页序号)不能为空", "REQUIRED_FIELD_MISSING");
        }
        if (StringUtils.isBlank(diagnosis.getCode())) {
            result.addError("CODE(ICD编码)不能为空", "REQUIRED_FIELD_MISSING");
        }
        if (StringUtils.isBlank(diagnosis.getName())) {
            result.addError("NAME(诊断名称)不能为空", "REQUIRED_FIELD_MISSING");
        }

        // ICD-10编码格式校验
        if (!isValidICD10(diagnosis.getCode())) {
            result.addError("CODE(ICD-10编码)格式不正确", "INVALID_ICD_FORMAT");
        }

        // FLAG值范围校验（应为0,1,2）
        if (diagnosis.getFlag() != null) {
            if (diagnosis.getFlag() < 0 || diagnosis.getFlag() > 2) {
                result.addError("FLAG(诊断类型标记)值超出范围，应为0/1/2", "INVALID_VALUE_RANGE");
            }
        }

        return result;
    }

    /**
     * 验证手术数据
     */
    public ValidationResult validateProcedure(Procedure procedure) {
        ValidationResult result = new ValidationResult();

        // 必填字段检查
        if (StringUtils.isBlank(procedure.getSyxh())) {
            result.addError("SYXH(首页序号)不能为空", "REQUIRED_FIELD_MISSING");
        }
        if (StringUtils.isBlank(procedure.getCode())) {
            result.addError("CODE(ICD-9-CM-3编码)不能为空", "REQUIRED_FIELD_MISSING");
        }
        if (StringUtils.isBlank(procedure.getName())) {
            result.addError("NAME(手术名称)不能为空", "REQUIRED_FIELD_MISSING");
        }
        if (StringUtils.isBlank(procedure.getDate())) {
            result.addError("DATE(手术日期)不能为空", "REQUIRED_FIELD_MISSING");
        }

        // ICD-9-CM-3编码格式校验
        if (!isValidICD9CM3(procedure.getCode())) {
            result.addError("CODE(ICD-9-CM-3编码)格式不正确", "INVALID_ICD_FORMAT");
        }

        // 手术日期格式校验
        if (!isValidDateFormat(procedure.getDate())) {
            result.addError("DATE(手术日期)格式错误，应为yyyy-MM-dd", "INVALID_DATE_FORMAT");
        }

        return result;
    }
}
```

#### 3.5.2 质量报告

```json
{
  "hospitalId": "HOSPITAL_001",
  "checkTime": "2024-01-20T10:30:00Z",
  "totalRecords": 1000,
  "passedRecords": 985,
  "failedRecords": 15,
  "qualityScore": 98.5,
  "errors": [
    {
      "field": "ICD10_CODE",
      "errorType": "INVALID_FORMAT",
      "count": 10,
      "examples": ["I10 ", "E11.9 "]
    },
    {
      "field": "BIRTH_DATE",
      "errorType": "MISSING",
      "count": 5,
      "examples": []
    }
  ]
}
```

### 3.6 安全认证机制

#### 3.6.1 医院身份认证

```yaml
# 医院认证配置
hospital-auth:
  auth-type: API_KEY  # API_KEY / OAUTH2 / MUTUAL_TLS
  
  api-key:
    header-name: X-Hospital-API-Key
    hospitals:
      HOSPITAL_001:
        api-key: "${HOSPITAL_001_API_KEY}"
        ip-whitelist:
          - "192.168.1.0/24"
          - "10.0.0.0/8"
        rate-limit: 100  # 每分钟请求数
```

#### 3.6.2 数据传输加密

- ✅ **强制HTTPS**: TLS 1.2+
- ✅ **证书固定**: 防止中间人攻击
- ✅ **数据签名**: HMAC-SHA256签名验证

### 3.7 多医院适配策略框架

#### 3.7.1 问题背景

各医院HIS系统的数据库结构存在显著差异，主要体现在：

| 差异维度 | 具体表现 | 示例 |
|---------|---------|------|
| **表名差异** | 不同医院使用不同的表名 | 同一张表可能叫 `PATIENTS`、`VW_BRSYK`、`CPOE_BRSYK` |
| **字段名差异** | 同一数据使用不同字段名 | 首页序号可能叫 `SYXH`、`ZYH`、`PATIENT_ID` |
| **字段类型差异** | 同一字段使用不同数据类型 | 日期可能是 `VARCHAR`、`DATETIME`、`TIMESTAMP` |
| **编码规则差异** | 同一数据使用不同编码 | 性别可能是 `男/女`、`M/F`、`1/2` |
| **日期格式差异** | 日期格式不统一 | `yyyyMMdd`、`yyyy-MM-dd`、`yyyy/MM/dd` |
| **关联方式差异** | 表间关联方式不同 | 有些用外键，有些用业务键 |

#### 3.7.2 适配策略设计

为解决上述差异，平台设计了 **三层适配架构**：

```
┌─────────────────────────────────────────────────────────────┐
│                   多医院适配策略框架                          │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  第一层：配置适配层（Configuration Adapter Layer）   │   │
│  │  ┌─────────────────────────────────────────────┐   │   │
│  │  │  • 字段映射配置（FieldMappingConfig）         │   │   │
│  │  │  • 转换规则配置（TransformRule）              │   │   │
│  │  │  • 数据库类型适配（MySQL/SQL Server/Oracle）  │   │   │
│  │  └─────────────────────────────────────────────┘   │   │
│  └────────────────────────────┬────────────────────────┘   │
│                               ▼                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  第二层：动态映射层（Dynamic Mapping Layer）          │   │
│  │  ┌─────────────────────────────────────────────┐   │   │
│  │  │  • 动态SQL生成器（DynamicSqlGenerator）      │   │   │
│  │  │  • 字段转换引擎（FieldTransformEngine）       │   │   │
│  │  │  • 视图自动生成器（ViewSqlGenerator）        │   │   │
│  │  └─────────────────────────────────────────────┘   │   │
│  └────────────────────────────┬────────────────────────┘   │
│                               ▼                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  第三层：数据标准化层（Standardization Layer）       │   │
│  │  ┌─────────────────────────────────────────────┐   │   │
│  │  │  • ICD编码标准化（ICD-10/ICD-9-CM-3）       │   │   │
│  │  │  • 字段格式标准化（日期、性别等）            │   │   │
│  │  │  • 数据质量校验（DataQualityValidator）     │   │   │
│  │  └─────────────────────────────────────────────┘   │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

#### 3.7.3 适配策略类型

**策略一：直接映射**
- 适用于：字段名不同但语义相同
- 例如：`XM` → `HZXM`（姓名）

```yaml
- platform-field: "HZXM"
  hospital-field: "XM"
  field-type: "string"
```

**策略二：字典映射**
- 适用于：编码值不同但语义相同
- 例如：性别 `M/1` → `男`，`F/2` → `女`

```yaml
- platform-field: "SEX"
  hospital-field: "XB"
  field-type: "string"
  transform:
    type: "DICTIONARY_MAP"
    dictionary:
      "M": "男"
      "F": "女"
      "1": "男"
      "2": "女"
```

**策略三：格式转换**
- 适用于：数据格式不同
- 例如：日期 `20240120` → `2024-01-20`

```yaml
- platform-field: "RYRQ"
  hospital-field: "RYRQ"
  field-type: "date"
  transform:
    type: "DATE_FORMAT"
    params:
      inputFormat: "yyyyMMdd"
      outputFormat: "yyyy-MM-dd"
```

**策略四：默认值填充**
- 适用于：医院字段可选但平台必填
- 例如：未提供病案号时使用首页序号

```yaml
- platform-field: "BLH"
  hospital-field: "BAH"
  field-type: "string"
  required: false
  defaultValue: "${SYXH}"  # 引用SYXH字段值
```

**策略五：计算派生**
- 适用于：需要根据多个字段计算
- 例如：根据出生日期计算年龄

```yaml
- platform-field: "AGE"
  hospital-field: ""  # 无对应字段，通过计算获取
  field-type: "number"
  transform:
    type: "CALCULATED"
    expression: "YEAR(NOW()) - YEAR(BIRTH)"
```

#### 3.7.4 实施步骤

**Step 1: 医院信息收集**

| 步骤 | 内容 | 交付物 |
|------|------|--------|
| 1.1 | 收集医院基本信息 | 医院名称、编码、数据库类型 |
| 1.2 | 收集数据库连接信息 | 连接字符串、用户名（只读） |
| 1.3 | 收集表结构信息 | 各表的字段定义、索引等 |

**Step 2: 字段映射配置**

| 步骤 | 内容 | 工具 |
|------|------|------|
| 2.1 | 扫描医院数据库表结构 | 自动发现 |
| 2.2 | 对照平台标准字段进行映射 | 配置工具 |
| 2.3 | 配置转换规则 | 配置工具 |
| 2.4 | 保存映射配置 | 配置中心 |

**Step 3: 测试验证**

| 步骤 | 内容 | 标准 |
|------|------|------|
| 3.1 | 连接测试 | 数据库连通性 |
| 3.2 | 字段映射测试 | 字段一一对应 |
| 3.3 | 数据查询测试 | 数据正确性 |
| 3.4 | 质量校验测试 | 通过率≥95% |

**Step 4: 正式上线**

| 步骤 | 内容 | 说明 |
|------|------|------|
| 4.1 | 配置状态变更为ACTIVE | 开始接入 |
| 4.2 | 监控数据质量 | 持续优化 |
| 4.3 | 定期更新配置 | 适应变化 |

#### 3.7.5 兼容性处理方法

**数据库兼容性处理**:

| 数据库 | 日期函数 | 字符串函数 | 示例 |
|-------|---------|-----------|------|
| MySQL | `DATE_FORMAT`, `STR_TO_DATE` | `CONCAT`, `REPLACE` | `DATE_FORMAT(ryrq, '%Y-%m-%d')` |
| SQL Server | `CONVERT`, `FORMAT` | `CONCAT`, `STRING_AGG` | `CONVERT(VARCHAR(10), ryrq, 23)` |
| Oracle | `TO_CHAR`, `TO_DATE` | `CONCAT`, `REPLACE` | `TO_CHAR(ryrq, 'YYYY-MM-DD')` |

**字符编码兼容性处理**:

```java
// 自动检测字符编码并转换
public String convertEncoding(String input, String sourceEncoding) {
    if (input == null) {
        return null;
    }
    try {
        return new String(input.getBytes(sourceEncoding), "UTF-8");
    } catch (Exception e) {
        logger.warn("字符编码转换失败: {}", e.getMessage());
        return input;
    }
}
```

**空值处理兼容性**:

| 场景 | 处理方式 |
|------|---------|
| 字符串空 | 转为 NULL 或 空字符串 |
| 数字空 | 转为 NULL 或 0 |
| 日期空 | 转为 NULL |
| 外键空 | 保持 NULL，关联时 LEFT JOIN |

#### 3.7.6 验证流程

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│ 连接测试      │ ──▶ │ 字段测试     │ ──▶ │ 数据测试     │
└──────────────┘     └──────────────┘     └──────────────┘
      │                    │                    │
      ▼                    ▼                    ▼
 ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
 │• 网络连通性 │     │• 必填字段    │     │• 数据正确性  │
 │• 认证授权   │     │• 字段映射   │     │• 格式校验   │
 │• 超时控制   │     │• 类型匹配   │     │• 业务逻辑   │
 └─────────────┘     └─────────────┘     └─────────────┘
```

**验证检查清单**:

- [ ] 数据库连接成功
- [ ] 表访问权限正常
- [ ] 所有平台必填字段已映射
- [ ] 字段类型匹配正确
- [ ] 日期格式转换正常
- [ ] 字典映射配置正确
- [ ] 数据查询返回正确
- [ ] 质量校验通过率≥95%

---

## 4. 商家侧API服务（Outbound）

### 4.1 OpenAPI体系架构

```
开发者应用
    │
    ▼
┌─────────────────┐
│  API Gateway    │ ◄── 鉴权 + 限流
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ 权限控制层       │ ◄── RBAC + 数据权限
│ (Authorization) │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ 数据脱敏层       │ ◄── 自动脱敏敏感信息
│ (De-identification)│
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ 业务服务层       │ ◄── 数据查询和处理
│ (Business Logic)│
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ 审计日志层       │ ◄── 记录所有API调用
│ (Audit Log)     │
└─────────────────┘
```

### 4.2 API接口设计

#### 4.2.1 患者数据查询API

```http
GET /api/v1/patients/{syxh}/medical-records
```

**请求参数:**
```
Headers:
  Authorization: Bearer {access_token}
  X-API-Key: {developer_api_key}

Query Parameters:
  fields: diagnosis,procedures,emr  # 指定返回字段
  desensitize: true                  # 是否脱敏（默认true）
```

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "patient": {
      "syxh": "P001",
      "age": 45,
      "gender": "男",
      "department": "心内科"
      // 姓名、身份证等敏感字段已脱敏
    },
    "diagnoses": [
      {
        "icd10Code": "I10",
        "diagnosisName": "原发性高血压",
        "type": "出院诊断"
      }
    ],
    "procedures": [...],
    "emrRecords": [...]
  },
  "meta": {
    "requestId": "req_123456",
    "timestamp": "2024-01-20T10:30:00Z",
    "desensitized": true
  }
}
```

#### 4.2.2 批量数据导出API

```http
POST /api/v1/patients/batch/export
```

**请求体:**
```json
{
  "patientIds": ["P001", "P002", "P003"],
  "dataTypes": ["diagnosis", "procedures", "emr"],
  "format": "json",  // json | csv
  "desensitize": true
}
```

**响应:**
```json
{
  "code": 200,
  "data": {
    "exportId": "exp_789012",
    "status": "processing",
    "downloadUrl": "/api/v1/exports/exp_789012/download",
    "expiresAt": "2024-01-21T10:30:00Z"
  }
}
```

#### 4.2.3 AI诊断辅助API

```http
POST /api/v1/ai/diagnosis-assist
```

**请求体:**
```json
{
  "syxh": "P001",
  "model": "gpt-medical-v2",
  "context": {
    "includeEmr": true,
    "includeLabResults": true,
    "includeImaging": true
  }
}
```

**响应:**
```json
{
  "code": 200,
  "data": {
    "suggestedDiagnoses": [
      {
        "icd10Code": "I10",
        "confidence": 0.95,
        "reasoning": "根据患者病史和检查结果..."
      }
    ],
    "recommendedTests": [...],
    "warnings": [...]
  }
}
```

### 4.3 API鉴权与授权

#### 4.3.1 OAuth2认证流程

```
1. 开发者注册应用 → 获取 client_id 和 client_secret
2. 请求授权码 → GET /oauth/authorize?client_id=xxx&redirect_uri=yyy
3. 用户授权 → 重定向到 redirect_uri?code=AUTH_CODE
4. 换取Token → POST /oauth/token (code + client_secret)
5. 使用Token → Authorization: Bearer ACCESS_TOKEN
```

#### 4.3.2 JWT Token结构

```json
{
  "header": {
    "alg": "RS256",
    "typ": "JWT"
  },
  "payload": {
    "sub": "dev_12345",
    "name": "某AI公司",
    "scope": ["patient:read", "diagnosis:read"],
    "quota": {
      "daily_limit": 10000,
      "used_today": 1234
    },
    "exp": 1705737000,
    "iat": 1705650600
  }
}
```

### 4.4 数据脱敏策略

#### 4.4.1 脱敏规则配置

```yaml
desensitization:
  rules:
    # 直接移除
    remove:
      - field: "idCard"        # 身份证号
      - field: "phone"         # 电话号码
      - field: "address"       # 详细地址
    
    # 泛化处理
    generalize:
      - field: "birth"
        strategy: "YEAR_ONLY"  # 只保留年份
      - field: "age"
        strategy: "RANGE_5"    # 5岁年龄段
    
    # 替换为假名
    pseudonymize:
      - field: "name"
        strategy: "HASH"       # SHA256哈希
      - field: "hospitalId"
        strategy: "TOKEN"      # 随机令牌
    
    # 保持原样（非敏感）
    keep:
      - field: "gender"
      - field: "icd10Code"
      - field: "diagnosisName"
```

#### 4.4.2 脱敏服务实现

```java
@Service
public class DesensitizationService {
    
    @Autowired
    private DesensitizationConfig config;
    
    /**
     * 对患者数据进行脱敏
     */
    public MedicalRecordDataContainer desensitize(MedicalRecordDataContainer data) {
        // 移除敏感字段
        removeSensitiveFields(data);
        
        // 泛化日期和年龄
        generalizeDatesAndAge(data);
        
        // 替换姓名为哈希
        pseudonymizeNames(data);
        
        return data;
    }
    
    private void removeSensitiveFields(MedicalRecordDataContainer data) {
        // 移除身份证号、电话、地址等
        data.getPatient().setIdCard(null);
        data.getPatient().setPhone(null);
        data.getPatient().setAddress(null);
    }
}
```

### 4.5 速率限制与配额管理

#### 4.5.1 套餐等级

| 套餐 | 日配额 | 并发限制 | 价格 |
|-----|--------|---------|------|
| **免费版** | 100次 | 5 QPS | ¥0 |
| **基础版** | 10,000次 | 20 QPS | ¥999/月 |
| **专业版** | 100,000次 | 50 QPS | ¥4,999/月 |
| **企业版** | 无限 | 200 QPS | 定制 |

#### 4.5.2 限流实现

```java
@Component
public class RateLimiter {
    
    private final Map<String, RateLimitConfig> configs;
    
    /**
     * 检查是否允许请求
     */
    public boolean allowRequest(String apiKey) {
        RateLimitConfig config = configs.get(apiKey);
        
        // 检查日配额
        if (config.getDailyUsed() >= config.getDailyLimit()) {
            throw new QuotaExceededException("日配额已用完");
        }
        
        // 检查并发限制
        if (!config.getSemaphore().tryAcquire()) {
            throw new RateLimitExceededException("并发限制");
        }
        
        return true;
    }
}
```

### 4.6 计费与账单

#### 4.6.1 计费模型

```yaml
billing:
  model: TIERED  # 阶梯计价
  
  tiers:
    - range: "0-1000"
      price_per_call: 0.01  # ¥0.01/次
    - range: "1001-10000"
      price_per_call: 0.008
    - range: "10001+"
      price_per_call: 0.005
  
  minimum_charge: 100  # 最低消费¥100/月
```

#### 4.6.2 账单生成

```java
@Service
public class BillingService {
    
    /**
     * 生成月度账单
     */
    public Invoice generateMonthlyInvoice(String developerId, YearMonth month) {
        // 统计API调用次数
        long totalCalls = apiUsageRepository.countByDeveloperAndMonth(
            developerId, month
        );
        
        // 计算费用
        BigDecimal amount = calculateCost(totalCalls);
        
        // 生成账单
        Invoice invoice = new Invoice();
        invoice.setDeveloperId(developerId);
        invoice.setBillingPeriod(month);
        invoice.setTotalCalls(totalCalls);
        invoice.setAmount(amount);
        invoice.setStatus("UNPAID");
        
        return invoice;
    }
}
```

---

## 5. 平台网关设计

### 5.1 网关架构

```
                    ┌─────────────────┐
                    │  Load Balancer  │
                    │   (Nginx/ALB)   │
                    └────────┬────────┘
                             │
              ┌──────────────┼──────────────┐
              │              │              │
     ┌────────▼────┐ ┌──────▼──────┐ ┌────▼────────┐
     │ Gateway     │ │ Gateway     │ │ Gateway     │
     │ Node 1      │ │ Node 2      │ │ Node 3      │
     └────────┬────┘ └──────┬──────┘ └────┬────────┘
              │              │              │
              └──────────────┼──────────────┘
                             │
              ┌──────────────┼──────────────┐
              │              │              │
     ┌────────▼────┐ ┌──────▼──────┐ ┌────▼────────┐
     │ Inbound     │ │ Core        │ │ Outbound    │
     │ Services    │ │ Services    │ │ Services    │
     └─────────────┘ └─────────────┘ └─────────────┘
```

### 5.2 网关功能

#### 5.2.1 路由规则

```yaml
spring:
  cloud:
    gateway:
      routes:
        # 医院侧路由
        - id: hospital-inbound
          uri: lb://inbound-service
          predicates:
            - Path=/api/v1/hospital/**
          filters:
            - HospitalAuthFilter
            - RateLimiterFilter
        
        # 开发者侧路由
        - id: developer-outbound
          uri: lb://outbound-service
          predicates:
            - Path=/api/v1/open/**
          filters:
            - OAuth2AuthFilter
            - QuotaCheckFilter
            - DesensitizationFilter
```

#### 5.2.2 过滤器链

```java
@Component
public class ApiGatewayFilters {
    
    /**
     * 1. 身份认证过滤器
     */
    @Bean
    public GlobalFilter authenticationFilter() {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getPath().value();
            
            if (path.startsWith("/api/v1/hospital")) {
                // 医院侧认证
                return authenticateHospital(exchange, chain);
            } else if (path.startsWith("/api/v1/open")) {
                // 开发者侧认证
                return authenticateDeveloper(exchange, chain);
            }
            
            return chain.filter(exchange);
        };
    }
    
    /**
     * 2. 速率限制过滤器
     */
    @Bean
    public GlobalFilter rateLimitFilter() {
        return (exchange, chain) -> {
            String apiKey = extractApiKey(exchange);
            
            if (!rateLimiter.allowRequest(apiKey)) {
                exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                return exchange.getResponse().setComplete();
            }
            
            return chain.filter(exchange);
        };
    }
    
    /**
     * 3. 审计日志过滤器
     */
    @Bean
    public GlobalFilter auditLogFilter() {
        return (exchange, chain) -> {
            AuditLog log = new AuditLog();
            log.setRequestId(UUID.randomUUID().toString());
            log.setTimestamp(LocalDateTime.now());
            log.setPath(exchange.getRequest().getPath().value());
            log.setMethod(exchange.getRequest().getMethod().toString());
            log.setIpAddress(exchange.getRequest().getRemoteAddress());
            
            // 记录请求
            auditLogRepository.save(log);
            
            return chain.filter(exchange)
                .doFinally(signalType -> {
                    // 记录响应
                    log.setResponseTime(Duration.between(log.getTimestamp(), LocalDateTime.now()));
                    auditLogRepository.update(log);
                });
        };
    }
}
```

---

## 6. 核心组件实现

### 6.1 统一数据提供者接口

```java
package com.medical.record.platform.provider;

import com.medical.record.dto.MedicalRecordDataContainer;
import java.util.List;

/**
 * 医疗数据提供者接口
 * 所有数据源适配器必须实现此接口
 */
public interface IDataProvider {
    
    /**
     * 获取提供者类型标识
     * @return 类型标识: database, rest, file
     */
    String getProviderType();
    
    /**
     * 配置数据源
     * @param config 数据源配置
     */
    void configure(DataSourceConfig config);
    
    /**
     * 获取单个患者的医疗记录数据
     * @param syxh 首页序号
     * @return 医疗数据容器
     */
    MedicalRecordDataContainer getPatientData(String syxh);
    
    /**
     * 批量获取患者医疗记录数据
     * @param syxhList 首页序号列表
     * @return 合并后的医疗数据容器
     */
    MedicalRecordDataContainer getBatchPatientData(List<String> syxhList);
    
    /**
     * 测试连接是否正常
     * @return true=连接成功, false=连接失败
     */
    boolean testConnection();
    
    /**
     * 关闭资源
     */
    void close();
}
```

### 6.2 数据提供者管理器

```java
@Component
public class DataProviderManager {
    
    private static final Logger logger = LoggerFactory.getLogger(DataProviderManager.class);
    
    private final Map<String, IDataProvider> providers = new ConcurrentHashMap<>();
    private IDataProvider defaultProvider;
    
    @Autowired
    private List<IDataProvider> dataProviderList;
    
    @PostConstruct
    public void init() {
        // 自动注册所有实现的IDataProvider
        for (IDataProvider provider : dataProviderList) {
            providers.put(provider.getProviderType(), provider);
            logger.info("注册数据提供者: {}", provider.getProviderType());
        }
        
        // 设置默认提供者
        if (!providers.isEmpty()) {
            this.defaultProvider = dataProviderList.get(0);
        }
    }
    
    public IDataProvider getProvider(String type) {
        IDataProvider provider = providers.get(type);
        return provider != null ? provider : defaultProvider;
    }
    
    public Map<String, Boolean> healthCheck() {
        Map<String, Boolean> results = new HashMap<>();
        for (Map.Entry<String, IDataProvider> entry : providers.entrySet()) {
            results.put(entry.getKey(), entry.getValue().testConnection());
        }
        return results;
    }
}
```

### 6.3 统一数据服务

```java
@Service
public class MedicalRecordDataServiceImpl implements IMedicalRecordDataService {
    
    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordDataServiceImpl.class);
    
    @Autowired(required = false)
    private DataProviderManager dataProviderManager;
    
    @Value("${medical.record.data.provider:database}")
    private String dataProviderType;
    
    @Override
    public MedicalRecordDataContainer getMedicalRecordData(String syxh) {
        // 优先使用配置的提供者
        if (dataProviderManager != null && !"database".equals(dataProviderType)) {
            IDataProvider provider = dataProviderManager.getProvider(dataProviderType);
            if (provider != null) {
                try {
                    return provider.getPatientData(syxh);
                } catch (Exception e) {
                    logger.error("数据提供者调用失败，降级到数据库查询", e);
                }
            }
        }
        
        // 降级到原有数据库Mapper方式
        return fetchAllMedicalRecordsFromDatabase(syxh);
    }
    
    @Override
    public CompletableFuture<MedicalRecordDataContainer> getMedicalRecordDataAsync(String syxh) {
        return CompletableFuture.supplyAsync(() -> getMedicalRecordData(syxh));
    }
}
```

---

## 7. 数据标准化与质量

### 7.1 数据转换流程

```
原始数据 (各医院格式)
   │
   ▼
┌─────────────────────┐
│ 数据提取             │
│ Extract              │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│ 数据清洗             │
│ Clean (去重/格式化)  │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│ 数据映射             │
│ Map (字段映射)       │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│ 数据验证             │
│ Validate (完整性检查)│
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│ MedicalRecordData   │
│ Container (标准格式) │
└─────────────────────┘
```

### 7.2 必需数据表结构

平台要求以下10类数据表（全部必需）：

1. **PATIENTS** - 患者基本信息
2. **DIAGNOSIS** - 诊断信息
3. **PROCEDURES** - 手术操作
4. **EMR_RECORD** - 电子病历
5. **MEDICAL_ORDERS** - 医嘱信息
6. **RIS_RESULTS** - 检查报告
7. **EXAM_RESULT** - 检验结果
8. **PATHOLOGY_REPORT** - 病理报告
9. **ECG_RESULT** - 心电图结果
10. **UNCATEGORIZED_SURGERIES** - 未归档手术

详细表结构请参考《数据库表结构规范文档》。

### 7.3 数据保留策略

#### 7.3.1 保留期限

- **院内医疗数据**: 保留 **1个月**
- **审计日志**: 保留 **1个月**
- **原始接入数据**: 保留 **1个月**

#### 7.3.2 自动清理任务

```java
@Component
public class DataRetentionScheduler {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    /**
     * 每天凌晨2点执行数据清理
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupOldData() {
        LocalDate cutoffDate = LocalDate.now().minusMonths(1);
        
        // 清理患者数据
        int patientCount = jdbcTemplate.update(
            "DELETE FROM PATIENTS WHERE CREATE_TIME < ?",
            cutoffDate
        );
        
        // 清理诊断数据
        int diagnosisCount = jdbcTemplate.update(
            "DELETE FROM DIAGNOSIS WHERE CREATE_TIME < ?",
            cutoffDate
        );
        
        // 清理审计日志
        int auditCount = jdbcTemplate.update(
            "DELETE FROM AUDIT_LOGS WHERE TIMESTAMP < ?",
            cutoffDate.atStartOfDay()
        );
        
        logger.info("数据清理完成: 患者{}条, 诊断{}条, 审计日志{}条",
            patientCount, diagnosisCount, auditCount);
    }
}
```

#### 7.3.3 配置项

```yaml
medical:
  record:
    retention:
      enabled: true
      period: 1  # 保留月数
      cleanup-cron: "0 0 2 * * ?"  # 每天凌晨2点清理
      tables:
        - PATIENTS
        - DIAGNOSIS
        - PROCEDURES
        - EMR_RECORD
        - MEDICAL_ORDERS
        - RIS_RESULTS
        - EXAM_RESULT
        - PATHOLOGY_REPORT
        - ECG_RESULT
        - UNCATEGORIZED_SURGERIES
        - AUDIT_LOGS
```

---

## 8. 安全与合规体系

### 8.1 多层安全防护

```
┌─────────────────────────────────────────────┐
│           多层安全防护体系                    │
├─────────────────────────────────────────────┤
│                                             │
│  L1: 网络安全                               │
│  ├─ TLS 1.3加密传输                         │
│  ├─ DDoS防护                                │
│  └─ WAF Web应用防火墙                       │
│                                             │
│  L2: 应用安全                               │
│  ├─ OAuth2/JWT认证                          │
│  ├─ RBAC权限控制                            │
│  └─ API签名验证                             │
│                                             │
│  L3: 数据安全                               │
│  ├─ 字段级脱敏                              │
│  ├─ 数据加密存储 (AES-256)                  │
│  └─ 数据水印追踪                            │
│                                             │
│  L4: 审计合规                               │
│  ├─ 全链路审计日志                          │
│  ├─ 异常行为检测                            │
│  └─ 合规性报告                              │
└─────────────────────────────────────────────┘
```

### 8.2 合规性要求

#### 8.2.1 法规遵循

- ✅ **《个人信息保护法》**: 最小化收集、明确告知、用户同意
- ✅ **《数据安全法》**: 数据分类分级、安全评估
- ✅ **《医疗健康数据安全指南》**: 医疗数据特殊保护
- ✅ **HIPAA** (国际标准): 健康保险流通与责任法案

#### 8.2.2 数据使用协议

```markdown
## 数据使用条款

1. **使用目的限制**: 仅用于AI医疗应用研发，不得用于其他商业用途
2. **禁止再分发**: 不得将数据转售、共享或公开披露
3. **安全义务**: 采取合理安全措施保护数据
4. **删除义务**: 合作终止后30天内删除所有数据
5. **审计权利**: 平台有权定期审计数据使用情况
6. **违约责任**: 违反条款将面临法律追责和高额赔偿
```

### 8.3 审计日志设计

```java
@Entity
@Table(name = "audit_logs")
public class AuditLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    private String requestId;
    private String developerId;
    private String hospitalId;
    private String apiPath;
    private String httpMethod;
    private String ipAddress;
    private LocalDateTime timestamp;
    private Duration responseTime;
    private Integer statusCode;
    private String userAgent;
    
    // 数据访问详情
    private String patientId;  // 脱敏后
    private String dataType;
    private Boolean desensitized;
    
    // 风险评估
    private String riskLevel;  // LOW/MEDIUM/HIGH
    private Boolean suspicious;
}
```

---

## 9. 性能优化策略

### 9.1 并行处理

#### 9.1.1 线程池配置

```java
@Configuration
public class ThreadPoolConfig {
    
    @Bean("dataFetchExecutor")
    public ExecutorService dataFetchExecutor() {
        return new ThreadPoolExecutor(
            10,  // 核心线程数
            20,  // 最大线程数
            60L, TimeUnit.SECONDS,  // 空闲线程存活时间
            new LinkedBlockingQueue<>(100),  // 队列容量
            new ThreadFactoryBuilder().setNameFormat("data-fetch-%d").build(),
            new ThreadPoolExecutor.CallerRunsPolicy()  // 拒绝策略
        );
    }
}
```

#### 9.1.2 并行查询示例

```java
public MedicalRecordDataContainer fetchAllMedicalRecords(String syxh) {
    ExecutorService executor = dataFetchExecutor;
    
    // 并行发起9个查询
    CompletableFuture<List<MainCode>> diagnosisFuture = 
        CompletableFuture.supplyAsync(() -> queryDiagnosis(syxh), executor);
    
    CompletableFuture<List<Procedures>> procedureFuture = 
        CompletableFuture.supplyAsync(() -> queryProcedures(syxh), executor);
    
    CompletableFuture<List<EmrRecord>> emrFuture = 
        CompletableFuture.supplyAsync(() -> queryEmrRecords(syxh), executor);
    
    // ... 其他查询
    
    // 等待所有查询完成
    CompletableFuture.allOf(
        diagnosisFuture, procedureFuture, emrFuture
        // ... 其他future
    ).join();
    
    // 组装结果
    MedicalRecordDataContainer container = new MedicalRecordDataContainer();
    container.setDiagnosisList(diagnosisFuture.join());
    container.setProceduresList(procedureFuture.join());
    container.setEmrRecordsList(emrFuture.join());
    
    return container;
}
```

### 9.2 Redis缓存架构

```
┌─────────────────────┐
│   应用服务           │
│   (Spring Boot)     │
└──────────┬──────────┘
           │ Cache Miss
           ▼
┌─────────────────────┐
│   Redis缓存          │  (TTL=1小时)
│   (分布式缓存)       │
└──────────┬──────────┘
           │ Cache Miss
           ▼
┌─────────────────────┐
│   数据源             │  (数据库/API/文件)
└─────────────────────┘
```

#### 9.2.1 缓存配置

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password: ${REDIS_PASSWORD}
    database: 0
    timeout: 3000ms
    lettuce:
      pool:
        max-active: 20
        max-idle: 10
        min-idle: 5
        max-wait: -1ms

medical:
  record:
    cache:
      enabled: true
      ttl: 3600  # 秒
      max-size: 10000
      key-prefix: "medical:patient:"
```

### 9.3 批量优化

```java
public MedicalRecordDataContainer getBatchPatientData(List<String> syxhList) {
    int batchSize = 20;
    List<List<String>> partitions = Lists.partition(syxhList, batchSize);
    
    MedicalRecordDataContainer combined = new MedicalRecordDataContainer();
    
    // 并行处理每个批次
    List<CompletableFuture<MedicalRecordDataContainer>> futures = 
        partitions.stream()
            .map(batch -> CompletableFuture.supplyAsync(
                () -> processBatch(batch), 
                executor
            ))
            .collect(Collectors.toList());
    
    // 等待所有批次完成并合并
    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    
    for (CompletableFuture<MedicalRecordDataContainer> future : futures) {
        mergeContainers(combined, future.join());
    }
    
    return combined;
}
```

---

## 10. 部署与运维

### 10.1 Docker部署

```yaml
# docker-compose.yml
version: '3.8'

services:
  app:
    image: medical-record-platform:latest
    ports:
      - "8080:8080"
    environment:
      - MEDICAL_RECORD_DATA_PROVIDER=database
      - SPRING_PROFILES_ACTIVE=prod
    volumes:
      - ./config:/app/config
      - ./data:/app/data
    depends_on:
      - redis
      - database
  
  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data
  
  database:
    image: mysql:8.0
    environment:
      - MYSQL_ROOT_PASSWORD=YourStrong@Passw0rd
      - MYSQL_DATABASE=medical_platform
    ports:
      - "3306:3306"
    volumes:
      - db-data:/var/lib/mysql
      - ./init.sql:/docker-entrypoint-initdb.d/init.sql

volumes:
  redis-data:
  db-data:
```

### 10.2 Kubernetes部署

```yaml
# k8s-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: medical-record-platform
spec:
  replicas: 3
  selector:
    matchLabels:
      app: medical-record
  template:
    metadata:
      labels:
        app: medical-record
    spec:
      containers:
      - name: app
        image: medical-record-platform:latest
        ports:
        - containerPort: 8080
        env:
        - name: MEDICAL_RECORD_DATA_PROVIDER
          valueFrom:
            configMapKeyRef:
              name: platform-config
              key: data-provider
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "1Gi"
            cpu: "1000m"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 10
          periodSeconds: 5
```

### 10.3 监控指标

> **注意**: 基础版本不集成复杂监控系统，可通过以下方式监控：
> - Spring Boot Actuator: 健康检查和基础指标
> - 应用日志: SLF4J + Logback 输出到文件
> - 数据库查询: 直接查询MySQL统计表

| 指标 | 检查方式 | 说明 |
|-----|---------|------|
| API响应时间 | 应用日志统计 | P95 < 2秒 |
| API错误率 | 应用日志统计 | < 1% |
| 数据脱敏成功率 | 审计日志查询 | 100% |
| 认证失败次数 | 审计日志查询 | 异常时告警 |
| 磁盘使用率 | 服务器监控 | < 80% |

---

## 11. 开发者指南

### 11.1 快速开始

#### 步骤1: 注册开发者账号

访问开发者门户：https://platform.medical-data.com/register

#### 步骤2: 创建应用

在控制台创建应用，获取 `client_id` 和 `client_secret`

#### 步骤3: 获取访问令牌

```bash
curl -X POST https://platform.medical-data.com/oauth/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=client_credentials&client_id=YOUR_CLIENT_ID&client_secret=YOUR_CLIENT_SECRET"
```

#### 步骤4: 调用API

```bash
curl -X GET "https://platform.medical-data.com/api/v1/patients/P001/medical-records" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "X-API-Key: YOUR_API_KEY"
```

### 11.2 SDK示例

#### Java SDK

```java
// 初始化客户端
MedicalPlatformClient client = new MedicalPlatformClient.Builder()
    .clientId("YOUR_CLIENT_ID")
    .clientSecret("YOUR_CLIENT_SECRET")
    .baseUrl("https://platform.medical-data.com")
    .build();

// 查询患者数据
MedicalRecordDataContainer data = client.getPatientData("P001");

// 批量查询
List<String> patientIds = Arrays.asList("P001", "P002", "P003");
MedicalRecordDataContainer batchData = client.getBatchPatientData(patientIds);
```

#### Python SDK

```python
from medical_platform import MedicalPlatformClient

# 初始化客户端
client = MedicalPlatformClient(
    client_id="YOUR_CLIENT_ID",
    client_secret="YOUR_CLIENT_SECRET",
    base_url="https://platform.medical-data.com"
)

# 查询患者数据
data = client.get_patient_data("P001")

# 批量查询
patient_ids = ["P001", "P002", "P003"]
batch_data = client.get_batch_patient_data(patient_ids)
```

### 11.3 开发者门户功能

- **API文档**: Swagger/OpenAPI规范文档
- **SDK下载**: Java/Python/Go等多语言SDK
- **控制台**: API密钥管理、用量监控、账单查看
- **沙箱环境**: 测试环境和Mock数据
- **社区论坛**: Q&A、最佳实践分享
- **支持中心**: 工单系统、技术文档

---

## 12. 实施路线图

> **重要更新**: 本路线图新增 **多医院适配策略框架** 相关任务，确保各医院能够便捷地接入平台。

### 12.1 第一阶段：核心平台搭建（4-6周）

**目标**: 建立双向开放的基础架构 + 多医院适配能力

**任务清单**:
- [x] ~~实现API网关（Spring Cloud Gateway）~~ ← 已有部分实现
- [ ] 实现Inbound数据提供者框架（配置驱动模式）
- [ ] **实现动态SQL生成器（DynamicSqlGenerator）**
- [ ] **实现字段映射配置管理服务**
- [ ] **实现自动视图生成器（ViewSqlGenerator）**
- [ ] 完成Outbound OpenAPI基础接口
- [ ] 实现数据脱敏服务
- [ ] 实现OAuth2认证体系
- [ ] 搭建开发者门户MVP

**多医院适配专项任务**:
| 任务 | 说明 | 优先级 |
|------|------|--------|
| 动态SQL生成器 | 根据映射配置生成兼容不同数据库的SQL | P0 |
| 字段映射配置管理 | 支持配置CRUD和持久化 | P0 |
| 自动视图生成 | 生成CREATE VIEW SQL | P1 |
| 配置验证工具 | 测试映射正确性 | P1 |
| 可视化配置控制台 | Web界面配置映射 | P2 |

**交付物**:
- 可运行的平台原型
- 基础API文档
- 医院接入SDK v0.1
- **多医院适配配置模板**

### 12.2 第二阶段：功能完善（4-6周）

**目标**: 完善核心功能，提升稳定性 + 扩大医院覆盖

**任务清单**:
- [ ] 实现完整的3种数据接入方式（JDBC/REST/文件）
- [ ] 完善数据标准化引擎（ICD编码、日期格式、字典映射）
- [ ] **完善多医院适配策略（支持MySQL/SQL Server/Oracle）**
- [ ] 实现速率限制和配额管理
- [ ] 实现计费系统
- [ ] 完善审计日志
- [ ] **完成对接测试工具（自动验证映射正确性）**
- [ ] 性能优化和压力测试

**多医院适配专项任务**:
| 任务 | 说明 | 优先级 |
|------|------|--------|
| 数据库兼容性完善 | 支持更多数据库函数差异 | P0 |
| 对接测试工具 | 自动执行连接、字段、数据测试 | P0 |
| 配置导入导出 | 支持Excel/YAML格式配置 | P1 |
| 配置版本管理 | 支持配置变更历史 | P2 |

**交付物**:
- 正式版平台v1.0
- 完整的API文档和SDK
- **首批医院适配配置（3-5家）**
- 性能测试报告

### 12.3 第三阶段：生态建设（持续）

**目标**: 拓展生态系统，商业化运营

**任务清单**:
- [ ] 签约首批试点医院（3-5家）← **使用新适配框架快速接入**
- [ ] 招募首批开发者（10-20家）
- [ ] 建立合作伙伴计划
- [ ] 推出增值服务（AI模型市场）
- [ ] 持续优化性能和安全性

**交付物**:
- 成功案例集
- 生态系统报告
- 商业化路线图

### 12.4 医院接入时间预估

使用新的适配框架后，医院接入时间大幅缩短：

| 医院类型 | 传统方式 | 新适配框架 | 提升 |
|---------|---------|-----------|------|
| 表结构相似 | 1-2周 | 1-2天 | **90%** |
| 表结构差异大 | 2-4周 | 3-5天 | **85%** |
| 需要视图改造 | 4-8周 | 1周 | **80%** |

---

## 附录

### A. 技术栈总览

| 类别 | 技术选型 | 说明 |
|-----|---------|------|
| **网关** | Spring Cloud Gateway | API路由、鉴权、限流 |
| **后端框架** | Spring Boot 3.2 + Spring Cloud | 微服务架构 |
| **认证授权** | Spring Security + OAuth2 + JWT | 身份认证和授权 |
| **数据库** | MySQL 8.0 | 主数据库（业务数据+审计日志） |
| **缓存** | Redis | 分布式缓存 |
| **文档** | Swagger/OpenAPI 3.0 | API文档自动生成 |
| **前端** | React + Ant Design | 开发者门户界面 |

### B. 关键类清单

| 类名 | 包路径 | 说明 |
|-----|--------|------|
| IHospitalDataProvider | platform.provider | 医院数据提供者接口 |
| IDataProvider | platform.provider | 通用数据提供者接口 |
| DataProviderManager | platform.provider | 提供者管理器 |
| DatabaseDataProvider | platform.provider.impl | 数据库提供者 |
| RestApiDataProvider | platform.provider.impl | REST API提供者 |
| FileImportDataProvider | platform.provider.impl | 文件导入提供者 |
| DesensitizationService | service.security | 数据脱敏服务 |
| RateLimiter | service.quota | 速率限制器 |
| BillingService | service.billing | 计费服务 |
| ApiGatewayFilters | gateway.filter | 网关过滤器 |

### C. 配置文件示例

```yaml
# application.yml
medical:
  record:
    # 当前使用的数据提供者类型
    data:
      provider: database  # database | rest | file
    
    # 数据库提供者配置
    database:
      enabled: true
      batch-size: 20
      query-timeout: 30
      connection-pool:
        max-size: 20
        min-idle: 5
    
    # REST API提供者配置
    rest:
      enabled: false
      base-url: https://api.hospital.com/api/v1
      api-key: ${API_KEY}
      timeout: 30000
      retry-count: 3
    
    # 文件导入提供者配置
    file:
      enabled: false
      data-directory: /data/hospital-exports
      file-format: csv  # csv | excel
      auto-reload: true
      reload-interval: 3600  # 秒
      encoding: UTF-8
    
    # 线程池配置
    thread-pool:
      core-size: 10
      max-size: 20
      queue-capacity: 100
      keep-alive-seconds: 60
    
    # 缓存配置
    cache:
      enabled: true
      ttl: 3600  # 秒
      max-size: 1000
    
    # 脱敏配置
    desensitization:
      enabled: true
      rules:
        remove: ["idCard", "phone", "address"]
        generalize: ["birth", "age"]
        pseudonymize: ["name"]
```

### D. 参考资料

- [Spring Boot官方文档](https://spring.io/projects/spring-boot)
- [Spring Cloud Gateway](https://spring.io/projects/spring-cloud-gateway)
- [OAuth2规范](https://oauth.net/2/)
- [MyBatis-Plus文档](https://baomidou.com/)
- [MySQL官方文档](https://dev.mysql.com/doc/)
- [Redis官方文档](https://redis.io/documentation)
- [设计模式：策略模式](https://refactoring.guru/design-patterns/strategy)
- [HIPAA合规指南](https://www.hhs.gov/hipaa/index.html)

### E. 版本历史

| 版本 | 日期 | 作者 | 说明 |
|-----|------|------|------|
| v1.0.0 | 2024-01-20 | 技术团队 | 初始版本 |
| v2.0.0 | 2024-01-20 | 架构组 | 升级为开放平台架构 |

---

**文档版本**: v2.0.0  
**最后更新**: 2024-01-20  
**维护团队**: 医疗数据开放平台架构组  
**联系方式**: 
- 📧 技术支持: support@medical-platform.com
- 📞 商务合作: business@medical-platform.com
- 🌐 官方网站: https://platform.medical-data.com
- 📚 开发者文档: https://docs.medical-platform.com
