# 医疗数据开放平台 - 详细实施计划

## 1. 执行摘要

本文档提供了医疗数据开放平台功能的详细实施计划，基于现有项目架构和《OPEN_PLATFORM_COMPLETE_GUIDE.md》技术文档。该计划概述了分阶段实施策略，包括：

- **核心功能**：配置驱动的多医院适配框架、动态SQL生成器、自动化视图生成器、安全认证、数据质量校验
- **技术栈**：Spring Boot 3.2、MyBatis Plus、Spring Security OAuth2、Redis
- **时间线**：12周分阶段实施（核心搭建 → 功能完善 → 生态建设）
- **资源**：后端开发 × 2、前端开发 × 1、测试 × 1、架构师 × 1

---

## 2. 项目现状分析

### 2.1 现有架构

| 组件 | 状态 | 说明 |
|------|------|------|
| **PatientDataSourceStrategy** | ✅ 已实现 | JSON和数据库两种数据源策略 |
| **TokenAuthInterceptor** | ✅ 已实现 | 简单Token认证机制 |
| **MyBatis Plus** | ✅ 已集成 | 数据访问层框架 |
| **动态数据源** | ✅ 已集成 | 支持多数据库连接 |
| **Spring Security** | ✅ 已引入依赖 | 依赖已在pom.xml，未配置 |
| **OAuth2** | ✅ 已引入依赖 | 需配置使用 |
| **Redis** | ✅ 已引入依赖 | 需配置使用 |

### 2.2 集成点识别

| 集成点 | 位置 | 优先级 |
|--------|------|--------|
| 扩展 `PatientDataSourceConfig` | `src/main/java/com/medical/record/config/` | P0 |
| 新增医院映射配置管理 | 新建包 `com.medical.record.platform.*` | P0 |
| 增强现有认证机制 | 扩展 `TokenAuthInterceptor` 或新建 | P0 |
| 统一API响应格式 | 复用 `ApiResponse` | P1 |
| 数据质量校验扩展 | 新建校验服务 | P1 |

---

## 3. 分步实施流程

### 3.1 阶段一：核心平台搭建（第1-4周）

**目标**：建立基础架构和核心适配能力

#### 第1周：项目结构和配置基础设施

**任务清单**：
1. **创建平台模块目录结构**
   ```
   src/main/java/com/medical/record/platform/
   ├── config/              # 平台配置类
   ├── provider/            # 数据提供者接口
   ├── mapping/             # 字段映射引擎
   ├── validation/          # 数据校验
   ├── security/            # 安全认证
   ├── controller/          # 平台REST API
   ├── service/             # 平台业务逻辑
   └── entity/              # 平台实体类
   ```

2. **扩展配置类**
   - 修改 `PatientDataSourceConfig.java`，添加医院映射配置
   - 创建 `HospitalDataSourceConfig.java`
   - 创建 `HospitalMappingConfig.java`（字段映射配置存储）

3. **数据库表设计**
   ```sql
   -- 医院基本信息表
   CREATE TABLE hospital (
       id VARCHAR(50) PRIMARY KEY,
       hospital_code VARCHAR(50) NOT NULL UNIQUE,
       hospital_name VARCHAR(200) NOT NULL,
       database_type VARCHAR(20) NOT NULL, -- mysql, sqlserver, oracle
       connection_config TEXT, -- JSON格式
       status VARCHAR(20) DEFAULT 'INACTIVE',
       created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
       updated_time DATETIME
   );
   
   -- 表映射配置表
   CREATE TABLE table_mapping (
       id VARCHAR(50) PRIMARY KEY,
       hospital_id VARCHAR(50) NOT NULL,
       platform_table VARCHAR(50) NOT NULL,
       hospital_table VARCHAR(100) NOT NULL,
       use_view BOOLEAN DEFAULT FALSE,
       view_sql TEXT,
       status VARCHAR(20),
       FOREIGN KEY (hospital_id) REFERENCES hospital(id)
   );
   
   -- 字段映射配置表
   CREATE TABLE field_mapping (
       id VARCHAR(50) PRIMARY KEY,
       table_mapping_id VARCHAR(50) NOT NULL,
       platform_field VARCHAR(50) NOT NULL,
       hospital_field VARCHAR(100) NOT NULL,
       field_type VARCHAR(20),
       is_required BOOLEAN DEFAULT FALSE,
       default_value VARCHAR(200),
       transform_type VARCHAR(50),
       transform_params TEXT,
       sort_order INT,
       FOREIGN KEY (table_mapping_id) REFERENCES table_mapping(id)
   );
   ```

