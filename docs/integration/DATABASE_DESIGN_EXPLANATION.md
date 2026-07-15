# 医疗数据开放平台 - 数据库设计说明

## 📋 概述

本文档说明医疗数据开放平台的数据库设计方案，包括表结构、数据流和架构决策。

**最后更新**: 2024-01-20  
**版本**: v1.1

---

## 🏗️ 架构设计原则

### 核心设计理念

医疗数据开放平台采用**实时查询 + 标准化存储**的混合架构：

```
┌──────────────┐      ┌─────────────────┐      ┌──────────────┐
│  医院原始表   │─────▶│ IDataProvider   │─────▶│ 标准化处理    │
│ (Patients等) │      │ (实时查询接口)   │      │ (脱敏/映射)   │
└──────────────┘      └─────────────────┘      └──────┬───────┘
                                                       │
                                                       ▼
                                              ┌─────────────────┐
                                              │ patient_data    │
                                              │ (JSON格式存储)  │
                                              └──────┬──────────┘
                                                     │
                                                     ▼
                                              ┌─────────────────┐
                                              │ Outbound API    │
                                              │ (开发者调用)     │
                                              └─────────────────┘
```

### 关键决策

1. **不在平台侧存储医院原始业务表**
   - 原因：医院数据结构各异，统一存储成本高
   - 方案：通过IDataProvider接口实时从医院查询
   
2. **只存储标准化后的数据**
   - `patient_data`表以JSON格式存储标准化后的患者数据
   - 保留期限：1个月（根据数据保留策略）
   
3. **平台管理表独立**
   - 10张核心管理表用于平台运营（医院管理、开发者管理、审计等）
   - 与医院业务数据完全分离

---

## 📊 数据库表清单

### 核心管理表（10张）

| 序号 | 表名 | 说明 | 主要用途 |
|-----|------|------|---------|
| 1 | `hospital_info` | 医院信息表 | 管理接入平台的医院基本信息 |
| 2 | `developer_info` | 开发者信息表 | 管理API开发者/应用信息 |
| 3 | `api_key` | API密钥表 | 管理开发者的API访问密钥和配额 |
| 4 | `patient_data` | 患者数据表 | **存储标准化后的患者数据（JSON）** |
| 5 | `audit_log` | 审计日志表 | 记录所有API调用和操作日志 |
| 6 | `rate_limit` | 速率限制表 | 跟踪API调用频率和配额使用 |
| 7 | `data_provider_config` | 数据提供者配置表 | 配置各医院的数据接入方式 |
| 8 | `field_mapping_config` | 字段映射配置表 | 配置医院字段到标准字段的映射 |
| 9 | `data_quality_check` | 数据质量校验表 | 记录数据质量检查结果 |
| 10 | `oauth2_client` | OAuth2客户端表 | 管理OAuth2认证客户端 |

### 已删除的表（10张）

以下表在之前的版本中存在，但现已删除，因为**不需要在平台侧存储医院原始业务数据**：

- ❌ `patients` - 患者基本信息表
- ❌ `diagnosis` - 诊断信息表
- ❌ `procedures` - 手术操作表
- ❌ `emr_record` - 电子病历表
- ❌ `medical_orders` - 医嘱信息表
- ❌ `ris_results` - 检查报告表
- ❌ `exam_result` - 检验结果表
- ❌ `pathology_report` - 病理报告表
- ❌ `ecg_result` - 心电图结果表
- ❌ `uncategorized_surgeries` - 未归档手术表

**删除原因**：
1. 这些是医院的原始业务表，每个医院的表结构可能不同
2. 平台通过IDataProvider接口实时从医院查询，无需复制存储
3. 减少数据存储成本和同步复杂度
4. 符合"数据不出院"的安全要求（可选部署模式）

---

## 🔑 核心表详解

### 1. patient_data（患者数据表）

这是**最重要的数据表**，存储经过标准化处理的患者数据。

#### 表结构

