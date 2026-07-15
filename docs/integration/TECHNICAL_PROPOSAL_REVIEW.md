# 医疗数据开放平台 - 技术方案评审文档

## 文档信息

| 项目 | 内容 |
|-----|------|
| 文档名称 | 医疗数据开放平台后端服务技术方案 |
| 版本 | v1.0 |
| 创建日期 | 2026-05-13 |
| 作者 | 技术架构组 |
| 状态 | 待评审 |

---

## 1. 项目现状分析

### 1.1 现有技术栈

#### 后端技术栈

| 技术 | 版本 | 用途 | 状态 |
|------|------|------|------|
| Spring Boot | 3.2.0 | 核心框架 | ✅ 已使用 |
| MyBatis-Plus | 3.5.8 | ORM框架 | ✅ 已使用 |
| Dynamic Datasource | 4.3.0 | 多数据源管理 | ✅ 已使用 |
| Druid | 1.2.21 | 连接池 | ✅ 已使用 |
| SQL Server | - | 主数据库 | ✅ 已使用 |
| H2 | 2.2.224 | 本地开发数据库 | ✅ 已使用 |
| Spring Security | - | 安全框架 | ⚠️ 已引入依赖，未配置 |
| OAuth2 Resource Server | - | OAuth2认证 | ⚠️ 已引入依赖，未配置 |
| JWT (jjwt) | 0.12.3 | JWT令牌 | ⚠️ 已引入依赖，未配置 |
| Spring Cloud Gateway | - | API网关 | ⚠️ 已引入依赖，未配置 |
| Redis | - | 缓存 | ⚠️ 已引入依赖，未配置 |
| SpringDoc | 2.3.0 | API文档 | ✅ 已使用 |
| Lombok | - | 代码简化 | ✅ 已使用 |
| Guava | 33.3.1 | 工具库 | ✅ 已使用 |

#### 前端技术栈

| 技术 | 版本 | 用途 | 状态 |
|------|------|------|------|
| React | 18.3.1 | UI框架 | ✅ 已使用 |
| TypeScript | 5.9.3 | 类型系统 | ✅ 已使用 |
| Vite | 8.0.0 | 构建工具 | ✅ 已使用 |
| Material-UI | 6.5.0 | UI组件库 | ✅ 已使用 |
| Tailwind CSS | 4.2.1 | 样式框架 | ✅ 已使用 |
| TanStack Query | 5.90.21 | 数据获取 | ✅ 已使用 |
| Zustand | 5.0.12 | 状态管理 | ✅ 已使用 |
| React Router DOM | 7.13.1 | 路由 | ✅ 已使用 |
| Axios | 1.13.6 | HTTP客户端 | ✅ 已使用 |

### 1.2 现有架构模式

#### 后端分层架构

```
Controller 层 (REST API)
    │  使用 @RestController + @RequestMapping
    │  返回 ResponseEntity<Result<T>> 或 ResponseEntity<ApiResponse<T>>
    │
    ▼
Service 层 (业务逻辑)
    │  接口定义: I*Service.java
    │  实现类: *ServiceImpl.java
    │  使用 @Service 注解
    │
    ▼
Mapper 层 (数据访问)
    │  使用 MyBatis-Plus BaseMapper
    │  接口定义在 mapper/ 包下
    │
    ▼
Entity 层 (数据实体)
    │  使用 @TableName 注解
    │  字段映射数据库列
```

#### 关键设计模式

| 模式 | 应用位置 | 说明 |
|------|---------|------|
| **策略模式** | `PatientDataSourceStrategy` | 支持JSON和数据库两种数据源切换 |
| **工厂模式** | `MedicalDataProcessorFactory` | 根据数据类型创建对应的处理器 |
| **模板方法** | `AbstractDataProcessor` | 定义数据处理的标准流程 |
| **拦截器** | `TokenAuthInterceptor` | 请求级别的Token认证 |

#### 现有API响应格式

项目存在两套响应格式：