4. **配置基础设施**
   - 更新 `application.yml` 添加平台配置
   - 创建 `PlatformConfig.java` 配置类

**验收标准**：
- [ ] 目录结构创建完成
- [ ] 数据库表设计文档
- [ ] 配置类能正常加载
- [ ] CI/CD pipeline配置更新

---

#### 第2周：动态SQL生成器和字段映射引擎

**任务清单**：
1. **实现字段映射模型类**
   - `TableFieldMapping`
   - `FieldMapping`
   - `TransformRule`

2. **实现 `DynamicSqlGenerator.java`**
   ```java
   // 核心功能
   public String generateSelectSql(
           HospitalDataSourceConfig config,
           String platformTable,
           String conditionField,
           String conditionValue
   );
   
   // 数据库特定的SQL生成
   private String buildDateFormatSql(
           String hospitalField,
           String platformField,
           TransformRule transform,
           String databaseType
   );
   ```

3. **实现字典映射SQL生成**
   ```java
   private String buildDictionaryMapSql(
           String hospitalField,
           String platformField,
           TransformRule transform
   );
   ```

4. **实现视图生成器**
   - `ViewSqlGenerator.java`
   - 生成 `CREATE VIEW` 语句

5. **单元测试**
   - 测试SQL生成逻辑（MySQL/SQL Server/Oracle）
   - 测试视图生成
   - 测试边界条件

**验收标准**：
- [ ] 生成的SQL语法正确
- [ ] 三种数据库兼容性通过
- [ ] 单元测试覆盖率 ≥ 80%
- [ ] 文档化API使用

---

#### 第3周：数据提供者框架和配置管理

**任务清单**：
1. **增强 `IHospitalDataProvider` 接口**
   - 添加 `configure(HospitalDataSourceConfig config)` 方法
   - 添加 `testConnection()` 方法
   - 添加 `getSupportedDatabases()` 默认方法

2. **实现 `HospitalMappingConfigService.java`**
   - 配置CRUD操作
   - 配置验证逻辑
   - 配置版本管理（可选）

3. **实现 `DataProviderManager.java`**
   - 管理医院数据提供者
   - 根据医院ID查找提供者

4. **配置管理REST API**
   - `HospitalMappingConfigController.java`
   - `/api/v1/admin/hospital-mapping/*`

5. **集成测试**
   - 配置创建、读取、更新、删除
   - 配置验证测试

**验收标准**：
- [ ] REST API正常工作
   - GET /api/v1/admin/hospital-mapping/{id}
   - POST /api/v1/admin/hospital-mapping
   - PUT /api/v1/admin/hospital-mapping/{id}
   - DELETE /api/v1/admin/hospital-mapping/{id}
- [ ] 集成测试通过
- [ ] Swagger文档可用

---

#### 第4周：基础安全认证和脱敏服务

**任务清单**：
1. **扩展认证机制**
   - 从简单Token升级到OAuth2（阶段2完善）
   - 创建 `HospitalApiKey.java` 实体
   - 实现 `ApiKeyAuthInterceptor.java`（继承或替换TokenAuth）

