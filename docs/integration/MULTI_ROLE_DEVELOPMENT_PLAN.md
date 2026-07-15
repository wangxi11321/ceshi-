# 医院数据集成系统 - 多角色协作开发方案

## 文档信息

| 项目 | 内容 |
|-----|------|
| 文档名称 | 医院数据集成系统多角色协作开发方案 |
| 版本 | V1.0 |
| 创建日期 | 2026-05-13 |
| 作者 | 技术架构组 |
| 依赖文档 | 全部 8 份技术文档（见附录） |
| 状态 | 待评审 |

---

## 第一部分：全面需求分析

### 1. 项目背景与目标

本项目旨在构建一套医院数据集成系统，核心目标是**将多家医院异构 HIS 系统的医疗数据统一接入平台**，实现数据的标准化采集、转换、校验和输出。系统需要支持 JDBC 直连、REST API、文件导入三种接入方式，覆盖 10 张标准医疗数据表。

### 2. 功能需求矩阵

#### 2.1 医院管理域

| 需求编号 | 需求描述 | 优先级 | 来源文档 |
|---------|---------|--------|---------|
| F-HOSP-001 | 医院基本信息注册与管理（名称、编码、联系人） | P0 | TECHNICAL_PROPOSAL_REVIEW.md §2.3 |
| F-HOSP-002 | 医院列表查询、搜索、分页 | P0 | HOSPITAL_INTEGRATION_CONFIG_UI.md §2.2 |
| F-HOSP-003 | 医院状态管理（启用/停用） | P0 | TECHNICAL_PROPOSAL_REVIEW.md §2.3 |
| F-HOSP-004 | 医院接入方式配置（JDBC/API/File） | P0 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §3.1 |

#### 2.2 数据源配置域

| 需求编号 | 需求描述 | 优先级 | 来源文档 |
|---------|---------|--------|---------|
| F-DS-001 | JDBC 连接参数配置（地址、端口、库名、用户名、密码） | P0 | HOSPITAL_INTEGRATION_CONFIG_UI.md §2.3.3 |
| F-DS-002 | REST API 连接参数配置（URL、Token、超时） | P0 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §3.1 |
| F-DS-003 | 文件导入路径与格式配置 | P1 | HOSPITAL_INTEGRATION_CONFIG_UI.md §2.3.3 |
| F-DS-004 | 连接测试功能（验证网络连通性和认证） | P0 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §2.1 |
| F-DS-005 | 医院数据库表结构浏览（表名、字段、类型） | P0 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §2.1 |

#### 2.3 字段映射域

| 需求编号 | 需求描述 | 优先级 | 来源文档 |
|---------|---------|--------|---------|
| F-MAP-001 | 表级映射：平台标准表 → 医院实际表/视图 | P0 | HOSPITAL_DATA_INTEGRATION_SPEC.md §全文 |
| F-MAP-002 | 字段级映射：平台标准字段 → 医院实际字段 | P0 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §3.3 |
| F-MAP-003 | 转换规则配置：日期格式化（FORMAT） | P0 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §3.4 |
| F-MAP-004 | 转换规则配置：字典映射（DICT） | P0 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §3.4 |
| F-MAP-005 | 转换规则配置：表达式计算（EXPRESSION） | P2 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §3.4 |
| F-MAP-006 | 智能字段匹配（基于字段名相似度自动建议） | P1 | HOSPITAL_INTEGRATION_CONFIG_UI.md §3.1.4 |
| F-MAP-007 | 映射配置的导入/导出（YAML/JSON） | P1 | HOSPITAL_INTEGRATION_CONFIG_UI.md §3.2 |

#### 2.4 数据提取域

| 需求编号 | 需求描述 | 优先级 | 来源文档 |
|---------|---------|--------|---------|
| F-EXT-001 | 单患者全量数据提取（10张表） | P0 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §2.1 |
| F-EXT-002 | 批量患者数据提取（支持 IN 查询优化） | P0 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §2.1 |
| F-EXT-003 | 按表类型按需提取（仅提取指定表数据） | P1 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §2.1 |
| F-EXT-004 | 动态 SQL 生成（根据映射配置自动生成查询语句） | P0 | TECHNICAL_PROPOSAL_REVIEW.md §2.5 |

#### 2.5 数据校验域

| 需求编号 | 需求描述 | 优先级 | 来源文档 |
|---------|---------|--------|---------|
| F-VAL-001 | 必填字段完整性检查 | P0 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §2.1 |
| F-VAL-002 | 日期格式正确性校验 | P0 | HOSPITAL_DATA_INTEGRATION_SPEC.md §全文 |
| F-VAL-003 | 枚举值合法性校验（如性别仅允许"男"/"女"） | P0 | HOSPITAL_DATA_INTEGRATION_SPEC.md §全文 |
| F-VAL-004 | ICD 编码格式校验 | P1 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §2.1 |
| F-VAL-005 | 数据逻辑一致性校验（如出院日期≥入院日期） | P1 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §2.1 |
| F-VAL-006 | 校验报告生成（含逐字段错误详情） | P0 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §2.1 |

#### 2.6 配置管理域