1. **Result<T>**（旧格式，Controller层使用）
```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

2. **ApiResponse<T>**（新格式，Interceptor使用）
```json
{
  "code": 200,
  "message": "success",
  "data": { ... },
  "timestamp": "2024-03-27T09:30:00Z",
  "duration": 150
}
```

### 1.3 现有数据源架构

```
                    ┌─────────────────────────┐
                    │  PatientDataSourceConfig │
                    │  (配置数据源类型)         │
                    └────────────┬────────────┘
                                 │
                    ┌────────────▼────────────┐
                    │ PatientDataSourceStrategy│
                    │      Manager             │
                    └────────────┬────────────┘
                                 │
              ┌──────────────────┼──────────────────┐
              │                  │                  │
    ┌─────────▼────────┐ ┌──────▼───────┐ ┌────────▼────────┐
    │ JsonPatientDS    │ │ DatabasePatient│ │ (可扩展新策略)  │
    │ Strategy         │ │ DS Strategy   │ │                 │
    └──────────────────┘ └──────────────┘ └─────────────────┘
```

### 1.4 已完成的医院配置前端工作

| 文件 | 状态 | 说明 |
|------|------|------|
| `types/hospitalConfig.ts` | ✅ 已完成 | 医院配置类型定义 |
| `store/hospitalConfigStore.ts` | ✅ 已完成 | Zustand状态管理 |
| `services/api/hospitalConfig.ts` | ✅ 已完成 | API服务层 |
| `components/hospital-config/ConfigWizard.tsx` | ✅ 已完成 | 配置向导 |
| `components/hospital-config/HospitalInfoForm.tsx` | ✅ 已完成 | 医院信息表单 |
| `components/hospital-config/ConnectionConfig.tsx` | ✅ 已完成 | 连接配置 |
| `components/hospital-config/FieldMappingEditor.tsx` | ✅ 已完成 | 字段映射编辑器 |
| `components/hospital-config/ValidationPanel.tsx` | ✅ 已完成 | 测试验证面板 |
| `components/hospital-config/ConfigImportExport.tsx` | ✅ 已完成 | 导入导出 |
| `components/hospital-config/TemplateSelector.tsx` | ✅ 已完成 | 模板选择器 |
| `pages/HospitalConfigPage/index.tsx` | ✅ 已完成 | 配置主页面 |
| `App.tsx` 路由 | ✅ 已完成 | `/hospital/config` 路由 |

---

## 2. 技术方案设计

### 2.1 核心设计决策

#### 决策1：保持单体架构，模块化扩展

**背景**：项目当前是单体Spring Boot应用，pom.xml中已引入Spring Cloud Gateway、OAuth2、Redis等依赖。

**决策**：**不拆分为独立微服务**，在现有单体应用中通过包结构进行模块化扩展。

**理由**：
1. 项目规模适中，单体架构足以支撑当前业务量
2. 避免引入微服务带来的运维复杂度（服务发现、配置中心、分布式事务等）
3. 已引入的Spring Cloud Gateway等依赖可作为未来拆分的基础
4. 通过清晰的包边界保持代码可维护性，未来可平滑迁移到微服务

#### 决策2：复用现有Result/ApiResponse响应格式

**决策**：新接口统一使用 `ApiResponse<T>` 格式（含timestamp和duration字段），与TokenAuthInterceptor保持一致。

**理由**：
1. `ApiResponse` 已用于拦截器层，信息更丰富
2. 包含时间戳和处理耗时，便于监控和问题排查
3. 与开放平台文档规范一致

#### 决策3：扩展策略模式支持多医院数据源

**决策**：在现有 `PatientDataSourceStrategy` 基础上，扩展为支持多医院的 `HospitalDataProvider` 体系。

**理由**：
1. 复用现有的策略模式和工厂模式
2. 保持代码风格一致性
3. 降低学习成本和维护成本

#### 决策4：配置驱动，零代码适配

**决策**：医院字段映射、转换规则等全部通过配置管理，不硬编码。

**理由**：
1. 每个医院HIS系统表结构不同，硬编码无法适配
2. 配置化管理支持动态修改，无需重启服务
3. 降低医院接入的技术门槛

### 2.2 模块划分

```
src/main/java/com/medical/record/
│
├── controller/          # 现有Controller（保持不变）
│   ├── PatientController.java
│   ├── MedicalRecordController.java
│   └── ...
│
├── platform/            # 【新增】开放平台模块
│   ├── config/          # 平台配置管理
│   │   ├── HospitalConfigController.java    # 医院配置API
│   │   ├── HospitalConfigService.java       # 医院配置服务接口
│   │   ├── impl/HospitalConfigServiceImpl.java
│   │   └── TemplateConfigService.java       # 模板配置服务
│   │
│   ├── provider/        # 数据提供者（扩展现有策略模式）
│   │   ├── IHospitalDataProvider.java       # 医院数据提供者接口
│   │   ├── impl/
│   │   │   ├── JdbcDataProvider.java        # JDBC直连实现
│   │   │   ├── ApiDataProvider.java         # REST API实现
│   │   │   └── FileDataProvider.java        # 文件导入实现
│   │   └── DataProviderManager.java         # 提供者管理器
│   │
│   ├── mapping/         # 字段映射引擎
│   │   ├── FieldMappingEngine.java          # 字段映射核心引擎
│   │   ├── DynamicSqlGenerator.java         # 动态SQL生成器
│   │   └── TransformRuleExecutor.java       # 转换规则执行器
│   │
│   ├── validation/      # 数据校验
│   │   ├── DataQualityValidator.java        # 数据质量校验器
│   │   ├── ConnectionTester.java            # 连接测试器
│   │   └── FieldMappingValidator.java       # 字段映射校验器
│   │
│   ├── security/        # 安全认证（增强现有机制）
│   │   ├── ApiKeyAuthFilter.java            # API Key认证过滤器
│   │   ├── OAuth2Config.java                # OAuth2配置
│   │   └── RateLimiter.java                 # 速率限制
│   │
│   ├── api/             # 对外OpenAPI
│   │   ├── PatientDataController.java       # 患者数据API
│   │   ├── DiagnosisDataController.java     # 诊断数据API
│   │   └── desensitize/DataDesensitizer.java # 数据脱敏
│   │
│   ├── entity/          # 平台实体类
│   │   ├── HospitalInfo.java
│   │   ├── ConnectionConfig.java
│   │   ├── TableFieldMapping.java
│   │   ├── FieldMapping.java
│   │   └── ConfigTemplate.java
│   │
│   └── dto/             # 平台DTO
│       ├── request/
│       │   ├── HospitalConfigRequest.java
│       │   ├── ConnectionTestRequest.java
│       │   └── FieldMappingRequest.java
│       └── response/
│           ├── HospitalConfigResponse.java
│           ├── ConnectionTestResponse.java
│           └── ValidationReportResponse.java
│
├── service/             # 现有Service（保持不变）
├── mapper/              # 现有Mapper（保持不变）
├── entity/              # 现有Entity（保持不变）
├── config/              # 现有Config（保持不变）
└── common/              # 现有Common（保持不变）
```

### 2.3 数据库设计

#### 新增表（在现有数据库中）

基于 `DATABASE_DESIGN_EXPLANATION.md` 的设计，在现有数据库中新增以下管理表：

```sql
-- 医院信息表
CREATE TABLE hospital_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    hospital_code VARCHAR(50) NOT NULL UNIQUE,
    hospital_name VARCHAR(200) NOT NULL,
    data_source_type VARCHAR(20) NOT NULL,       -- database/rest/file
    database_type VARCHAR(20),                    -- mysql/sqlserver/oracle
    contact_person VARCHAR(50),
    contact_phone VARCHAR(20),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    enabled TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 连接配置表