2. **实现数据脱敏服务**
   ```java
   @Service
   public class DataDesensitizationService {
       public String desensitizeIdCard(String idCard);
       public String desensitizePhone(String phone);
       public String desensitizeName(String name);
       public CaseCoding desensitizePatientData(CaseCoding patient);
   }
   ```

3. **脱敏策略配置**
   - 可配置哪些字段脱敏
   - 支持不同脱敏级别

4. **实现审计日志**
   - 创建 `AuditLog.java` 实体
   - 创建 `AuditLogService.java`
   - AOP拦截关键API操作

**验收标准**：
- [ ] 认证机制正常工作
- [ ] 数据脱敏符合要求
- [ ] 审计日志正确记录
- [ ] 安全测试通过

---

### 3.2 阶段二：功能完善（第5-8周）

**目标**：完善核心功能，扩大医院覆盖

#### 第5周：数据标准化引擎增强

**任务清单**：
1. **实现完整编码标准化**
   - `standardizeICD10()`
   - `standardizeICD9CM3()`
   - `standardizeGender()`
   - `standardizeDate()`

2. **实现数据质量校验引擎**
   ```java
   @Service
   public class DataQualityValidator {
       public ValidationResult validatePatient(CaseCoding patient);
       public ValidationResult validateDiagnosis(Diagnosis diagnosis);
       public ValidationResult validateProcedure(Procedure procedure);
   }
   ```

3. **标准化字段对照表**
   - 从《数据库表结构要求文档》导入
   - 创建常量类或枚举

**验收标准**：
- [ ] 编码标准化通过测试
- [ ] 数据质量校验覆盖必填字段
- [ ] 日期格式兼容性通过

---

#### 第6周：对接测试工具和速率限制

**任务清单**：
1. **实现连接测试工具**
   ```java
   @Service
   public class ConnectionTestService {
       public TestResult testConnection(String hospitalId);
       public TestResult testTableAccess(String hospitalId, String tableName);
       public TestResult testFieldMapping(String hospitalId);
   }
   ```

2. **实现速率限制**
   - 使用Redis + Spring Cache
   - 基于医院ID/API Key限流
   - 配置可调整的速率限制参数

3. **配额管理**
   - 日配额计数
   - 配额超出响应

4. **监控指标**
   - Prometheus指标集成
   - 关键性能指标

**验收标准**：
- [ ] 连接测试工具正常工作
- [ ] 速率限制正常执行
- [ ] 监控指标可用
- [ ] 性能测试通过

---

#### 第7周：OpenAPI（Outbound）和开发者门户

**任务清单**：
1. **实现开放API（Outbound）**
   - `/api/v1/open/patients/{syxh}`
   - `/api/v1/open/diagnoses`
   - `/api/v1/open/procedures`
   - 添加API版本控制

2. **开发者门户MVP**
   - API文档（Swagger/OpenAPI）
   - API Key管理页面
   - 使用统计页面

3. **API文档**
   - 完整的OpenAPI 3.0文档
   - 请求/响应示例

**验收标准**：
- [ ] 开放API正常响应
- [ ] Swagger文档完整
- [ ] 开发者门户MVP可用

---

#### 第8周：性能优化和压力测试

**任务清单**：
1. **性能优化**
   - 缓存热点数据
   - 优化SQL查询
   - 连接池调优

2. **压力测试**
   - JMeter或Gatling脚本
   - 测试并发场景
   - 测试大流量场景

3. **错误处理完善**
   - 统一异常处理
   - 友好的错误响应
   - 错误分类和统计

**验收标准**：
- [ ] 响应时间 ≤ 500ms（95%）
- [ ] 并发100用户稳定运行
- [ ] 压力测试报告
- [ ] 错误率 < 0.1%

---

### 3.3 阶段三：生态建设和试点（第9-12周）

#### 第9-10周：首批医院对接

**任务清单**：
1. **对接3-5家试点医院**
   - 使用配置工具快速配置
   - 测试数据质量
   - 性能调优