| 需求编号 | 需求描述 | 优先级 | 来源文档 |
|---------|---------|--------|---------|
| F-CFG-001 | 配置模板管理（预置 SQL Server/API/CSV 模板） | P0 | HOSPITAL_INTEGRATION_CONFIG_UI.md §2.3.6 |
| F-CFG-002 | 配置保存与自动保存草稿 | P0 | HOSPITAL_INTEGRATION_CONFIG_UI.md §3.1.2 |
| F-CFG-003 | 配置导出（YAML/JSON 格式） | P0 | HOSPITAL_INTEGRATION_CONFIG_UI.md §3.2.1 |
| F-CFG-004 | 配置导入（含格式校验和预览） | P0 | HOSPITAL_INTEGRATION_CONFIG_UI.md §3.2.2 |
| F-CFG-005 | 接入向导（5步引导式配置流程） | P0 | PROTOTYPE_HOSPITAL_DATA_INTEGRATION.html |

#### 2.7 批量操作域

| 需求编号 | 需求描述 | 优先级 | 来源文档 |
|---------|---------|--------|---------|
| F-BAT-001 | 批量查询（≤50条同步，>50条异步） | P0 | CONTROLLER_BATCH_OPERATION_DESIGN.md |
| F-BAT-002 | 异步任务进度追踪 | P0 | CONTROLLER_BATCH_OPERATION_DESIGN.md |
| F-BAT-003 | 批量导出（CSV/Excel/JSON） | P1 | PROTOTYPE_HOSPITAL_DATA_INTEGRATION.html |
| F-BAT-004 | 部分成功语义（单条失败不影响其他） | P0 | CONTROLLER_BATCH_OPERATION_DESIGN.md |

#### 2.8 安全与监控域

| 需求编号 | 需求描述 | 优先级 | 来源文档 |
|---------|---------|--------|---------|
| F-SEC-001 | 密码字段加密存储 | P0 | HOSPITAL_INTEGRATION_CONFIG_UI.md §5.1 |
| F-SEC-002 | API Key 认证 | P0 | TECHNICAL_PROPOSAL_REVIEW.md §2.2 |
| F-SEC-003 | 数据脱敏（患者姓名等敏感字段） | P0 | TECHNICAL_PROPOSAL_REVIEW.md §2.2 |
| F-SEC-004 | 操作审计日志 | P1 | HOSPITAL_INTEGRATION_CONFIG_UI.md §5.2 |
| F-MON-001 | 数据流全链路耗时监控 | P1 | PROTOTYPE_HOSPITAL_DATA_INTEGRATION.html |
| F-MON-002 | 连接池状态监控与告警 | P1 | PROTOTYPE_HOSPITAL_DATA_INTEGRATION.html |

### 3. 非功能需求

| 类别 | 需求 | 指标 |
|------|------|------|
| **性能** | 单患者查询响应时间 | P50 < 100ms, P99 < 500ms |
| **性能** | 批量查询（50条）响应时间 | < 2s |
| **性能** | 连接测试响应时间 | < 3s |
| **可用性** | 系统可用率 | ≥ 99.9% |
| **可用性** | 单医院故障隔离 | 不影响其他医院数据源 |
| **安全** | 数据传输加密 | HTTPS 强制 |
| **安全** | 数据库账号权限 | 只读账号，最小权限原则 |
| **兼容性** | 数据库类型支持 | SQL Server 2016+, MySQL 5.7+, Oracle 12c+ |
| **兼容性** | 浏览器支持 | Chrome 90+, Firefox 88+, Safari 14+, Edge 90+ |
| **可维护性** | 新增医院接入 | 纯配置化，无需修改代码 |
| **可维护性** | 新增接入方式 | 实现 IHospitalDataProvider 接口即可 |

### 4. 技术约束

| 约束 | 说明 | 来源 |
|------|------|------|
| **单体架构** | 不拆分为微服务，通过包结构模块化扩展 | TECHNICAL_PROPOSAL_REVIEW.md §2.1 决策1 |
| **渐进式迁移** | 现有 PatientDataSourceStrategy 保持不变，新体系独立运行 | IHOSPITAL_DATA_PROVIDER_INTEGRATION_PLAN.md §1.3 |
| **响应格式统一** | 新接口使用 ApiResponse\<T\> 格式 | TECHNICAL_PROPOSAL_REVIEW.md §2.1 决策2 |
| **折中数据容器** | Provider 返回 RawPatientData，Converter 产出 MedicalRecordDataContainer | MEDICAL_RECORD_CONTAINER_REUSE_EVALUATION.md §5 |
| **配置驱动** | 字段映射、转换规则全部配置化，不硬编码 | TECHNICAL_PROPOSAL_REVIEW.md §2.1 决策4 |
| **只读原则** | 所有医院数据源连接使用只读账号 | IHOSPITAL_DATA_PROVIDER_DESIGN.md §3.1 |

### 5. 数据规范

#### 5.1 10 张标准数据表

| 序号 | 表名 | 中文名 | 是否必配 | 数据特点 |
|------|------|--------|---------|---------|
| 1 | PATIENTS | 患者基本信息表 | ✅ 必配 | 单条记录 |
| 2 | DIAGNOSIS | 诊断信息表 | ✅ 必配 | 多条记录 |
| 3 | PROCEDURES | 手术操作表 | ✅ 必配 | 多条记录 |
| 4 | EMR_RECORD | 电子病历表 | ✅ 必配 | 多条记录 |
| 5 | MEDICAL_ORDERS | 医嘱信息表 | ✅ 必配 | 多条记录 |
| 6 | RIS_RESULTS | 检查报告表 | ✅ 必配 | 多条记录 |
| 7 | EXAM_RESULT | 检验结果表 | ✅ 必配 | 多条记录 |
| 8 | PATHOLOGY_REPORT | 病理报告表 | ✅ 必配 | 多条记录 |
| 9 | ECG_RESULT | 心电图结果表 | ✅ 必配 | 多条记录 |
| 10 | UNCATEGORIZED_SURGERIES | 未归档手术表 | ❌ 可选 | 多条记录 |