```sql
CREATE TABLE patient_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    hospital_code VARCHAR(50) NOT NULL,      -- 医院编码
    patient_id VARCHAR(50) NOT NULL,         -- 患者ID
    visit_id VARCHAR(50),                    -- 就诊ID
    data_type VARCHAR(50) NOT NULL,          -- 数据类型
    content JSON NOT NULL,                   -- 标准化数据（JSON格式）
    desensitized TINYINT DEFAULT 0,          -- 是否已脱敏
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    expires_at DATETIME,                     -- 过期时间（数据保留策略）
    INDEX idx_hospital_code (hospital_code),
    INDEX idx_patient_id (patient_id),
    INDEX idx_data_type (data_type),
    INDEX idx_expires_at (expires_at)
);
```

#### content字段示例

```json
{
  "patient": {
    "name": "张*",
    "gender": "男",
    "age": 45,
    "department": "心内科"
  },
  "diagnoses": [
    {"code": "I10", "name": "原发性高血压", "type": "主要诊断"}
  ],
  "procedures": [
    {"code": "36.1", "name": "冠状动脉搭桥术", "date": "2024-01-15"}
  ],
  "lab_results": [
    {"item": "白细胞计数", "value": "7.5", "unit": "×10^9/L"}
  ]
}
```

#### 数据生命周期

1. **写入**：通过Inbound接口或IDataProvider查询后写入
2. **读取**：Outbound API从此表读取数据返回给开发者
3. **清理**：定时任务删除超过1个月的数据（`expires_at < NOW()`）

---

### 2. hospital_info（医院信息表）

管理接入平台的医院基本信息。

```sql
CREATE TABLE hospital_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    hospital_code VARCHAR(50) NOT NULL UNIQUE,  -- 医院唯一编码
    hospital_name VARCHAR(200) NOT NULL,        -- 医院名称
    contact_person VARCHAR(50),                 -- 联系人
    contact_phone VARCHAR(20),                  -- 联系电话
    contact_email VARCHAR(100),                 -- 联系邮箱
    status TINYINT DEFAULT 1,                   -- 状态：1-启用，0-禁用
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

---

### 3. developer_info（开发者信息表）

管理API开发者/应用信息。

```sql
CREATE TABLE developer_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    app_id VARCHAR(50) NOT NULL UNIQUE,         -- 应用ID
    app_secret VARCHAR(100) NOT NULL,           -- 应用密钥（加密存储）
    company_name VARCHAR(200) NOT NULL,         -- 公司名称
    package_type VARCHAR(20) DEFAULT 'free',    -- 套餐类型
    status TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

**套餐类型**：
- `free` - 免费版
- `basic` - 基础版
- `pro` - 专业版
- `enterprise` - 企业版

---

### 4. api_key（API密钥表）

管理开发者的API访问密钥和配额。

```sql
CREATE TABLE api_key (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    developer_id BIGINT NOT NULL,
    api_key VARCHAR(100) NOT NULL UNIQUE,       -- API密钥
    rate_limit_qps INT DEFAULT 1,               -- QPS限制
    daily_quota INT DEFAULT 1000,               -- 日配额
    monthly_quota INT DEFAULT 30000,            -- 月配额
    status TINYINT DEFAULT 1,
    expires_at DATETIME,
    FOREIGN KEY (developer_id) REFERENCES developer_info(id)
);
```

**配额示例**：

| 套餐 | QPS | 日配额 | 月配额 |
|-----|-----|--------|--------|
| free | 1 | 1,000 | 30,000 |
| basic | 5 | 10,000 | 300,000 |
| pro | 20 | 50,000 | 1,500,000 |
| enterprise | 100 | 不限 | 不限 |

---

### 5. audit_log（审计日志表）

记录所有API调用和操作日志，用于安全审计和问题追溯。

```sql
CREATE TABLE audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(50) NOT NULL,              -- 用户ID（医院编码或app_id）
    user_type VARCHAR(20) NOT NULL,            -- 用户类型：hospital/developer
    action VARCHAR(50) NOT NULL,               -- 操作类型
    resource VARCHAR(100),                     -- 资源标识
    ip_address VARCHAR(50),                    -- IP地址
    request_params JSON,                       -- 请求参数
    response_status INT,                       -- 响应状态码
    response_time INT,                         -- 响应时间（毫秒）
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_action (action),
    INDEX idx_created_at (created_at)
);
```

**保留策略**：1个月后自动清理

---

## 🔄 数据流详解

### Inbound流程（医院数据接入）