2. **配置模板和指南**
   - 医院对接模板（YAML）
   - Excel配置导入工具
   - 配置导出功能

3. **问题收集和修复**

**验收标准**：
- [ ] 3家医院成功对接
- [ ] 数据质量≥95%
- [ ] 医院方验收通过

---

#### 第11-12周：文档完善和发布

**任务清单**：
1. **完善文档**
   - API参考手册
   - 医院接入指南
   - 管理员手册
   - 运维手册

2. **正式发布准备**
   - v1.0版本标记
   - 发布说明
   - 回滚计划

**验收标准**：
- [ ] 所有文档完成
- [ ] 生产环境部署成功
- [ ] 监控和告警正常

---

## 4. 项目特定适配

### 4.1 代码标准适配

遵循现有项目的代码约定：
- 使用 `ApiResponse<T>` 统一响应格式
- 复用现有的 `@Slf4j` 日志风格
- 保持现有包结构风格
- 遵循MyBatis Plus的实体设计规范
- 使用Lombok注解减少代码

### 4.2 安全协议适配

| 安全要求 | 实现方式 |
|---------|---------|
| **认证方式** | 扩展 `TokenAuthInterceptor` → OAuth2 + API Key |
| **HTTPS** | 配置Nginx或Spring Boot SSL |
| **数据加密** | 使用现有的加密工具类（如有）或添加JWT |
| **审计日志** | AOP拦截 + 数据库存储 |

### 4.3 性能要求适配

| 性能指标 | 当前状态 | 目标 | 实现方式 |
|---------|---------|------|---------|
| **响应时间** | 已有实现 | P95 ≤ 500ms | 缓存、SQL优化、连接池 |
| **并发用户** | N/A | 100+ | 异步处理、负载均衡 |
| **数据传输** | N/A | < 100MB/s | Gzip压缩、分页 |

---

## 5. 资源分配和时间线

### 5.1 团队配置

| 角色 | 人数 | 全职/兼职 | 负责模块 |
|------|------|---------|---------|
| **架构师/技术负责人** | 1 | 20% | 架构设计、代码审查 |
| **后端开发** | 2 | 100% | 核心功能实现 |
| **前端开发** | 1 | 50% | 开发者门户、配置控制台 |
| **测试** | 1 | 100% | 测试用例、质量验证 |
| **DevOps** | 1 | 20% | CI/CD、部署、监控 |

### 5.2 详细时间线（甘特图格式）

```
第1周  ████████████████████
      ├─ 项目结构和配置
      ├─ 数据库表设计
      └─ 配置基础设施

第2周  ████████████████████
      ├─ 字段映射模型
      ├─ 动态SQL生成器
      ├─ 视图生成器
      └─ 单元测试

第3周  ████████████████████
      ├─ 数据提供者框架
      ├─ 配置管理服务
      ├─ 配置管理API
      └─ 集成测试

第4周  ████████████████████
      ├─ 认证机制增强
      ├─ 数据脱敏服务
      ├─ 审计日志
      └─ 安全测试

第5周  ████████████████████
      ├─ 编码标准化引擎
      ├─ 数据质量校验
      └─ 标准化对照表

第6周  ████████████████████
      ├─ 对接测试工具
      ├─ 速率限制
      ├─ 配额管理
      └─ 监控指标

第7周  ████████████████████
      ├─ 开放API（Outbound）
      ├─ 开发者门户
      └─ API文档

第8周  ████████████████████
      ├─ 性能优化
      ├─ 压力测试
      └─ 错误处理

第9-10周 ████████████████████
      ├─ 首批医院对接
      ├─ 配置模板
      └─ 问题修复

第11-12周 ████████████████████
      ├─ 文档完善
      ├─ 发布准备
      └─ 正式发布
```

### 5.3 关键里程碑