#### 5.2 核心字段规范（以 PATIENTS 为例）

| 字段名 | 类型 | 长度 | 必填 | 说明 |
|--------|------|------|------|------|
| SYXH | VARCHAR | 50 | ✅ | 首页序号（主键） |
| BLH | VARCHAR | 50 | ❌ | 病案号 |
| VISIT_ID | VARCHAR | 50 | ❌ | 就诊ID |
| HZXM | VARCHAR | 100 | ✅ | 患者姓名 |
| SEX | VARCHAR | 10 | ❌ | 性别（男/女） |
| BIRTH | VARCHAR | 20 | ❌ | 出生日期 |
| RYRQ | VARCHAR | 20 | ❌ | 入院日期 |
| CYRQ | VARCHAR | 20 | ❌ | 出院日期 |

---

## 第二部分：多角色协作体系设计

### 6. 角色总览

```
                          ┌─────────────────────┐
                          │   项目负责人 (PM)     │
                          │   统筹协调、进度管理   │
                          └──────────┬──────────┘
                                     │
              ┌──────────────────────┼──────────────────────┐
              │                      │                      │
    ┌─────────▼─────────┐  ┌────────▼────────┐  ┌─────────▼─────────┐
    │  系统架构师 (SA)   │  │  技术负责人 (TL) │  │  质量保证 (QA)     │
    │  架构设计、技术评审 │  │  代码审查、规范   │  │  测试策略、验收    │
    └─────────┬─────────┘  └────────┬────────┘  └─────────┬─────────┘
              │                      │                      │
              └──────────────────────┼──────────────────────┘
                                     │
         ┌───────────────────────────┼───────────────────────────┐
         │                           │                           │
┌────────▼────────┐  ┌───────────────▼──────────────┐  ┌────────▼────────┐
│ 后端-数据提供者  │  │   后端-配置管理与集成         │  │  前端开发工程师  │
│ (BE-Provider)   │  │   (BE-Config/Integration)    │  │  (FE-Developer) │
│                  │  │                              │  │                  │
│ IHospitalData    │  │ HospitalConfigController     │  │ ConfigWizard    │
│ Provider 接口    │  │ FieldMappingEngine            │  │ FieldMapping    │
│ JdbcDataProvider │  │ RawDataToEntityConverter     │  │ Editor          │
│ ApiDataProvider  │  │ PatientServiceImpl 集成       │  │ BatchOperation  │
│ FileDataProvider │  │ OpenAPI Controller           │  │ DataPreview     │
└────────┬─────────┘  └──────────────┬──────────────┘  └────────┬────────┘
         │                           │                           │
         └───────────────────────────┼───────────────────────────┘
                                     │
                          ┌──────────▼──────────┐
                          │   数据库工程师 (DBA)  │
                          │   表结构设计、迁移脚本 │
                          │   数据质量规则定义    │
                          └─────────────────────┘
```

### 7. 角色详细定义

---

#### 角色 1：系统架构师 (System Architect, SA)

**角色代号**：`SA`

**核心职责**：
- 整体系统架构设计与技术选型决策
- 模块边界划分与接口契约定义
- 技术方案评审与架构合规性审查
- 跨角色技术协调与冲突仲裁
- 非功能需求（性能、安全、可用性）的方案设计

**技术能力要求**：

| 能力项 | 要求等级 | 说明 |
|--------|---------|------|
| Spring Boot 架构设计 | ⭐⭐⭐⭐⭐ | 精通 Spring Boot 3.2 自动配置、条件装配 |
| 设计模式 | ⭐⭐⭐⭐⭐ | 策略模式、工厂模式、模板方法模式的实战经验 |
| 多数据源架构 | ⭐⭐⭐⭐ | Dynamic Datasource、Druid 连接池管理 |
| 医疗数据标准 | ⭐⭐⭐ | HL7/FHIR、ICD 编码体系基础了解 |
| 系统集成 | ⭐⭐⭐⭐ | REST API 设计、OAuth2 认证流程 |

**负责的技术决策**：
1. 确定「折中方案」为最终数据容器方案（MEDICAL_RECORD_CONTAINER_REUSE_EVALUATION.md §5）
2. 确定 `platform/` 包结构作为新模块的根包（TECHNICAL_PROPOSAL_REVIEW.md §2.2）
3. 确定 `ApiResponse<T>` 为统一响应格式（TECHNICAL_PROPOSAL_REVIEW.md §2.1 决策2）
4. 确定配置开关控制新旧体系共存（IHOSPITAL_DATA_PROVIDER_INTEGRATION_PLAN.md §2.1）

**主要交付物**：
- 系统架构设计文档（更新 TECHNICAL_PROPOSAL_REVIEW.md）
- 接口契约定义（IHospitalDataProvider 接口最终版）
- 数据流设计图（更新 IHOSPITAL_DATA_PROVIDER_INTEGRATION_PLAN.md §1.2）
- 技术选型决策记录

**协作关系**：
- 向 PM 汇报架构风险和技术债务
- 与 TL 共同制定编码规范
- 为 BE-Provider 定义 IHospitalDataProvider 接口契约
- 为 BE-Config 定义 FieldMappingEngine 接口契约
- 为 FE-Developer 定义 API 契约（请求/响应格式）
- 评审 DBA 的数据库设计

---

#### 角色 2：技术负责人 (Tech Lead, TL)

**角色代号**：`TL`