```
步骤1: 医院配置
  ↓
  在data_provider_config表中配置医院的数据源信息
  （JDBC连接串、REST API端点、文件路径等）

步骤2: 字段映射
  ↓
  在field_mapping_config表中配置字段映射规则
  （医院字段 → 平台标准字段）

步骤3: 数据接入
  ↓
  方式A: 定时任务通过IDataProvider从医院拉取数据
  方式B: 医院主动推送数据到Inbound API
  
步骤4: 标准化处理
  ↓
  - 字段映射转换
  - 编码标准化（ICD-10等）
  - 数据脱敏
  
步骤5: 存储
  ↓
  写入patient_data表（JSON格式）
```

### Outbound流程（开发者API服务）

```
步骤1: 开发者认证
  ↓
  通过OAuth2获取access_token

步骤2: API调用
  ↓
  GET /api/v1/outbound/patients/{patient_id}

步骤3: 权限检查
  ↓
  - 验证API密钥有效性
  - 检查速率限制和配额
  - 记录审计日志

步骤4: 数据查询
  ↓
  从patient_data表查询标准化数据

步骤5: 返回结果
  ↓
  返回JSON格式的医疗数据
```

---

## 📝 初始化脚本

完整的数据库初始化脚本位于：`sql/init.sql`

### 执行方式

```bash
# 方式1: Docker容器内执行
docker exec -i medical-record-mysql mysql -u root -proot123 < sql/init.sql

# 方式2: 本地MySQL客户端执行
mysql -h localhost -u root -proot123 < sql/init.sql
```

### 验证

```sql
-- 查看所有表
SHOW TABLES;

-- 预期输出：10张表
+--------------------------+
| Tables_in_medical_record |
+--------------------------+
| hospital_info            |
| developer_info           |
| api_key                  |
| patient_data             |
| audit_log                |
| rate_limit               |
| data_provider_config     |
| field_mapping_config     |
| data_quality_check       |
| oauth2_client            |
+--------------------------+

-- 查看测试数据
SELECT * FROM hospital_info;
SELECT * FROM developer_info;
```

---

## 🔐 数据安全

### 敏感字段处理

| 字段类型 | 处理方式 | 示例 |
|---------|---------|------|
| 姓名 | 假名化 | 张三 → 张* |
| 身份证号 | 部分隐藏 | 110101********1234 |
| 手机号 | 部分隐藏 | 138****8000 |
| 地址 | 泛化 | 北京市朝阳区xx路 → 北京市朝阳区 |

### 访问控制

- 所有API调用必须携带有效的access_token
- 基于角色的访问控制（RBAC）
- IP白名单（可选）
- 速率限制和配额管理

### 审计追踪

- 所有API调用记录到audit_log表
- 包含请求参数、响应状态、响应时间
- 支持事后审计和问题追溯

---

## 📈 性能优化

### 索引策略

- 高频查询字段建立索引
- 复合索引优化常用查询组合
- 定期分析索引使用情况

### 缓存策略

- Redis缓存热点数据
- 缓存TTL根据数据更新频率设置
- 缓存穿透/击穿/雪崩防护

### 数据清理

- 定时任务清理过期数据（1个月）
- 审计日志分批删除，避免大事务
- 归档重要数据到冷存储

---

## 🚀 扩展性考虑

### 多租户支持

- 所有业务表包含`hospital_code`字段
- 支持多医院数据隔离
- 可按医院维度进行权限控制

### 水平扩展

- 数据库读写分离
- 分库分表（按hospital_code或时间）
- 微服务架构支持独立扩展

### 插件化架构

- IDataProvider接口支持动态扩展新的数据源类型
- 字段映射引擎支持自定义转换规则
- 数据脱敏策略可配置

---

## 📚 相关文档

- [完整技术文档](./OPEN_PLATFORM_COMPLETE_GUIDE.md)
- [实施计划](./IMPLEMENTATION_PLAN.md)
- [阶段一执行手册](./PHASE1_EXECUTION_GUIDE.md)
- [数据库表结构要求](../../数据库表结构要求文档.md) - 医院侧原始表结构参考

---

## 📞 技术支持

如有问题，请联系：
- 📧 Email: support@medical-platform.com
- 📖 文档: https://docs.medical-platform.com

---

**文档版本**: v1.1  
**最后更新**: 2024-01-20  
**维护团队**: 医疗数据开放平台技术团队