| 里程碑 | 时间点 | 交付物 |
|--------|--------|-------|
| **M1: 基础架构完成** | 第1周末 | 项目结构、数据库表、配置 |
| **M2: 核心引擎完成** | 第2-3周末 | 动态SQL、配置管理API |
| **M3: 基础功能完成** | 第4周末 | 认证、脱敏、审计 |
| **M4: 功能完善** | 第8周末 | 开放API、速率限制、测试 |
| **M5: 首批医院对接** | 第10周末 | 3-5家医院接入 |
| **M6: 正式发布** | 第12周末 | v1.0发布 |

---

## 6. 测试策略

### 6.1 单元测试

| 模块 | 测试框架 | 覆盖率目标 |
|------|---------|-----------|
| `DynamicSqlGenerator` | JUnit 5 | ≥ 90% |
| `DataDesensitizationService` | JUnit 5 | ≥ 85% |
| `DataQualityValidator` | JUnit 5 | ≥ 85% |
| `ViewSqlGenerator` | JUnit 5 | ≥ 85% |
| `CodeStandardizationService` | JUnit 5 | ≥ 85% |

**测试类型**：
- 正常路径测试
- 边界条件测试
- 异常情况测试
- 数据库兼容性测试（H2、SQL Server）

### 6.2 集成测试

| 测试范围 | 工具 |
|---------|------|
| 配置管理API | Spring Boot Test + MockMvc |
| 医院数据提供者 | TestContainers |
| 数据流程集成 | 端到端流程 |
| 认证和授权 | Spring Security Test |

### 6.3 端到端测试

| 场景 | 目标 | 验证点 |
|------|------|-------|
| **医院完整对接** | 模拟医院从配置到查询 | 数据正确性、响应时间 |
| **开放API调用** | 测试开发者调用流程 | 认证、响应格式、数据脱敏 |
| **数据质量验证** | 检查标准化结果 | ICD编码、日期格式、性别标准化 |

### 6.4 性能测试

| 指标 | 工具 | 目标 |
|------|------|------|
| 响应时间 | JMeter/Gatling | P95 ≤ 500ms |
| 吞吐量 | JMeter/Gatling | ≥ 200 req/s |
| 并发用户 | JMeter/Gatling | ≥ 100 |

---

## 7. 风险评估和缓解策略

### 7.1 技术风险

| 风险 | 可能性 | 影响 | 缓解策略 |
|------|-------|------|---------|
| 医院数据库结构差异超出预期 | 高 | 高 | 1. 早期试点发现问题<br>2. 灵活配置支持扩展<br>3. 提供多种适配策略 |
| 性能不达标 | 中 | 高 | 1. 早期性能测试<br>2. 缓存优化<br>3. 异步处理架构 |
| 安全漏洞 | 中 | 严重 | 1. 安全编码规范<br>2. 第三方安全审计<br>3. 安全测试 |
| 依赖兼容性问题 | 中 | 中 | 1. 版本锁定<br>2. 早期集成测试<br>3. 备用方案 |

### 7.2 项目风险

| 风险 | 可能性 | 影响 | 缓解策略 |
|------|-------|------|---------|
| 需求范围蔓延 | 高 | 中 | 1. 严格需求管理<br>2. 分阶段MVP交付<br>3. 优先级排序 |
| 医院方配合问题 | 中 | 高 | 1. 明确责任分工<br>2. 沟通计划<br>3. 提前启动对接 |
| 资源不足 | 中 | 中 | 1. 关键路径资源预留<br>2. 优先级调整<br>3. 外包备选方案 |
| 时间进度延期 | 中 | 中 | 1. 缓冲时间预留<br>2. 每周进度审查<br>3. 关键路径监控 |

### 7.3 业务风险