**核心职责**：
- 编码规范制定与执行监督
- 代码审查（Code Review）主审人
- 技术难点攻关与方案验证
- 开发环境与 CI/CD 流水线维护
- 团队技术能力提升与知识分享

**技术能力要求**：

| 能力项 | 要求等级 | 说明 |
|--------|---------|------|
| Java 高级编程 | ⭐⭐⭐⭐⭐ | 泛型、并发、Stream API、异常处理最佳实践 |
| Spring Boot 深度使用 | ⭐⭐⭐⭐⭐ | 条件注解、AOP、事务管理、异常处理 |
| MyBatis-Plus | ⭐⭐⭐⭐ | 动态 SQL、分页插件、乐观锁 |
| 代码质量工具 | ⭐⭐⭐⭐ | SonarQube、Checkstyle、SpotBugs |
| Git 工作流 | ⭐⭐⭐⭐ | Git Flow、Code Review 流程、冲突解决 |

**负责的规范制定**：
1. Java 编码规范（命名、注释、异常处理、日志）
2. Git 分支策略（feature/hotfix/release）
3. Code Review Checklist
4. 单元测试覆盖率要求（≥ 80%）
5. API 文档规范（SpringDoc 注解）

**主要交付物**：
- 编码规范文档
- Code Review 报告
- CI/CD 配置文件
- 技术难点攻关报告

**协作关系**：
- 审查所有角色的代码提交
- 与 SA 共同制定技术规范
- 为 BE-Provider/BE-Config/FE-Developer 提供技术指导
- 与 QA 共同制定测试策略

---

#### 角色 3：后端开发工程师 - 数据提供者 (BE-Provider)

**角色代号**：`BE-PROV`

**核心职责**：
- `IHospitalDataProvider` 接口的最终实现
- `JdbcDataProvider` 开发（JDBC 直连医院数据库）
- `ApiDataProvider` 开发（REST API 对接医院系统）
- `FileDataProvider` 开发（CSV/Excel 文件导入）
- `HospitalDataProviderManager` 开发（多医院实例管理）
- 数据提供者单元测试与集成测试

**技术能力要求**：

| 能力项 | 要求等级 | 说明 |
|--------|---------|------|
| JDBC 编程 | ⭐⭐⭐⭐⭐ | 多数据库兼容（SQL Server/MySQL/Oracle） |
| 连接池管理 | ⭐⭐⭐⭐ | Druid/HikariCP 配置与调优 |
| REST API 调用 | ⭐⭐⭐⭐ | RestTemplate/WebClient、重试机制 |
| 文件解析 | ⭐⭐⭐ | CSV/Excel 解析（Apache POI/OpenCSV） |
| 并发编程 | ⭐⭐⭐⭐ | 批量查询的并行优化、线程池管理 |

**负责的代码模块**：

```
src/main/java/com/medical/record/platform/provider/
├── IHospitalDataProvider.java          # 接口定义（与 SA 共同确定）
├── HospitalDataProviderManager.java    # 多医院实例管理器
├── impl/
│   ├── JdbcDataProvider.java           # JDBC 直连实现
│   ├── ApiDataProvider.java            # REST API 实现
│   └── FileDataProvider.java           # 文件导入实现
└── exception/
    └── DataProviderException.java      # 数据提供者异常体系
```

**关键实现规范**（必须遵循）：

1. **生命周期管理**：每个 Provider 必须正确实现 `initialize()` → `extract()` → `close()` 三段式生命周期
2. **连接池隔离**：每家医院使用独立的 Druid 连接池，故障隔离
3. **只读保证**：所有 SQL 查询必须是 SELECT，禁止写操作
4. **超时控制**：连接超时 30s、查询超时 60s、最大重试 3 次
5. **错误分级**：区分可恢复错误（超时、连接断开）与不可恢复错误（认证失败、表不存在）
6. **返回 RawPatientData**：Provider 只负责产出 `RawPatientData`（Map<String, String>），不构造实体

**与 SA 的接口契约**：
```java
// SA 定义的接口，BE-PROV 负责实现
public interface IHospitalDataProvider {
    void initialize(HospitalDataSourceConfig config);
    void close();
    boolean isReady();
    String getProviderType();
    String getHospitalCode();
    List<TableInfo> getAvailableTables();
    List<FieldInfo> getTableFields(String tableName);
    ConnectionTestResult testConnection();
    RawPatientData extractPatientData(String syxh);
    List<RawPatientData> extractBatchPatientData(List<String> syxhList);
    RawTableData extractTableData(String syxh, DataTableType tableType);
    ValidationReport validateData(RawPatientData data);
    ProviderStatistics getStatistics();
}
```

**与 BE-Config 的协作**：
- BE-Config 提供 `HospitalDataSourceConfig` 配置对象
- BE-Config 提供 `FieldMappingEngine` 用于字段名映射
- BE-Provider 调用 `FieldMappingEngine` 完成 hospitalField → platformField 转换

**与 FE-Developer 的协作**：
- 提供 `getAvailableTables()` 和 `getTableFields()` 支撑配置向导的表结构浏览
- 提供 `testConnection()` 支撑连接测试功能

---

#### 角色 4：后端开发工程师 - 配置管理与集成 (BE-Config)

**角色代号**：`BE-CONFIG`

**核心职责**：
- 医院配置管理 API 开发（HospitalConfigController）
- 字段映射引擎开发（FieldMappingEngine + DynamicSqlGenerator）
- 数据校验器开发（DataQualityValidator）
- `RawDataToEntityConverter` 开发（含 `toMedicalRecordDataContainer()`）
- `PatientServiceImpl` 集成改造（新增 HospitalDataProvider 分支）
- 对外 OpenAPI 开发（PatientDataController 等）
- 安全认证增强（ApiKeyAuthFilter、数据脱敏）