CREATE TABLE connection_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    hospital_id BIGINT NOT NULL,
    config_type VARCHAR(20) NOT NULL,            -- database/api/file
    properties TEXT NOT NULL,                     -- JSON格式连接属性
    connection_timeout INT DEFAULT 30,
    read_timeout INT DEFAULT 60,
    max_connections INT DEFAULT 10,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (hospital_id) REFERENCES hospital_info(id)
);

-- 表字段映射表
CREATE TABLE table_field_mapping (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    hospital_id BIGINT NOT NULL,
    platform_table VARCHAR(50) NOT NULL,         -- 平台标准表名
    hospital_table VARCHAR(100) NOT NULL,        -- 医院实际表名
    use_view TINYINT DEFAULT 0,
    description VARCHAR(255),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (hospital_id) REFERENCES hospital_info(id)
);

-- 字段映射表
CREATE TABLE field_mapping (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    table_mapping_id BIGINT NOT NULL,
    platform_field VARCHAR(50) NOT NULL,         -- 平台标准字段名
    hospital_field VARCHAR(100) NOT NULL,        -- 医院实际字段名
    field_type VARCHAR(20) NOT NULL,             -- string/date/number/text
    required TINYINT DEFAULT 0,
    default_value VARCHAR(255),
    transform_rule TEXT,                          -- JSON格式转换规则
    description VARCHAR(255),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (table_mapping_id) REFERENCES table_field_mapping(id)
);