| 风险 | 可能性 | 影响 | 缓解策略 |
|------|-------|------|---------|
| 合规性问题 | 中 | 严重 | 1. 法律专业人士审查<br>2. 行业标准遵循<br>3. 合规性测试 |
| 数据质量问题 | 高 | 高 | 1. 完善数据校验<br>2. 人工审核机制<br>3. 质量指标监控 |
| 医院采用率低 | 中 | 中 | 1. 降低对接门槛<br>2. 自动化工具<br>3. 成功案例展示 |

---

## 8. 文档要求

### 8.1 技术实现文档

| 文档 | 负责人 | 交付物 |
|------|-------|-------|
| **架构设计文档** | 架构师 | 系统架构图、模块说明、接口定义 |
| **数据库设计文档** | 后端 | ER图、表结构说明、字段说明 |
| **API参考手册** | 后端 | OpenAPI文档、请求/响应示例 |
| **配置管理文档** | 后端 | 配置项说明、配置示例 |
| **运维手册** | DevOps | 部署步骤、监控、故障排查 |

### 8.2 用户操作文档

| 文档 | 负责人 | 目标用户 |
|------|-------|---------|
| **医院接入指南** | 后端 | 医院IT人员 |
| **开发者门户使用指南** | 前端 | 第三方开发者 |
| **管理员操作手册** | 产品 | 平台管理员 |
| **常见问题FAQ** | 测试 | 所有用户 |

### 8.3 文档交付格式

- **格式**：Markdown + PDF
- **版本控制**：随代码同步Git版本
- **语言**：中文（主）+ 英文（API文档）

---

## 9. 部署策略

### 9.1 环境规划

| 环境 | 用途 | 数据 |
|------|------|------|
| **开发环境** | 日常开发 | Mock数据 |
| **测试环境** | 功能和集成测试 | 脱敏测试数据 |
| **预生产环境** | 性能和压力测试 | 真实数据（脱敏） |
| **生产环境** | 正式运行 | 实时数据 |

### 9.2 回滚策略

- 每次发布保留前一版本部署包
- 数据库迁移带回滚脚本
- 配置变更可快速恢复
- 蓝绿部署或灰度发布策略

### 9.3 监控和告警

| 监控项 | 告警阈值 | 通知方式 |
|--------|---------|---------|
| 错误率 | > 1% | 邮件 + 短信 |
| 响应时间 | > 2s | 邮件 |
| 系统可用性 | < 99.9% | 电话 + 短信 |
| 磁盘空间 | < 10% | 邮件 |

---

## 10. 成功标准

### 10.1 技术指标

- [ ] 单元测试覆盖率 ≥ 80%
- [ ] 集成测试通过率 100%
- [ ] 系统可用性 ≥ 99.9%
- [ ] API响应时间 P95 ≤ 500ms
- [ ] 并发 100 用户稳定运行

### 10.2 功能指标

- [ ] 支持 MySQL/SQL Server/Oracle 三种数据库
- [ ] 支持 5 种字段适配策略
- [ ] 3-5 家医院成功对接
- [ ] 数据质量校验通过率 ≥ 95%

### 10.3 业务指标

- [ ] 医院对接时间 ≤ 3 天
- [ ] API文档完整度 ≥ 95%
- [ ] 用户满意度 ≥ 4.5/5.0

---

## 附录

### A. 术语表

| 术语 | 说明 |
|------|------|
| **Inbound** | 医院数据接入平台 |
| **Outbound** | 开放API对外提供数据 |
| **SYXH** | 首页序号，患者唯一标识 |
| **ICD-10** | 国际疾病分类第10版 |
| **ICD-9-CM-3** | 国际疾病分类第9版临床修订本-手术分类 |

### B. 参考文档

1. OPEN_PLATFORM_COMPLETE_GUIDE.md
2. HOSPITAL_INTEGRATION_CONFIG.md
3. 数据库表结构要求文档.md

### C. 变更记录

| 版本 | 日期 | 作者 | 说明 |
|------|------|------|------|
| 1.0 | 2026-05-09 | 实施团队 | 初始版本 |

---

**文档结束**