**技术能力要求**：

| 能力项 | 要求等级 | 说明 |
|--------|---------|------|
| Spring MVC/REST | ⭐⭐⭐⭐⭐ | Controller 设计、参数校验、异常处理 |
| MyBatis-Plus | ⭐⭐⭐⭐ | 动态 SQL、分页、条件构造器 |
| 数据转换 | ⭐⭐⭐⭐ | Map ↔ Entity 转换、类型适配 |
| Spring Security | ⭐⭐⭐ | OAuth2、JWT、API Key 认证 |
| 数据校验 | ⭐⭐⭐ | Bean Validation、自定义校验器 |

**负责的代码模块**：

```
src/main/java/com/medical/record/platform/
├── config/
│   ├── HospitalConfigController.java       # 医院配置 CRUD API
│   ├── HospitalConfigService.java          # 配置服务接口
│   └── impl/HospitalConfigServiceImpl.java # 配置服务实现
├── mapping/
│   ├── FieldMappingEngine.java             # 字段映射核心引擎
│   ├── DynamicSqlGenerator.java            # 动态 SQL 生成器
│   └── TransformRuleExecutor.java          # 转换规则执行器
├── converter/
│   └── RawDataToEntityConverter.java       # RawPatientData → Entity 转换器
├── validation/
│   ├── DataQualityValidator.java           # 数据质量校验器
│   ├── ConnectionTester.java               # 连接测试器
│   └── FieldMappingValidator.java          # 字段映射校验器
├── api/
│   ├── PatientDataController.java          # 对外患者数据 API
│   └── desensitize/DataDesensitizer.java   # 数据脱敏
├── security/
│   ├── ApiKeyAuthFilter.java               # API Key 认证
│   └── RateLimiter.java                    # 速率限制
├── entity/
│   ├── HospitalInfo.java                   # 医院信息实体
│   ├── ConnectionConfig.java               # 连接配置实体
│   ├── TableFieldMapping.java              # 表映射实体
│   ├── FieldMapping.java                   # 字段映射实体
│   └── ConfigTemplate.java                 # 配置模板实体
└── dto/
    ├── request/                            # 请求 DTO
    └── response/                           # 响应 DTO
```

**关键实现规范**（必须遵循）：

1. **响应格式统一**：所有 API 返回 `ApiResponse<T>` 格式（含 timestamp 和 duration）
2. **折中方案实现**：`RawDataToEntityConverter` 必须提供 `toMedicalRecordDataContainer()` 方法
3. **集成代码一致性**：`PatientServiceImpl` 中新增分支的后续处理链代码必须与 `DatabasePatientDataSourceStrategy:L85-L99` 完全一致
4. **配置驱动**：字段映射、转换规则全部从数据库/配置文件读取，不硬编码
5. **密码加密**：数据库密码使用 AES 加密存储
6. **数据脱敏**：患者姓名、身份证号等敏感字段在 API 输出时脱敏

**与 BE-Provider 的协作**：
- BE-Config 提供 `HospitalDataSourceConfig` → BE-Provider 使用配置初始化连接
- BE-Config 提供 `FieldMappingEngine` → BE-Provider 调用引擎完成字段映射
- BE-Provider 返回 `RawPatientData` → BE-Config 的 `RawDataToEntityConverter` 转换为实体

**与 FE-Developer 的协作**：
- 提供医院配置 CRUD API（对应前端医院管理页面）
- 提供字段映射 CRUD API（对应前端字段映射编辑器）
- 提供连接测试 API（对应前端连接测试按钮）
- 提供模板管理 API（对应前端模板选择器）

---

#### 角色 5：前端开发工程师 (FE-Developer)

**角色代号**：`FE-DEV`

**核心职责**：
- 配置向导页面开发（5步引导流程）
- 医院管理页面开发（列表、搜索、状态管理）
- 字段映射编辑器开发（表映射、字段映射、转换规则配置）
- 数据预览页面开发（分页浏览、质量评分展示）
- 批量操作页面开发（批量查询、异步任务、批量导出）
- 数据流监控页面开发（全链路耗时、告警列表）
- 配置导入/导出功能开发

**技术能力要求**：

| 能力项 | 要求等级 | 说明 |
|--------|---------|------|
| React 18 + TypeScript | ⭐⭐⭐⭐⭐ | Hooks、泛型、类型安全 |
| Zustand 状态管理 | ⭐⭐⭐⭐ | 多 Store 协作、中间件 |
| TanStack Query | ⭐⭐⭐⭐ | 缓存策略、乐观更新 |
| Tailwind CSS | ⭐⭐⭐⭐ | 响应式布局、设计系统 |
| 表单处理 | ⭐⭐⭐⭐ | React Hook Form、复杂表单验证 |

**负责的前端模块**：

```
src/
├── pages/
│   └── HospitalConfigPage/
│       └── index.tsx                      # 配置主页面（路由容器）
├── components/
│   └── hospital-config/
│       ├── ConfigWizard.tsx               # 5步配置向导
│       ├── HospitalInfoForm.tsx            # 医院信息表单
│       ├── ConnectionConfig.tsx            # 连接配置表单
│       ├── FieldMappingEditor.tsx          # 字段映射编辑器
│       ├── ValidationPanel.tsx             # 测试验证面板
│       ├── ConfigImportExport.tsx          # 导入导出组件
│       ├── TemplateSelector.tsx            # 模板选择器
│       ├── DataPreview.tsx                 # 数据预览
│       ├── BatchOperation.tsx              # 批量操作
│       └── DataFlowMonitor.tsx             # 数据流监控
├── store/
│   └── hospitalConfigStore.ts             # Zustand 状态管理
├── services/
│   └── api/
│       └── hospitalConfig.ts              # API 服务层
└── types/
    └── hospitalConfig.ts                  # TypeScript 类型定义
```