-- 配置模板表
CREATE TABLE config_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    data_source_type VARCHAR(20) NOT NULL,
    database_type VARCHAR(20),
    config_content LONGTEXT NOT NULL,            -- JSON格式完整配置
    is_default TINYINT DEFAULT 0,
    enabled TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### 2.4 API接口设计

#### 2.4.1 医院配置管理API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/platform/hospitals` | 获取医院列表 |
| GET | `/api/platform/hospitals/{id}` | 获取医院详情 |
| POST | `/api/platform/hospitals` | 创建医院配置 |
| PUT | `/api/platform/hospitals/{id}` | 更新医院配置 |
| DELETE | `/api/platform/hospitals/{id}` | 删除医院配置 |
| POST | `/api/platform/hospitals/{id}/test-connection` | 测试连接 |
| GET | `/api/platform/hospitals/{id}/export` | 导出配置 |
| POST | `/api/platform/hospitals/import` | 导入配置 |

#### 2.4.2 字段映射管理API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/platform/hospitals/{id}/mappings` | 获取字段映射列表 |
| POST | `/api/platform/hospitals/{id}/mappings` | 创建字段映射 |
| PUT | `/api/platform/hospitals/{id}/mappings/{mappingId}` | 更新字段映射 |
| DELETE | `/api/platform/hospitals/{id}/mappings/{mappingId}` | 删除字段映射 |
| POST | `/api/platform/hospitals/{id}/mappings/validate` | 验证字段映射 |

#### 2.4.3 模板管理API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/platform/templates` | 获取模板列表 |
| GET | `/api/platform/templates/{id}` | 获取模板详情 |
| POST | `/api/platform/templates` | 创建模板 |
| PUT | `/api/platform/templates/{id}` | 更新模板 |
| DELETE | `/api/platform/templates/{id}` | 删除模板 |

#### 2.4.4 对外OpenAPI（开发者侧）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/v1/patients/{syxh}` | 查询患者数据 |
| POST | `/api/v1/patients/batch` | 批量查询患者 |
| GET | `/api/v1/diagnoses/{syxh}` | 查询诊断数据 |
| GET | `/api/v1/procedures/{syxh}` | 查询手术数据 |

### 2.5 核心接口设计

#### IHospitalDataProvider（数据提供者接口）

```java
package com.medical.record.platform.provider;

/**
 * 医院数据提供者接口
 * 扩展现有PatientDataSourceStrategy模式，支持多医院、多接入方式
 */
public interface IHospitalDataProvider {

    /** 获取提供者类型 */
    String getProviderType();

    /** 配置数据源 */
    void configure(HospitalDataSourceConfig config);

    /** 提取患者数据 */
    RawPatientData extractPatientData(String syxh);

    /** 批量提取患者数据 */
    List<RawPatientData> extractBatchPatientData(List<String> syxhList);

    /** 测试连接 */
    ConnectionTestResult testConnection();

    /** 获取可用表列表 */
    List<String> getAvailableTables();

    /** 获取表字段列表 */
    List<FieldInfo> getTableFields(String tableName);

    /** 关闭资源 */
    void close();
}
```

#### FieldMappingEngine（字段映射引擎）

```java
package com.medical.record.platform.mapping;

/**
 * 字段映射引擎
 * 根据配置的映射规则，将医院原始数据转换为平台标准数据
 */
public class FieldMappingEngine {

    /**
     * 执行字段映射
     * @param rawData 医院原始数据
     * @param mappings 字段映射配置
     * @return 标准化后的数据
     */
    public Map<String, Object> executeMapping(
            Map<String, Object> rawData,
            List<FieldMapping> mappings);

    /**
     * 执行转换规则
     * @param value 原始值
     * @param rule 转换规则
     * @return 转换后的值
     */
    public Object executeTransform(Object value, TransformRule rule);

    /**
     * 生成动态SQL
     * @param tableMapping 表映射配置
     * @param fieldMappings 字段映射配置
     * @param conditionField 条件字段
     * @param conditionValue 条件值
     * @return 生成的SQL语句
     */
    public String generateSelectSql(
            TableFieldMapping tableMapping,
            List<FieldMapping> fieldMappings,
            String conditionField,
            String conditionValue);
}
```

### 2.6 数据流设计

```
医院HIS数据库
    │
    ▼
┌──────────────────────────────────────────────────────────────┐
│                    IHospitalDataProvider                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │ JdbcProvider │  │ ApiProvider │  │   FileProvider      │  │
│  │ (JDBC直连)   │  │ (REST API)  │  │   (文件导入)        │  │
│  └──────┬───────┘  └──────┬──────┘  └──────────┬──────────┘  │
│         │                 │                     │             │
│         └─────────────────┼─────────────────────┘             │
│                           │                                   │
│                           ▼                                   │
│              ┌─────────────────────────┐                      │
│              │    FieldMappingEngine    │                      │
│              │  • 字段名映射            │                      │
│              │  • 类型转换              │                      │
│              │  • 字典映射              │                      │
│              │  • 日期格式转换          │                      │
│              └────────────┬────────────┘                      │
│                           │                                   │
│                           ▼                                   │
│              ┌─────────────────────────┐                      │
│              │   DataQualityValidator   │                      │
│              │  • 必填字段检查          │                      │
│              │  • 数据类型校验          │                      │
│              │  • 数据完整性检查        │                      │
│              └────────────┬────────────┘                      │
└───────────────────────────┼──────────────────────────────────┘
                            │
                            ▼
              ┌─────────────────────────┐
              │   标准化患者数据          │
              │   (Map<String, Object>)  │
              └────────────┬────────────┘
                            │
              ┌─────────────┼─────────────┐
              │             │             │
              ▼             ▼             ▼
        ┌──────────┐ ┌──────────┐ ┌──────────┐
        │ 内部查询  │ │ 数据缓存  │ │ OpenAPI  │
        │ (现有)    │ │ (Redis)  │ │ (对外)   │
        └──────────┘ └──────────┘ └──────────┘
```

---

## 3. 实施计划

### 3.1 分阶段实施

#### 阶段一：核心基础设施（第1-2周）

**目标**：搭建平台基础框架，实现配置管理功能

| 任务 | 优先级 | 预估工时 |
|------|--------|---------|
| 创建 `platform` 包结构 | P0 | 0.5天 |
| 实现数据库表（hospital_info等4张表） | P0 | 1天 |
| 实现 `HospitalConfigController` + Service | P0 | 2天 |
| 实现 `ConnectionTester` 连接测试 | P0 | 1天 |
| 实现 `ConfigTemplateService` 模板管理 | P1 | 1天 |
| 实现配置导入导出功能 | P1 | 1天 |
| 编写单元测试 | P0 | 1天 |

**验收标准**：
- [ ] 医院配置CRUD接口正常
- [ ] 连接测试功能正常
- [ ] 模板管理功能正常
- [ ] 配置导入导出正常
- [ ] 单元测试覆盖率 ≥ 80%

#### 阶段二：数据提供者框架（第3-4周）

**目标**：实现多医院数据源适配能力

| 任务 | 优先级 | 预估工时 |
|------|--------|---------|
| 实现 `IHospitalDataProvider` 接口 | P0 | 0.5天 |
| 实现 `JdbcDataProvider`（JDBC直连） | P0 | 2天 |
| 实现 `DataProviderManager` 管理器 | P0 | 1天 |
| 实现 `FieldMappingEngine` 映射引擎 | P0 | 2天 |
| 实现 `DynamicSqlGenerator` SQL生成器 | P0 | 2天 |
| 实现 `TransformRuleExecutor` 转换规则 | P1 | 1天 |
| 集成测试（多数据库类型） | P0 | 1天 |

**验收标准**：
- [ ] 支持MySQL/SQL Server/Oracle三种数据库
- [ ] 字段映射正确率达到100%
- [ ] 转换规则（日期格式、字典映射等）正常工作
- [ ] 集成测试通过

#### 阶段三：数据校验与安全（第5-6周）

**目标**：完善数据质量校验和安全认证机制

| 任务 | 优先级 | 预估工时 |
|------|--------|---------|
| 实现 `DataQualityValidator` 质量校验 | P0 | 2天 |
| 实现 `FieldMappingValidator` 映射校验 | P1 | 1天 |
| 增强 `ApiKeyAuthFilter` API Key认证 | P0 | 1天 |
| 配置 `OAuth2Config` OAuth2认证 | P1 | 1天 |
| 实现 `RateLimiter` 速率限制 | P1 | 1天 |
| 实现 `DataDesensitizer` 数据脱敏 | P0 | 2天 |
| 安全测试 | P0 | 1天 |