**关键实现规范**（必须遵循）：

1. **参照原型开发**：所有页面布局和交互必须参照 `PROTOTYPE_HOSPITAL_DATA_INTEGRATION.html`
2. **表单验证**：实时验证 + 提交验证，错误信息字段级展示
3. **自动保存**：每 30 秒自动保存草稿到 localStorage
4. **连接测试反馈**：点击测试按钮 → 显示加载状态 → 成功绿色/失败红色
5. **字段映射交互**：支持拖拽排序、批量添加/删除、智能匹配建议
6. **响应式适配**：桌面端 1920px+、平板端 768px+、移动端 320px+
7. **数据脱敏展示**：患者姓名显示为「张**」格式

**与 BE-Config 的 API 契约**：

| 前端功能 | API 端点 | 方法 |
|---------|---------|------|
| 医院列表 | `/api/platform/hospitals` | GET |
| 创建医院 | `/api/platform/hospitals` | POST |
| 更新医院 | `/api/platform/hospitals/{id}` | PUT |
| 测试连接 | `/api/platform/hospitals/{id}/test-connection` | POST |
| 获取映射 | `/api/platform/hospitals/{id}/mappings` | GET |
| 保存映射 | `/api/platform/hospitals/{id}/mappings` | POST |
| 获取模板 | `/api/platform/templates` | GET |
| 导出配置 | `/api/platform/hospitals/{id}/export` | GET |
| 导入配置 | `/api/platform/hospitals/import` | POST |

---

#### 角色 6：数据库工程师 (DBA)

**角色代号**：`DBA`

**核心职责**：
- 新增管理表的设计与 DDL 编写
- 数据库迁移脚本编写（Flyway/Liquibase）
- 索引优化建议
- 数据质量规则定义（与 BE-Config 协作）
- 医院数据源兼容性验证（SQL Server/MySQL/Oracle）

**技术能力要求**：

| 能力项 | 要求等级 | 说明 |
|--------|---------|------|
| SQL 设计与优化 | ⭐⭐⭐⭐⭐ | 表设计、索引优化、执行计划分析 |
| 多数据库兼容 | ⭐⭐⭐⭐ | SQL Server/MySQL/Oracle 语法差异处理 |
| 数据迁移工具 | ⭐⭐⭐⭐ | Flyway/Liquibase 版本管理 |
| 医疗数据建模 | ⭐⭐⭐ | 患者、诊断、手术等医疗领域建模 |

**负责的数据库对象**：

```sql
-- 4 张新增管理表（在现有数据库中）
hospital_info           # 医院基本信息
connection_config       # 连接配置（JSON 存储）
table_field_mapping     # 表级映射配置
field_mapping           # 字段级映射配置
config_template         # 配置模板

-- 索引建议
CREATE INDEX idx_hospital_code ON hospital_info(hospital_code);
CREATE INDEX idx_hospital_status ON hospital_info(status, enabled);
CREATE INDEX idx_mapping_hospital ON table_field_mapping(hospital_id);
CREATE INDEX idx_field_mapping_table ON field_mapping(table_mapping_id);
```

**主要交付物**：
- DDL 脚本（含索引、约束）
- 数据库迁移脚本（V1.0__init_hospital_config.sql）
- 数据字典文档
- 数据质量规则清单

**协作关系**：
- 与 SA 评审数据库设计
- 与 BE-Config 协作定义实体字段与数据库列的映射
- 与 BE-Provider 协作验证多数据库兼容性

---

#### 角色 7：质量保证工程师 (QA)

**角色代号**：`QA`

**核心职责**：
- 测试策略制定与测试计划编写
- 集成测试用例设计与执行
- 端到端测试场景设计
- 性能测试与压力测试
- Bug 跟踪与回归测试
- 验收标准制定

**技术能力要求**：

| 能力项 | 要求等级 | 说明 |
|--------|---------|------|
| 自动化测试 | ⭐⭐⭐⭐ | JUnit 5、Mockito、TestContainers |
| 接口测试 | ⭐⭐⭐⭐ | Postman/REST Assured |
| 性能测试 | ⭐⭐⭐ | JMeter/Gatling |
| 前端测试 | ⭐⭐⭐ | Vitest、React Testing Library |

**测试分层策略**：

| 测试层 | 覆盖目标 | 工具 | 负责角色 |
|--------|---------|------|---------|
| 单元测试 | Service/Mapper/Util | JUnit 5 + Mockito | BE-PROV / BE-CONFIG |
| 集成测试 | Controller + DB | SpringBootTest + H2 | QA + BE-CONFIG |
| 接口测试 | REST API 全链路 | REST Assured | QA |
| 前端组件测试 | React 组件 | Vitest + RTL | FE-DEV |
| 端到端测试 | 完整配置流程 | Playwright | QA |
| 性能测试 | 批量查询场景 | JMeter | QA |

**关键测试场景**：

| 场景编号 | 场景描述 | 优先级 |
|---------|---------|--------|
| T-001 | 完整接入向导流程（5步） | P0 |
| T-002 | JDBC 连接测试（成功/失败/超时） | P0 |
| T-003 | 字段映射配置（新增/修改/删除） | P0 |
| T-004 | 单患者数据提取（10张表全覆盖） | P0 |
| T-005 | 批量患者数据提取（50条同步） | P0 |
| T-006 | 批量患者数据提取（200条异步） | P0 |
| T-007 | 配置导出/导入（YAML/JSON） | P0 |
| T-008 | 新旧体系共存（配置开关切换） | P0 |
| T-009 | 单医院故障隔离（不影响其他医院） | P1 |
| T-010 | 数据脱敏验证 | P1 |
| T-011 | 并发批量查询性能 | P1 |
| T-012 | 多数据库兼容性（SQL Server/MySQL） | P1 |

**主要交付物**：
- 测试计划文档
- 测试用例清单
- 自动化测试脚本
- 性能测试报告
- Bug 跟踪报告

---

### 8. 角色协作流程

#### 8.1 开发阶段划分

```
Phase 0: 基础准备（SA + TL + DBA）
  ├── SA: 最终确定接口契约、数据流设计
  ├── TL: 搭建开发环境、CI/CD 流水线
  └── DBA: 编写 DDL 脚本、数据库迁移脚本
  │
  ▼
Phase 1: 核心框架（SA + BE-PROV + BE-CONFIG）
  ├── SA: 定义 IHospitalDataProvider 接口最终版
  ├── BE-PROV: 实现 JdbcDataProvider（首个 Provider）
  ├── BE-CONFIG: 实现 FieldMappingEngine + RawDataToEntityConverter
  └── 联调：Provider.extractPatientData() → Converter.toMedicalRecordDataContainer()
  │
  ▼
Phase 2: 配置管理（BE-CONFIG + FE-DEV）
  ├── BE-CONFIG: 实现 HospitalConfigController CRUD API
  ├── BE-CONFIG: 实现连接测试 API
  ├── FE-DEV: 实现医院管理页面 + 数据源配置页面
  └── 联调：前端 ↔ 后端 API 全链路
  │
  ▼
Phase 3: 字段映射（BE-CONFIG + FE-DEV）
  ├── BE-CONFIG: 实现字段映射 CRUD API + 验证 API
  ├── FE-DEV: 实现字段映射编辑器 + 智能匹配
  └── 联调：映射配置 ↔ 数据提取验证
  │
  ▼
Phase 4: 集成与批量（BE-CONFIG + FE-DEV）
  ├── BE-CONFIG: PatientServiceImpl 集成改造
  ├── BE-CONFIG: 批量操作 API + 异步任务
  ├── FE-DEV: 批量操作页面 + 数据预览页面
  └── 联调：新旧体系共存验证
  │
  ▼
Phase 5: 扩展与安全（BE-PROV + BE-CONFIG）
  ├── BE-PROV: 实现 ApiDataProvider + FileDataProvider
  ├── BE-CONFIG: 实现安全认证 + 数据脱敏
  └── 联调：多接入方式全链路
  │
  ▼
Phase 6: 测试与上线（QA + ALL）
  ├── QA: 执行全量测试用例
  ├── ALL: Bug 修复
  └── TL: 上线评审 + 生产部署
```

#### 8.2 角色间接口契约

```
┌─────────────────────────────────────────────────────────────────────┐
│                         接口契约矩阵                                 │
├──────────┬──────────┬──────────┬──────────┬──────────┬─────────────┤
│          │ SA       │ BE-PROV  │ BE-CONFIG│ FE-DEV   │ DBA        │
├──────────┼──────────┼──────────┼──────────┼──────────┼─────────────┤
│ SA       │ -        │ 接口定义  │ 接口定义  │ API 契约 │ 表结构评审  │
│ BE-PROV  │ 实现反馈  │ -        │ 配置对象  │ 元数据API │ 兼容性验证  │
│ BE-CONFIG│ 架构合规  │ 映射引擎  │ -        │ REST API  │ 实体映射    │
│ FE-DEV   │ 原型确认  │ -        │ API 对接  │ -        │ -          │
│ DBA      │ 设计评审  │ 查询优化  │ 数据校验  │ -        │ -          │
│ QA       │ 测试策略  │ 单元测试  │ 集成测试  │ E2E 测试  │ 数据准备    │
└──────────┴──────────┴──────────┴──────────┴──────────┴─────────────┘
```

#### 8.3 关键协作节点

| 节点 | 参与角色 | 输入 | 输出 | 评审标准 |
|------|---------|------|------|---------|
| **接口评审** | SA + TL + BE-PROV + BE-CONFIG | IHospitalDataProvider 接口草案 | 接口最终版 | 满足所有数据提取场景 |
| **数据库评审** | SA + DBA + BE-CONFIG | DDL 脚本 | 数据库设计确认 | 满足配置管理需求 |
| **API 契约评审** | SA + BE-CONFIG + FE-DEV | API 设计文档 | API 契约确认 | 前后端对接无歧义 |
| **集成代码评审** | TL + BE-CONFIG | PatientServiceImpl 改造代码 | Code Review 通过 | 与现有模式一致 |
| **原型确认** | SA + FE-DEV | PROTOTYPE_HOSPITAL_DATA_INTEGRATION.html | UI 开发基准 | 覆盖所有页面和交互 |
| **上线评审** | ALL | 全部交付物 | 上线确认 | 测试通过 + 文档齐全 |

#### 8.4 冲突解决机制