**验收标准**：
- [ ] 数据质量校验覆盖率 ≥ 95%
- [ ] API Key认证正常工作
- [ ] 数据脱敏覆盖率100%
- [ ] 速率限制功能正常

#### 阶段四：对外API与前端对接（第7-8周）

**目标**：完成对外OpenAPI和前后端联调

| 任务 | 优先级 | 预估工时 |
|------|--------|---------|
| 实现 `PatientDataController` 患者数据API | P0 | 2天 |
| 实现 `DiagnosisDataController` 诊断数据API | P1 | 1天 |
| 前后端联调（医院配置页面） | P0 | 2天 |
| API文档生成（SpringDoc） | P1 | 0.5天 |
| 端到端测试 | P0 | 1天 |

**验收标准**：
- [ ] OpenAPI接口正常响应
- [ ] 前端配置页面与后端完整对接
- [ ] API文档完整可用
- [ ] 端到端测试通过

### 3.2 总工时估算

| 阶段 | 内容 | 预估工时 |
|------|------|---------|
| 阶段一 | 核心基础设施 | 7.5天 |
| 阶段二 | 数据提供者框架 | 9.5天 |
| 阶段三 | 数据校验与安全 | 9天 |
| 阶段四 | 对外API与前端对接 | 6.5天 |
| **合计** | | **32.5天** |

---

## 4. 风险评估与缓解措施

### 4.1 技术风险

| 风险 | 影响 | 概率 | 缓解措施 |
|------|------|------|---------|
| 多数据库兼容性问题 | 高 | 中 | 1. 使用MyBatis Dynamic SQL适配不同数据库方言<br>2. 建立多数据库测试环境<br>3. 优先支持MySQL和SQL Server |
| 动态SQL注入风险 | 高 | 低 | 1. 使用参数化查询<br>2. 对表名/字段名进行白名单校验<br>3. 代码审查 |
| 大数据量性能问题 | 中 | 中 | 1. 分页查询<br>2. Redis缓存热点数据<br>3. 异步批量处理 |
| 医院数据库连接不稳定 | 中 | 高 | 1. 连接池管理<br>2. 重试机制<br>3. 熔断降级 |

### 4.2 业务风险

| 风险 | 影响 | 概率 | 缓解措施 |
|------|------|------|---------|
| 医院表结构频繁变更 | 高 | 中 | 1. 配置化管理，支持快速调整<br>2. 字段映射校验告警<br>3. 版本管理 |
| 数据质量不达标 | 中 | 高 | 1. 完善的质量校验规则<br>2. 数据质量报告<br>3. 人工审核兜底 |
| 医院配合度不足 | 高 | 中 | 1. 提供详细的接入文档<br>2. 预设模板降低门槛<br>3. 技术支持通道 |

### 4.3 兼容性风险

| 风险 | 影响 | 概率 | 缓解措施 |
|------|------|------|---------|
| 与现有代码冲突 | 高 | 低 | 1. 新增代码放在独立 `platform` 包下<br>2. 不修改现有Controller/Service<br>3. 充分的回归测试 |
| 响应格式不一致 | 中 | 低 | 1. 新接口统一使用 `ApiResponse<T>`<br>2. 旧接口保持不变 |
| 数据库表冲突 | 中 | 低 | 1. 新表使用独立前缀或命名规范<br>2. 不影响现有表结构 |

---

## 5. 与现有系统的集成方案

### 5.1 集成点

```
现有系统                          新增平台模块
─────────                        ────────────

PatientController                HospitalConfigController
    │                                │
    ▼                                ▼
IPatientService                 HospitalConfigService
    │                                │
    ▼                                ▼
PatientDataSourceStrategy       IHospitalDataProvider
    │                                │
    ├── JsonPatientDS               ├── JdbcDataProvider
    └── DatabasePatientDS           ├── ApiDataProvider
                                    └── FileDataProvider
                                         │
                                         ▼
                                    FieldMappingEngine
                                         │
                                         ▼
                                    DataQualityValidator
```

### 5.2 集成原则

1. **不修改现有代码**：新增功能全部放在 `com.medical.record.platform` 包下
2. **复用现有基础设施**：复用MyBatis-Plus、Dynamic Datasource、Druid等
3. **渐进式替换**：`IHospitalDataProvider` 可与现有 `PatientDataSourceStrategy` 并存
4. **统一响应格式**：新接口使用 `ApiResponse<T>`，旧接口保持不变

### 5.3 配置集成

在 `application.yml` 中新增平台配置段：

```yaml
# 开放平台配置
platform:
  # 数据提供者配置
  provider:
    # 默认连接超时（秒）
    default-connection-timeout: 30
    # 默认读取超时（秒）
    default-read-timeout: 60
    # 最大重试次数
    max-retry-count: 3
  
  # 数据质量校验配置
  validation:
    # 是否启用质量校验
    enabled: true
    # 质量分数阈值（低于此值告警）
    quality-threshold: 80
  
  # API安全配置
  security:
    # API Key有效期（天）
    api-key-expire-days: 365
    # 默认速率限制（次/分钟）
    default-rate-limit: 100
```

---

## 6. 代码规范对齐

### 6.1 命名规范（遵循现有规范）

| 类型 | 规范 | 示例 |
|------|------|------|
| Controller | `XxxController` | `HospitalConfigController` |
| Service接口 | `IXxxService` | `IHospitalConfigService` |
| Service实现 | `XxxServiceImpl` | `HospitalConfigServiceImpl` |
| Mapper | `XxxMapper` | `HospitalInfoMapper` |
| Entity | `Xxx` | `HospitalInfo` |
| Request DTO | `XxxRequest` | `HospitalConfigRequest` |
| Response DTO | `XxxResponse` | `HospitalConfigResponse` |

### 6.2 注解规范（遵循现有规范）

- Controller层：`@RestController` + `@RequestMapping`
- Service层：`@Service`
- 依赖注入：`@Autowired` 构造器注入
- 日志：`LoggerFactory.getLogger()`
- 参数校验：`@Valid` + `@NotBlank` 等

### 6.3 响应格式（使用ApiResponse）

```java
@GetMapping("/{id}")
public ResponseEntity<ApiResponse<HospitalConfigResponse>> getHospital(@PathVariable Long id) {
    HospitalConfigResponse config = hospitalConfigService.getById(id);
    return ResponseEntity.ok(ApiResponse.success(config));
}
```

---

## 7. 评审检查清单

### 7.1 架构评审

- [ ] 模块划分是否合理
- [ ] 与现有架构的集成方式是否可行
- [ ] 数据流设计是否完整
- [ ] 扩展性是否满足未来需求

### 7.2 技术评审

- [ ] 技术选型是否与现有技术栈一致
- [ ] 数据库设计是否合理
- [ ] API接口设计是否规范
- [ ] 安全机制是否完善

### 7.3 实施评审

- [ ] 工时估算是否合理
- [ ] 风险识别是否全面
- [ ] 缓解措施是否有效
- [ ] 验收标准是否明确

### 7.4 代码规范评审

- [ ] 命名规范是否与现有代码一致
- [ ] 注解使用是否规范
- [ ] 响应格式是否统一
- [ ] 日志规范是否一致

---

## 8. 附录

### 8.1 参考文档

- [ARCHITECTURE.md](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/ARCHITECTURE.md) - 系统架构文档
- [OPEN_PLATFORM_COMPLETE_GUIDE.md](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/docs/integration/OPEN_PLATFORM_COMPLETE_GUIDE.md) - 开放平台完整指南
- [DATABASE_DESIGN_EXPLANATION.md](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/docs/integration/DATABASE_DESIGN_EXPLANATION.md) - 数据库设计说明
- [DATABASE_PROVIDER_CONFIG_GUIDE.md](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/docs/integration/DATABASE_PROVIDER_CONFIG_GUIDE.md) - 数据库提供者配置指南
- [DETAILED_IMPLEMENTATION_PLAN.md](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/docs/integration/DETAILED_IMPLEMENTATION_PLAN.md) - 详细实施计划
- [HOSPITAL_INTEGRATION_CONFIG_UI.md](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/docs/integration/HOSPITAL_INTEGRATION_CONFIG_UI.md) - 医院配置UI设计

### 8.2 关键代码参考

- [PatientController.java](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/src/main/java/com/medical/record/controller/PatientController.java) - Controller层参考
- [PatientServiceImpl.java](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/src/main/java/com/medical/record/service/impl/PatientServiceImpl.java) - Service层参考
- [TokenAuthInterceptor.java](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/src/main/java/com/medical/record/interceptor/TokenAuthInterceptor.java) - 安全拦截器参考
- [ApiResponse.java](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/src/main/java/com/medical/record/common/ApiResponse.java) - 响应格式参考