| 冲突类型 | 解决方式 | 仲裁人 |
|---------|---------|--------|
| 接口设计分歧 | 以 SA 的接口契约为准，BE-PROV 可提出修改建议 | SA |
| 实现方案分歧 | TL 组织技术讨论，以最小侵入原则裁决 | TL |
| 前后端对接问题 | SA 更新 API 契约，双方同步修改 | SA |
| 数据库设计分歧 | DBA 提出方案，SA 评审确认 | SA |
| 优先级冲突 | PM 根据业务价值调整优先级 | PM |

---

### 9. 交付物标准

#### 9.1 代码交付标准

| 标准项 | 要求 |
|--------|------|
| 单元测试覆盖率 | ≥ 80%（核心模块 ≥ 90%） |
| 代码审查 | 所有 PR 必须经 TL 审查通过 |
| 编码规范 | 遵循 TL 制定的 Java/TypeScript 编码规范 |
| 异常处理 | 所有异常必须有明确的错误码和用户可理解的错误信息 |
| 日志规范 | 关键操作记录 INFO 日志，异常记录 ERROR 日志（含堆栈） |
| API 文档 | 所有 Controller 方法必须有 SpringDoc 注解 |
| 数据库脚本 | 所有 DDL/DML 通过 Flyway 版本管理 |

#### 9.2 文档交付标准

| 文档 | 负责人 | 更新时机 |
|------|--------|---------|
| TECHNICAL_PROPOSAL_REVIEW.md | SA | 架构决策变更时 |
| IHOSPITAL_DATA_PROVIDER_DESIGN.md | SA + BE-PROV | 接口变更时 |
| IHOSPITAL_DATA_PROVIDER_INTEGRATION_PLAN.md | SA + BE-CONFIG | 集成方案变更时 |
| HOSPITAL_INTEGRATION_CONFIG_UI.md | FE-DEV | UI 设计变更时 |
| 数据库表结构文档 | DBA | 表结构变更时 |
| API 文档（SpringDoc） | BE-CONFIG | 每次代码提交自动生成 |
| 测试报告 | QA | 每个测试阶段结束时 |

---

### 10. 风险识别与应对

| 风险 | 严重程度 | 影响角色 | 应对措施 |
|------|---------|---------|---------|
| 医院数据库版本差异大 | 高 | BE-PROV | 提前收集目标医院数据库版本，针对性兼容测试 |
| 字段映射配置复杂度超预期 | 中 | BE-CONFIG + FE-DEV | 提供智能匹配功能，预置 3 套标准模板 |
| 新旧体系共存导致代码分支复杂 | 中 | BE-CONFIG | 严格控制集成点，仅 PatientServiceImpl 一处分支 |
| 批量查询性能不达标 | 中 | BE-PROV + QA | 提前进行性能基准测试，优化 SQL 和连接池 |
| 前端复杂表单交互开发周期长 | 中 | FE-DEV | 参照原型开发，复用现有组件库 |

---

## 附录

### A. 依赖文档清单

| 序号 | 文档 | 用途 |
|------|------|------|
| 1 | HOSPITAL_DATA_INTEGRATION_SPEC.md | 数据表结构与字段规范 |
| 2 | HOSPITAL_INTEGRATION_CONFIG_UI.md | 前端 UI 配置界面设计 |
| 3 | IHOSPITAL_DATA_PROVIDER_DESIGN.md | 数据提供者接口设计 |
| 4 | IHOSPITAL_DATA_PROVIDER_INTEGRATION_PLAN.md | 系统集成方案 |
| 5 | MEDICAL_RECORD_CONTAINER_REUSE_EVALUATION.md | 数据容器复用评估 |
| 6 | TECHNICAL_PROPOSAL_REVIEW.md | 技术方案评审 |
| 7 | PROTOTYPE_HOSPITAL_DATA_INTEGRATION.html | 交互原型 |
| 8 | CONTROLLER_BATCH_OPERATION_DESIGN.md | 批量操作设计 |

### B. 角色与文档的对应关系

| 角色 | 主要参考文档 |
|------|-------------|
| SA | 全部 8 份文档 |
| TL | TECHNICAL_PROPOSAL_REVIEW.md |
| BE-PROV | IHOSPITAL_DATA_PROVIDER_DESIGN.md、HOSPITAL_DATA_INTEGRATION_SPEC.md |
| BE-CONFIG | IHOSPITAL_DATA_PROVIDER_INTEGRATION_PLAN.md、MEDICAL_RECORD_CONTAINER_REUSE_EVALUATION.md、TECHNICAL_PROPOSAL_REVIEW.md |
| FE-DEV | HOSPITAL_INTEGRATION_CONFIG_UI.md、PROTOTYPE_HOSPITAL_DATA_INTEGRATION.html |
| DBA | TECHNICAL_PROPOSAL_REVIEW.md §2.3、HOSPITAL_DATA_INTEGRATION_SPEC.md |
| QA | 全部 8 份文档（提取测试场景） |

### C. 术语表

| 术语 | 说明 |
|------|------|
| SYXH | 首页序号，患者当次就诊的唯一标识 |
| HIS | 医院信息系统 (Hospital Information System) |
| RawPatientData | 标准化后的患者原始数据容器（Map<String, String>） |
| MedicalRecordDataContainer | 强类型实体数据容器（List<MainCode> 等） |
| FieldMappingEngine | 字段映射引擎，将医院字段名转换为平台标准字段名 |
| RawDataToEntityConverter | 原始数据→实体转换器，含 toMedicalRecordDataContainer() |
| Provider | IHospitalDataProvider 的实现类 |
| 折中方案 | Provider 返回 RawPatientData，Converter 产出 MedicalRecordDataContainer |