# 医疗数据平台 - 医院/第三方数据接入规范

## 文档信息

| 项目 | 内容 |
|-----|------|
| 文档名称 | 医疗数据平台数据接入规范 |
| 文档版本 | V2.0 |
| 发布日期 | 2026-05-13 |
| 适用范围 | 所有接入医疗数据平台的医院及第三方医疗机构 |
| 文档性质 | **外部接入方需求规格说明**（非内部数据字典） |
| 密级 | 对外公开 |

---

## 1. 概述

### 1.1 文档目的

本文档是医疗数据平台的**正式数据接入规范**，面向所有计划接入平台的医院及第三方医疗机构。文档明确规定了接入方需要准备的数据表结构、字段定义、数据格式标准及质量要求。

接入方须严格按照本文档要求准备数据，平台将依据本文档定义的规范进行数据接收、校验和处理。

### 1.2 适用范围

本文档适用于以下接入场景：

| 接入方式 | 说明 | 适用条件 |
|---------|------|---------|
| 数据库直连 | 平台通过JDBC直连医院数据库读取数据 | 医院可提供只读数据库账号 |
| 视图提供 | 医院创建视图供平台查询 | 医院不允许直接访问基表 |
| 文件导出 | 医院定期导出数据文件供平台导入 | 无法提供数据库直连 |

### 1.3 术语定义

| 术语 | 英文 | 说明 |
|------|------|------|
| 首页序号 | SYXH | 患者当次就诊的唯一标识，全平台核心关联字段 |
| 病案号 | BLH | 患者在医院的永久病案管理编号 |
| 患者ID | PAT_ID | 部分医院系统使用的患者标识，与SYXH等价 |
| ICD-10 | International Classification of Diseases, 10th Revision | 国际疾病分类第10版，用于诊断编码 |
| ICD-9-CM-3 | International Classification of Diseases, 9th Revision, Clinical Modification, Volume 3 | 国际疾病分类第9版临床修订版第3卷，用于手术操作编码 |

### 1.4 通用约定

#### 1.4.1 字符编码

- 所有文本数据统一使用 **UTF-8** 编码
- 数据库建表时指定字符集为 `UTF-8` 或 `UTF8MB4`（MySQL）

#### 1.4.2 日期与时间格式

| 类型 | 格式 | 示例 |
|------|------|------|
| 日期 | `YYYY-MM-DD` | `2024-01-20` |
| 日期时间 | `YYYY-MM-DD HH:mm:ss` | `2024-01-20 10:30:00` |

#### 1.4.3 空值处理

- 允许为空的字段，在数据中应保持为 `NULL`，**不得使用空字符串 `''` 或 `"NULL"` 字符串代替**
- 文本类型字段如无内容，应设为 `NULL`，不得填入空格、`"无"`、`"-"` 等占位符

#### 1.4.4 数据关联规则

- 所有数据表通过 **SYXH（首页序号）** 关联到同一患者同一次就诊记录
- 部分表使用 **PAT_ID** 字段，其值与 SYXH 等价
- 同一患者的多次就诊会产生不同的 SYXH，请勿混淆

---

## 2. 核心标识字段说明

### 2.1 字段定义

| 字段名 | 中文名称 | 数据类型 | 长度 | 必填 | 说明 |
|--------|---------|---------|------|------|------|
| SYXH | 首页序号 | VARCHAR | 50 | **是** | 患者当次就诊的唯一标识，全平台数据关联的核心字段 |
| BLH | 病案号 | VARCHAR | 50 | **是** | 患者在医院的永久病案管理编号，同一患者多次就诊的病案号相同 |
| PAT_ID | 患者ID | VARCHAR | 50 | 否 | 部分医院系统使用的患者标识字段，其值应与 SYXH 一致 |

### 2.2 关联关系说明

```
                    SYXH（首页序号）
                         │
          ┌──────────────┼──────────────┬──────────────┐
          │              │              │              │
          ▼              ▼              ▼              ▼
    患者基本信息      诊断信息       手术操作        电子病历
    (PATIENTS)    (DIAGNOSIS)   (PROCEDURES)    (EMR_RECORD)
          │              │              │              │
          └──────────────┴──────────────┴──────────────┘
                                   │
                    ┌──────────────┼──────────────┬──────────────┐
                    │              │              │              │
                    ▼              ▼              ▼              ▼
                 医嘱信息       检查报告       检验结果       病理报告
            (MEDICAL_ORDERS) (RIS_RESULTS) (EXAM_RESULT) (PATHOLOGY)
```

**重要提示**：
- 如果医院系统使用其他字段（如 `PATIENT_ID`、`VISIT_NO` 等）作为主键，须在接入时建立与 `SYXH` 的映射关系
- 部分表使用 `PAT_ID` 字段代替 `SYXH`，两者在业务含义上等价，平台会自动处理映射

---

## 3. 数据表结构规范

### 3.1 患者基本信息表

#### 3.1.1 基本信息

| 属性 | 值 |
|------|-----|
| 标准表名 | `PATIENTS` |
| 别名/视图名 | `VW_BRSYK`、`CPOE_BRSYK` |
| 用途 | 存储患者的基本人口学信息和就诊信息 |
| 主键 | `SYXH` |
| 必需性 | **必需** |

#### 3.1.2 字段规范

| 序号 | 字段名 | 中文名称 | 数据类型 | 长度 | 必填 | 默认值 | 取值范围/枚举值 | 说明 |
|------|--------|---------|---------|------|------|--------|----------------|------|
| 1 | SYXH | 首页序号 | VARCHAR | 50 | **是** | 无 | 数字字符串 | 患者当次就诊唯一标识，主键 |
| 2 | BLH | 病案号 | VARCHAR | 50 | **是** | 无 | - | 患者永久病案编号 |
| 3 | VISIT_ID | 就诊ID | VARCHAR | 50 | 否 | NULL | - | 医院内部就诊流水号 |
| 4 | HZXM | 患者姓名 | VARCHAR | 100 | **是** | 无 | - | 患者真实姓名，去除前后空格 |
| 5 | SEX | 性别 | VARCHAR | 10 | **是** | 无 | `男` / `女` | 仅允许"男"或"女"两个值 |
| 6 | BIRTH | 出生日期 | VARCHAR | 20 | 否 | NULL | `YYYY-MM-DD` | 患者出生日期 |
| 7 | XSNL | 年龄 | VARCHAR | 10 | 否 | NULL | 数字字符串 | 虚岁年龄，入院时的周岁年龄 |
| 8 | KSDM | 科室代码 | VARCHAR | 50 | 否 | NULL | - | 入院科室在HIS系统中的代码 |
| 9 | BQDM | 病区代码 | VARCHAR | 50 | 否 | NULL | - | 患者所在病区代码 |
| 10 | RYKSMC | 入院科室名称 | VARCHAR | 100 | **是** | 无 | - | 患者入院时所在科室的标准名称 |
| 11 | CYKSMC | 出院科室名称 | VARCHAR | 100 | 否 | NULL | - | 患者出院时所在科室的标准名称 |
| 12 | BQMC | 出院病区名称 | VARCHAR | 100 | 否 | NULL | - | 患者出院时所在病区名称 |
| 13 | RYRQ | 入院日期 | VARCHAR | 20 | **是** | 无 | `YYYY-MM-DD` | 患者办理入院的日期 |
| 14 | RQRQ | 入科日期 | VARCHAR | 20 | 否 | NULL | `YYYY-MM-DD` | 患者转入当前科室的日期 |
| 15 | CQRQ | 出科日期 | VARCHAR | 20 | 否 | NULL | `YYYY-MM-DD` | 患者转出当前科室的日期 |
| 16 | CYRQ | 出院日期 | VARCHAR | 20 | 否 | NULL | `YYYY-MM-DD` | 患者办理出院的日期 |
| 17 | YSDM | 医生代码 | VARCHAR | 50 | 否 | NULL | - | 主管医生在HIS系统中的代码 |

#### 3.1.3 建表SQL（SQL Server）

```sql
CREATE TABLE PATIENTS (
    SYXH    NVARCHAR(50)  NOT NULL PRIMARY KEY,
    BLH     NVARCHAR(50),
    VISIT_ID NVARCHAR(50),
    HZXM    NVARCHAR(100) NOT NULL,
    SEX     NVARCHAR(10),
    BIRTH   NVARCHAR(20),
    XSNL    NVARCHAR(10),
    KSDM    NVARCHAR(50),
    BQDM    NVARCHAR(50),
    RYKSMC  NVARCHAR(100),
    CYKSMC  NVARCHAR(100),
    BQMC    NVARCHAR(100),
    RYRQ    NVARCHAR(20),
    RQRQ    NVARCHAR(20),
    CQRQ    NVARCHAR(20),
    CYRQ    NVARCHAR(20),
    YSDM    NVARCHAR(50)
);

CREATE INDEX IX_PATIENTS_BLH  ON PATIENTS(BLH);
CREATE INDEX IX_PATIENTS_RYRQ ON PATIENTS(RYRQ);
CREATE INDEX IX_PATIENTS_CYRQ ON PATIENTS(CYRQ);
```

#### 3.1.4 建表SQL（MySQL）

```sql
CREATE TABLE PATIENTS (
    SYXH    VARCHAR(50)  NOT NULL PRIMARY KEY COMMENT '首页序号',
    BLH     VARCHAR(50)  COMMENT '病案号',
    VISIT_ID VARCHAR(50) COMMENT '就诊ID',
    HZXM    VARCHAR(100) NOT NULL COMMENT '患者姓名',
    SEX     VARCHAR(10)  COMMENT '性别',
    BIRTH   VARCHAR(20)  COMMENT '出生日期',
    XSNL    VARCHAR(10)  COMMENT '年龄',
    KSDM    VARCHAR(50)  COMMENT '科室代码',
    BQDM    VARCHAR(50)  COMMENT '病区代码',
    RYKSMC  VARCHAR(100) COMMENT '入院科室名称',
    CYKSMC  VARCHAR(100) COMMENT '出院科室名称',
    BQMC    VARCHAR(100) COMMENT '出院病区名称',
    RYRQ    VARCHAR(20)  COMMENT '入院日期',
    RQRQ    VARCHAR(20)  COMMENT '入科日期',
    CQRQ    VARCHAR(20)  COMMENT '出科日期',
    CYRQ    VARCHAR(20)  COMMENT '出院日期',
    YSDM    VARCHAR(50)  COMMENT '医生代码',
    INDEX IDX_BLH (BLH),
    INDEX IDX_RYRQ (RYRQ),
    INDEX IDX_CYRQ (CYRQ)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者基本信息表';
```

#### 3.1.5 示例数据

```sql
INSERT INTO PATIENTS (SYXH, BLH, HZXM, SEX, BIRTH, XSNL, RYKSMC, CYKSMC, RYRQ, CYRQ) VALUES
('202401150001', 'BL20240001', '张三', '男', '1979-05-15', '45', '心内科', '心内科', '2024-01-10', '2024-01-20');
```

---

### 3.2 诊断信息表

#### 3.2.1 基本信息

| 属性 | 值 |
|------|-----|
| 标准表名 | `DIAGNOSIS` |
| 别名/视图名 | `MAIN_CODE`、`VW_BRZDQK`、`vw_icde_yy` |
| 用途 | 存储患者的疾病诊断信息，包括主要诊断、其他诊断和病理诊断 |
| 主键 | `SYXH` + `ORD`（复合主键） |
| 必需性 | **必需** |

#### 3.2.2 字段规范

| 序号 | 字段名 | 中文名称 | 数据类型 | 长度 | 必填 | 默认值 | 取值范围/枚举值 | 说明 |
|------|--------|---------|---------|------|------|--------|----------------|------|
| 1 | SYXH | 首页序号 | VARCHAR | 50 | **是** | 无 | - | 关联患者就诊记录 |
| 2 | BAH | 病案号 | VARCHAR | 50 | **是** | 无 | - | 病案号，与PATIENTS.BLH一致 |
| 3 | FLAG | 诊断类型标记 | INT | - | **是** | 无 | `0`=主要诊断, `1`=其他诊断, `2`=病理诊断 | 标识该条诊断的类型 |
| 4 | CODE | 诊断编码 | VARCHAR | 20 | **是** | 无 | ICD-10编码 | 疾病的标准ICD-10编码 |
| 5 | NAME | 诊断名称 | VARCHAR | 200 | **是** | 无 | - | 诊断的标准中文名称 |
| 6 | ORD | 排序号 | INT | - | **是** | 无 | 正整数，从1开始 | 诊断的排列顺序，主要诊断的ORD=1 |
| 7 | CODE_TYPE | 编码类型 | INT | - | 否 | NULL | `2`=出院诊断, `7`=病理诊断 | 标识编码所属的诊断类别 |
| 8 | TYPE_NAME | 类型名称 | VARCHAR | 50 | 否 | NULL | `出院诊断` / `病理诊断` | 编码类型的中文描述 |
| 9 | CODE_NAME | 编码名称 | VARCHAR | 200 | 否 | NULL | `主要诊断` / `其他诊断` | 诊断在类型中的角色描述 |

#### 3.2.3 FLAG字段详细说明

| FLAG值 | 含义 | 说明 |
|--------|------|------|
| 0 | 主要诊断 | 患者本次就诊的主要疾病诊断，每条就诊记录**有且仅有1条** |
| 1 | 其他诊断 | 除主要诊断外的其他疾病诊断，可有多条 |
| 2 | 病理诊断 | 基于病理组织学检查的诊断结论，可有多条 |

#### 3.2.4 建表SQL（SQL Server）

```sql
CREATE TABLE DIAGNOSIS (
    SYXH      NVARCHAR(50) NOT NULL,
    BAH       NVARCHAR(50),
    FLAG      INT          NOT NULL,
    CODE      NVARCHAR(20),
    NAME      NVARCHAR(200),
    ORD       INT          NOT NULL,
    CODE_TYPE INT,
    TYPE_NAME NVARCHAR(50),
    CODE_NAME NVARCHAR(200),
    CONSTRAINT PK_DIAGNOSIS PRIMARY KEY (SYXH, ORD)
);

CREATE INDEX IX_DIAGNOSIS_BAH  ON DIAGNOSIS(BAH);
CREATE INDEX IX_DIAGNOSIS_CODE ON DIAGNOSIS(CODE);
CREATE INDEX IX_DIAGNOSIS_FLAG ON DIAGNOSIS(FLAG);
```

#### 3.2.5 建表SQL（MySQL）

```sql
CREATE TABLE DIAGNOSIS (
    SYXH      VARCHAR(50)  NOT NULL COMMENT '首页序号',
    BAH       VARCHAR(50)  COMMENT '病案号',
    FLAG      INT          NOT NULL COMMENT '诊断类型标记(0=主要诊断,1=其他诊断,2=病理诊断)',
    CODE      VARCHAR(20)  COMMENT 'ICD-10编码',
    NAME      VARCHAR(200) COMMENT '诊断名称',
    ORD       INT          NOT NULL COMMENT '排序号',
    CODE_TYPE INT          COMMENT '编码类型(2=出院诊断,7=病理诊断)',
    TYPE_NAME VARCHAR(50)  COMMENT '类型名称',
    CODE_NAME VARCHAR(200) COMMENT '编码名称',
    PRIMARY KEY (SYXH, ORD),
    INDEX IDX_BAH (BAH),
    INDEX IDX_CODE (CODE),
    INDEX IDX_FLAG (FLAG)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='诊断信息表';
```

#### 3.2.6 示例数据

```sql
INSERT INTO DIAGNOSIS (SYXH, BAH, FLAG, CODE, NAME, ORD, CODE_TYPE, TYPE_NAME, CODE_NAME) VALUES
('202401150001', 'BL20240001', 0, 'I10',   '原发性高血压',   1, 2, '出院诊断', '主要诊断'),
('202401150001', 'BL20240001', 1, 'E11',   '2型糖尿病',      2, 2, '出院诊断', '其他诊断'),
('202401150001', 'BL20240001', 1, 'J18',   '肺炎',           3, 2, '出院诊断', '其他诊断'),
('202401150001', 'BL20240001', 2, 'C34.9', '肺恶性肿瘤',     1, 7, '病理诊断', '其他诊断');
```

---

### 3.3 手术操作表

#### 3.3.1 基本信息

| 属性 | 值 |
|------|-----|
| 标准表名 | `PROCEDURES` |
| 别名/视图名 | `SS_SSMZK` |
| 用途 | 存储患者住院期间接受的手术和操作信息 |
| 主键 | `SYXH` + `ORD`（复合主键） |
| 必需性 | **必需**（如患者无手术记录，提供空表即可） |

#### 3.3.2 字段规范

| 序号 | 字段名 | 中文名称 | 数据类型 | 长度 | 必填 | 默认值 | 取值范围/枚举值 | 说明 |
|------|--------|---------|---------|------|------|--------|----------------|------|
| 1 | SYXH | 首页序号 | VARCHAR | 50 | **是** | 无 | - | 关联患者就诊记录 |
| 2 | BLH | 住院号号 | VARCHAR | 50 | 否 | NULL | - | 住院号 |
| 3 | DATE | 手术日期 | VARCHAR | 20 | **是** | 无 | `YYYY-MM-DD` | 手术实施的日期 |
| 4 | CODE | 手术编码 | VARCHAR | 20 | **是** | 无 | ICD-9-CM-3编码 | 手术操作的标准ICD-9-CM-3编码 |
| 5 | NAME | 手术名称 | VARCHAR | 200 | **是** | 无 | - | 手术操作的标准中文名称 |
| 6 | LEVEL | 手术级别 | VARCHAR | 10 | 否 | NULL | `一级` / `二级` / `三级` / `四级` | 手术的分级 |
| 7 | DJDM | 等级代码 | VARCHAR | 10 | 否 | NULL | - | 手术等级在HIS系统中的代码 |
| 8 | ORD | 排序号 | VARCHAR | 10 | 否 | NULL | 正整数 | 手术的排列顺序 |
| 9 | TYPEORD | 类型排序 | VARCHAR | 10 | 否 | NULL | - | 手术类型的排序号 |
| 10 | MEMO | 备注 | VARCHAR | 500 | 否 | NULL | - | 手术相关备注信息 |
| 11 | OPER_TYPE | 操作类型 | VARCHAR | 50 | 否 | NULL | `手术` / `操作` | 标识该记录是手术还是操作 |

#### 3.3.3 建表SQL（SQL Server）

```sql
CREATE TABLE PROCEDURES (
    SYXH     NVARCHAR(50) NOT NULL,
    BLH      NVARCHAR(50),
    DATE     NVARCHAR(20),
    CODE     NVARCHAR(20),
    NAME     NVARCHAR(200),
    LEVEL    NVARCHAR(10),
    DJDM     NVARCHAR(10),
    ORD      NVARCHAR(10),
    TYPEORD  NVARCHAR(10),
    MEMO     NVARCHAR(500),
    OPER_TYPE NVARCHAR(50),
    CONSTRAINT PK_PROCEDURES PRIMARY KEY (SYXH, ORD)
);

CREATE INDEX IX_PROCEDURES_DATE ON PROCEDURES(DATE);
CREATE INDEX IX_PROCEDURES_CODE ON PROCEDURES(CODE);
```

#### 3.3.4 建表SQL（MySQL）

```sql
CREATE TABLE PROCEDURES (
    SYXH      VARCHAR(50)  NOT NULL COMMENT '首页序号',
    BLH       VARCHAR(50)  COMMENT '病历号',
    DATE      VARCHAR(20)  COMMENT '手术日期',
    CODE      VARCHAR(20)  COMMENT 'ICD-9-CM-3编码',
    NAME      VARCHAR(200) COMMENT '手术名称',
    LEVEL     VARCHAR(10)  COMMENT '手术级别',
    DJDM      VARCHAR(10)  COMMENT '等级代码',
    ORD       VARCHAR(10)  NOT NULL COMMENT '排序号',
    TYPEORD   VARCHAR(10)  COMMENT '类型排序',
    MEMO      VARCHAR(500) COMMENT '备注',
    OPER_TYPE VARCHAR(50)  COMMENT '操作类型',
    PRIMARY KEY (SYXH, ORD),
    INDEX IDX_DATE (DATE),
    INDEX IDX_CODE (CODE)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='手术操作表';
```

#### 3.3.5 示例数据

```sql
INSERT INTO PROCEDURES (SYXH, DATE, CODE, NAME, LEVEL, OPER_TYPE, ORD) VALUES
('202401150001', '2024-01-15', '36.1', '冠状动脉搭桥术', '四级', '手术', '1'),
('202401150001', '2024-01-16', '39.5', '血管吻合术',     '三级', '手术', '2');
```

---

### 3.4 电子病历表

#### 3.4.1 基本信息

| 属性 | 值 |
|------|-----|
| 标准表名 | `EMR_RECORD` |
| 别名/视图名 | `EMR_CPOE_BLWJJGNRK` |
| 用途 | 存储患者的电子病历文书，包括入院记录、出院记录、手术记录、病程记录等 |
| 主键 | 自增ID（建议） |
| 必需性 | **必需** |

#### 3.4.2 字段规范

| 序号 | 字段名 | 中文名称 | 数据类型 | 长度 | 必填 | 默认值 | 取值范围/枚举值 | 说明 |
|------|--------|---------|---------|------|------|--------|----------------|------|
| 1 | SYXH | 首页序号 | VARCHAR | 50 | **是** | 无 | - | 关联患者就诊记录 |
| 2 | HZXM | 患者姓名 | VARCHAR | 100 | 否 | NULL | - | 患者姓名 |
| 3 | KSMC | 科室名称 | VARCHAR | 100 | 否 | NULL | - | 书写病历的科室名称 |
| 4 | WJJGMC | 文件结构名称 | VARCHAR | 200 | **是** | 无 | 见下方枚举值 | 病历文书的类型名称 |
| 5 | WBNR | 文本内容 | TEXT | - | **是** | 无 | - | 病历文书的完整文本内容 |
| 6 | MBKMC | 模板名称 | VARCHAR | 200 | 否 | NULL | - | 使用的病历模板名称 |

#### 3.4.3 WJJGMC（病历类型）枚举值

| 类型名称 | 说明 | 必需性 |
|---------|------|--------|
| 入院记录 | 患者入院时的首次病程记录 | **必需** |
| 出院记录 | 患者出院时的总结记录 | **必需** |
| 手术记录 | 手术过程的详细记录 | 如有手术则必需 |
| 死亡记录 | 患者死亡后的总结记录 | 如有死亡则必需 |
| 病程记录 | 住院期间的日常病程记录 | 推荐提供 |
| 转入记录 | 患者从其他科室转入的记录 | 如有转科则必需 |
| 转出记录 | 患者转出到其他科室的记录 | 如有转科则必需 |
| 有创操作诊疗记录 | 有创操作的诊疗记录 | 如有则提供 |
| 危急值记录 | 危急值处理记录 | 如有则提供 |
| 主任医师查房记录 | 主任医师查房记录 | 推荐提供 |
| 副主任医师查房记录 | 副主任医师查房记录 | 推荐提供 |
| 剖宫产记录单 | 剖宫产手术记录 | 如有则提供 |
| 阴道分娩记录单 | 阴道分娩记录 | 如有则提供 |
| 日间手术24小时入出院记录 | 日间手术记录 | 如有则提供 |
| 24小时内入院死亡记录 | 24小时内死亡记录 | 如有则提供 |

#### 3.4.4 建表SQL（SQL Server）

```sql
CREATE TABLE EMR_RECORD (
    ID      BIGINT IDENTITY(1,1) PRIMARY KEY,
    SYXH    NVARCHAR(50) NOT NULL,
    HZXM    NVARCHAR(100),
    KSMC    NVARCHAR(100),
    WJJGMC  NVARCHAR(200),
    WBNR    NVARCHAR(MAX),
    MBKMC   NVARCHAR(200)
);

CREATE INDEX IX_EMR_RECORD_SYXH   ON EMR_RECORD(SYXH);
CREATE INDEX IX_EMR_RECORD_WJJGMC ON EMR_RECORD(WJJGMC);
```

#### 3.4.5 建表SQL（MySQL）

```sql
CREATE TABLE EMR_RECORD (
    ID      BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    SYXH    VARCHAR(50)  NOT NULL COMMENT '首页序号',
    HZXM    VARCHAR(100) COMMENT '患者姓名',
    KSMC    VARCHAR(100) COMMENT '科室名称',
    WJJGMC  VARCHAR(200) COMMENT '文件结构名称（病历类型）',
    WBNR    MEDIUMTEXT   COMMENT '病历文本内容',
    MBKMC   VARCHAR(200) COMMENT '模板名称',
    INDEX IDX_SYXH (SYXH),
    INDEX IDX_WJJGMC (WJJGMC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电子病历表';
```

#### 3.4.6 示例数据

```sql
INSERT INTO EMR_RECORD (SYXH, HZXM, KSMC, WJJGMC, WBNR, MBKMC) VALUES
('202401150001', '张三', '心内科', '入院记录',
 '患者男性，45岁，因"反复胸痛3天"入院。既往有高血压病史10年...',
 '标准入院记录模板');
```

---

### 3.5 医嘱信息表

#### 3.5.1 基本信息

| 属性 | 值 |
|------|-----|
| 标准表名 | `MEDICAL_ORDERS` |
| 别名/视图名 | `BQ_LSYZK`（长期医嘱）、`BQ_CQYZK`（长期医嘱）、`VW_LSYZK`（临时医嘱视图）、`VW_CQYZK`（长期医嘱视图） |
| 用途 | 存储患者的医嘱信息，包括长期医嘱和临时医嘱 |
| 主键 | 自增ID（建议） |
| 必需性 | **必需** |

#### 3.5.2 字段规范

| 序号 | 字段名 | 中文名称 | 数据类型 | 长度 | 必填 | 默认值 | 取值范围/枚举值 | 说明 |
|------|--------|---------|---------|------|------|--------|----------------|------|
| 1 | PAT_ID | 患者ID | VARCHAR | 50 | **是** | 无 | - | 患者标识，值应与SYXH一致 |
| 2 | OPERATION_ORDER_TIME | 医嘱时间 | VARCHAR | 20 | **是** | 无 | `YYYY-MM-DD HH:mm:ss` | 医嘱下达或执行的时间 |
| 3 | OPERATION_ORDER_CONTENT | 医嘱内容 | TEXT | - | **是** | 无 | - | 医嘱的具体内容文本 |

#### 3.5.3 医嘱数据来源说明

医院HIS系统中的医嘱通常分散在多个表中，平台支持从以下来源汇总：

| 来源表/视图 | 医嘱类型 | 过滤条件 |
|------------|---------|---------|
| BQ_LSYZK | 长期医嘱 | yzzt = 2（已执行） |
| BQ_CQYZK | 长期医嘱 | yzzt = 4（已停止） |
| VW_LSYZK | 临时医嘱 | yzzt = 2（已执行） |
| VW_CQYZK | 长期医嘱 | yzzt = 4（已停止） |

**数据过滤规则**：
- 排除医嘱类别（yzlb）不在 `'0'、'2'、'12'、'9'` 范围内的记录
- 排除医嘱内容以"停"或"取消"开头的记录
- 按 `SYXH + 医嘱内容 + 医嘱时间` 去重

#### 3.5.4 建表SQL（SQL Server）

```sql
CREATE TABLE MEDICAL_ORDERS (
    ID                      BIGINT IDENTITY(1,1) PRIMARY KEY,
    PAT_ID                  NVARCHAR(50) NOT NULL,
    OPERATION_ORDER_TIME    NVARCHAR(20),
    OPERATION_ORDER_CONTENT NVARCHAR(MAX)
);

CREATE INDEX IX_MEDICAL_ORDERS_PAT_ID ON MEDICAL_ORDERS(PAT_ID);
CREATE INDEX IX_MEDICAL_ORDERS_TIME   ON MEDICAL_ORDERS(OPERATION_ORDER_TIME);
```

#### 3.5.5 建表SQL（MySQL）

```sql
CREATE TABLE MEDICAL_ORDERS (
    ID                      BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    PAT_ID                  VARCHAR(50) NOT NULL COMMENT '患者ID（对应SYXH）',
    OPERATION_ORDER_TIME    VARCHAR(20) COMMENT '医嘱时间',
    OPERATION_ORDER_CONTENT TEXT        COMMENT '医嘱内容',
    INDEX IDX_PAT_ID (PAT_ID),
    INDEX IDX_TIME (OPERATION_ORDER_TIME)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医嘱信息表';
```

#### 3.5.6 示例数据

```sql
INSERT INTO MEDICAL_ORDERS (PAT_ID, OPERATION_ORDER_TIME, OPERATION_ORDER_CONTENT) VALUES
('202401150001', '2024-01-10 08:30:00', '阿司匹林 100mg qd po'),
('202401150001', '2024-01-10 08:30:00', '氯吡格雷 75mg qd po'),
('202401150001', '2024-01-10 09:00:00', '低分子肝素 4000IU q12h ih');
```

---

### 3.6 检查报告表

#### 3.6.1 基本信息

| 属性 | 值 |
|------|-----|
| 标准表名 | `RIS_RESULTS` |
| 别名/视图名 | `RIS_RESULTDATA` |
| 用途 | 存储患者的影像检查报告（CT、MRI、X光、超声等） |
| 主键 | 自增ID（建议） |
| 必需性 | **必需** |

#### 3.6.2 字段规范

| 序号 | 字段名 | 中文名称 | 数据类型 | 长度 | 必填 | 默认值 | 取值范围/枚举值 | 说明 |
|------|--------|---------|---------|------|------|--------|----------------|------|
| 1 | PAT_ID | 患者ID | VARCHAR | 50 | **是** | 无 | - | 患者标识，值应与SYXH一致 |
| 2 | ITEM_NAME | 项目名称 | VARCHAR | 200 | **是** | 无 | - | 检查项目的名称，如"胸部CT平扫" |
| 3 | CHECK_PART | 检查部位 | VARCHAR | 200 | 否 | NULL | - | 检查的身体部位，如"双肺" |
| 4 | ITEM_RESULT | 检查结果 | TEXT | - | **是** | 无 | - | 检查的诊断结论 |
| 5 | REPORT_TIME | 报告时间 | VARCHAR | 20 | **是** | 无 | `YYYY-MM-DD HH:mm:ss` | 报告出具的时间 |
| 6 | CHECK_VIEW | 检查所见 | TEXT | - | 否 | NULL | - | 检查的详细描述 |

#### 3.6.3 建表SQL（SQL Server）

```sql
CREATE TABLE RIS_RESULTS (
    ID          BIGINT IDENTITY(1,1) PRIMARY KEY,
    PAT_ID      NVARCHAR(50) NOT NULL,
    ITEM_NAME   NVARCHAR(200),
    CHECK_PART  NVARCHAR(200),
    ITEM_RESULT NVARCHAR(MAX),
    REPORT_TIME NVARCHAR(20),
    CHECK_VIEW  NVARCHAR(MAX)
);

CREATE INDEX IX_RIS_RESULTS_PAT_ID      ON RIS_RESULTS(PAT_ID);
CREATE INDEX IX_RIS_RESULTS_REPORT_TIME ON RIS_RESULTS(REPORT_TIME);
```

#### 3.6.4 建表SQL（MySQL）

```sql
CREATE TABLE RIS_RESULTS (
    ID          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    PAT_ID      VARCHAR(50)  NOT NULL COMMENT '患者ID（对应SYXH）',
    ITEM_NAME   VARCHAR(200) COMMENT '项目名称',
    CHECK_PART  VARCHAR(200) COMMENT '检查部位',
    ITEM_RESULT TEXT         COMMENT '检查结果/结论',
    REPORT_TIME VARCHAR(20)  COMMENT '报告时间',
    CHECK_VIEW  TEXT         COMMENT '检查所见/描述',
    INDEX IDX_PAT_ID (PAT_ID),
    INDEX IDX_REPORT_TIME (REPORT_TIME)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检查报告表';
```

#### 3.6.5 示例数据

```sql
INSERT INTO RIS_RESULTS (PAT_ID, ITEM_NAME, CHECK_PART, ITEM_RESULT, REPORT_TIME, CHECK_VIEW) VALUES
('202401150001', '胸部CT平扫', '双肺', '双肺纹理增多，未见明显实质性病变。', '2024-01-11 14:30:00', '胸廓对称，气管居中...'),
('202401150001', '心脏彩超',   '心脏', '左室射血分数正常，瓣膜未见明显异常。', '2024-01-12 10:00:00', '心脏各房室大小正常...');
```

---

### 3.7 检验结果表

#### 3.7.1 基本信息

| 属性 | 值 |
|------|-----|
| 标准表名 | `EXAM_RESULT` |
| 别名/视图名 | `EXAM_RESULTDATA` |
| 用途 | 存储患者的实验室检验结果（血常规、生化、免疫等） |
| 主键 | 自增ID（建议） |
| 必需性 | **必需** |

#### 3.7.2 字段规范

| 序号 | 字段名 | 中文名称 | 数据类型 | 长度 | 必填 | 默认值 | 取值范围/枚举值 | 说明 |
|------|--------|---------|---------|------|------|--------|----------------|------|
| 1 | SYXH | 首页序号 | VARCHAR | 50 | **是** | 无 | - | 关联患者就诊记录 |
| 2 | PAT_ID | 病历号 | VARCHAR | 50 | 否 | NULL | - | 病案号 |
| 3 | SPECIMEN_TYPE | 样本类型 | VARCHAR | 50 | 否 | NULL | `血液` / `尿液` / `粪便` / `脑脊液` 等 | 检验样本的类型 |
| 4 | EXAM_ITEMS_MEM | 检验项目组 | VARCHAR | 200 | 否 | NULL | - | 检验项目组的名称，如"血常规" |
| 5 | ITEM_CNAME | 检验项中文名 | VARCHAR | 200 | **是** | 无 | - | 检验项目的中文名称，如"白细胞计数" |
| 6 | ITEM_ENAME | 检验项英文名 | VARCHAR | 200 | 否 | NULL | - | 检验项目的英文名称 |
| 7 | ITEM_UNIT | 单位 | VARCHAR | 50 | 否 | NULL | - | 检验结果的计量单位 |
| 8 | JYJG1 | 检验结果1 | VARCHAR | 50 | 否 | NULL | - | 检验结果值（第1部分） |
| 9 | JYJG2 | 检验结果2 | VARCHAR | 50 | 否 | NULL | - | 检验结果值（第2部分） |
| 10 | JYJG3 | 检验结果3 | VARCHAR | 50 | 否 | NULL | - | 检验结果值（第3部分） |
| 11 | JYJG4 | 检验结果4 | VARCHAR | 50 | 否 | NULL | - | 检验结果值（第4部分） |
| 12 | JYJG5 | 检验结果5 | VARCHAR | 50 | 否 | NULL | - | 检验结果值（第5部分） |
| 13 | VALUE_FLAG | 异常标志 | VARCHAR | 10 | 否 | NULL | 上下箭头图标、阳 | 标识检验结果是否异常 |
| 14 | REFER_PRINT | 参考值 | VARCHAR | 100 | 否 | NULL | - | 检验项目的正常参考值范围 |
| 15 | APPROVE_DATE | 审核日期 | VARCHAR | 20 | 否 | NULL | `YYYY-MM-DD HH:mm:ss` | 检验报告审核通过的日期 |
| 16 | REPORT_TYPE | 报告类型 | VARCHAR | 20 | 否 | NULL | `住院` / `门诊` | 检验报告的类型 |

#### 3.7.3 检验结果值说明

检验结果可能以多种格式存储，平台支持以下格式：

- **单值格式**：结果存储在 `JYJG1` 中，如 `"120"`
- **多值格式**：结果分散在 `JYJG1`~`JYJG5` 中，平台会自动拼接
- **文本格式**：结果以文本形式存储，如 `"阳性"`、`"未见异常"`

#### 3.7.4 建表SQL（SQL Server）

```sql
CREATE TABLE EXAM_RESULT (
    ID              BIGINT IDENTITY(1,1) PRIMARY KEY,
    SYXH            NVARCHAR(50) NOT NULL,
    PAT_ID          NVARCHAR(50),
    SPECIMEN_TYPE   NVARCHAR(50),
    EXAM_ITEMS_MEM  NVARCHAR(200),
    ITEM_CNAME      NVARCHAR(200),
    ITEM_ENAME      NVARCHAR(200),
    ITEM_UNIT       NVARCHAR(50),
    JYJG1           NVARCHAR(50),
    JYJG2           NVARCHAR(50),
    JYJG3           NVARCHAR(50),
    JYJG4           NVARCHAR(50),
    JYJG5           NVARCHAR(50),
    VALUE_FLAG      NVARCHAR(10),
    REFER_PRINT     NVARCHAR(100),
    APPROVE_DATE    NVARCHAR(20),
    REPORT_TYPE     NVARCHAR(20)
);

CREATE INDEX IX_EXAM_RESULT_SYXH         ON EXAM_RESULT(SYXH);
CREATE INDEX IX_EXAM_RESULT_APPROVE_DATE ON EXAM_RESULT(APPROVE_DATE);
```

#### 3.7.5 建表SQL（MySQL）

```sql
CREATE TABLE EXAM_RESULT (
    ID              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    SYXH            VARCHAR(50)  NOT NULL COMMENT '首页序号',
    PAT_ID          VARCHAR(50)  COMMENT '病历号',
    SPECIMEN_TYPE   VARCHAR(50)  COMMENT '样本类型',
    EXAM_ITEMS_MEM  VARCHAR(200) COMMENT '检验项目组名称',
    ITEM_CNAME      VARCHAR(200) COMMENT '检验项中文名称',
    ITEM_ENAME      VARCHAR(200) COMMENT '检验项英文名称',
    ITEM_UNIT       VARCHAR(50)  COMMENT '单位',
    JYJG1           VARCHAR(50)  COMMENT '检验结果1',
    JYJG2           VARCHAR(50)  COMMENT '检验结果2',
    JYJG3           VARCHAR(50)  COMMENT '检验结果3',
    JYJG4           VARCHAR(50)  COMMENT '检验结果4',
    JYJG5           VARCHAR(50)  COMMENT '检验结果5',
    VALUE_FLAG      VARCHAR(10)  COMMENT '异常标志(H=偏高,L=偏低,N=正常)',
    REFER_PRINT     VARCHAR(100) COMMENT '参考值',
    APPROVE_DATE    VARCHAR(20)  COMMENT '审核日期',
    REPORT_TYPE     VARCHAR(20)  COMMENT '报告类型(住院/门诊)',
    INDEX IDX_SYXH (SYXH),
    INDEX IDX_APPROVE_DATE (APPROVE_DATE)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验结果表';
```

#### 3.7.6 示例数据

```sql
INSERT INTO EXAM_RESULT (SYXH, SPECIMEN_TYPE, EXAM_ITEMS_MEM, ITEM_CNAME, ITEM_UNIT, JYJG1, VALUE_FLAG, REFER_PRINT, APPROVE_DATE) VALUES
('202401150001', '血液', '血常规', '白细胞计数', '10^9/L', '12.5', 'H', '3.5-9.5', '2024-01-11 09:00:00'),
('202401150001', '血液', '血常规', '血红蛋白',   'g/L',    '140',  'N', '130-175',  '2024-01-11 09:00:00'),
('202401150001', '血液', '生化',   '空腹血糖',   'mmol/L', '7.8',  'H', '3.9-6.1',  '2024-01-11 09:30:00');
```

---

### 3.8 病理报告表

#### 3.8.1 基本信息

| 属性 | 值 |
|------|-----|
| 标准表名 | `PATHOLOGY_REPORT` |
| 别名/视图名 | 与检查报告共用 `RIS_RESULTS` 表，通过 `ITEM_NAME LIKE '%病理%'` 筛选 |
| 用途 | 存储患者的组织病理学检查报告 |
| 主键 | 自增ID（建议） |
| 必需性 | **必需**（如患者无病理检查，提供空表即可） |

#### 3.8.2 字段规范

病理报告复用检查报告表（`RIS_RESULTS`）的结构，字段定义与 [3.6 检查报告表](#36-检查报告表) 完全一致。

**筛选条件**：`ITEM_NAME` 字段值包含 `"病理"` 关键字。

| 序号 | 字段名 | 中文名称 | 数据类型 | 长度 | 必填 | 说明 |
|------|--------|---------|---------|------|------|------|
| 1 | PAT_ID | 患者ID | VARCHAR | 50 | **是** | 患者标识，值应与SYXH一致 |
| 2 | ITEM_NAME | 项目名称 | VARCHAR | 200 | **是** | 病理检查项目名称，如"组织病理检查" |
| 3 | CHECK_PART | 检查部位 | VARCHAR | 200 | 否 | 取材部位 |
| 4 | ITEM_RESULT | 病理诊断 | TEXT | **是** | 病理诊断结论 |
| 5 | REPORT_TIME | 报告时间 | VARCHAR | 20 | **是** | 报告出具时间 |
| 6 | CHECK_VIEW | 镜下所见 | TEXT | 否 | 显微镜下观察描述 |

#### 3.8.3 示例数据

```sql
INSERT INTO RIS_RESULTS (PAT_ID, ITEM_NAME, CHECK_PART, ITEM_RESULT, REPORT_TIME, CHECK_VIEW) VALUES
('202401150001', '组织病理检查', '右肺上叶', '（右肺上叶）腺癌，中分化。', '2024-01-13 15:00:00', '镜下见异型腺体浸润性生长...');
```

---

### 3.9 心电图结果表

#### 3.9.1 基本信息

| 属性 | 值 |
|------|-----|
| 标准表名 | `ECG_RESULT` |
| 别名/视图名 | `ViewReportwzh` |
| 用途 | 存储患者的心电图检查结果 |
| 主键 | 自增ID（建议） |
| 必需性 | **必需**（如患者无心电图检查，提供空表即可） |

#### 3.9.2 字段规范

| 序号 | 字段名 | 中文名称 | 数据类型 | 长度 | 必填 | 默认值 | 取值范围/枚举值 | 说明 |
|------|--------|---------|---------|------|------|--------|----------------|------|
| 1 | SYXH | 首页序号 | VARCHAR | 50 | **是** | 无 | - | 关联患者就诊记录 |
| 2 | REPORT_NAME | 检查项目名称 | VARCHAR | 200 | **是** | 无 | - | 心电图检查项目名称 |
| 3 | APPLY_DATE | 检查日期 | VARCHAR | 20 | **是** | 无 | `YYYY-MM-DD HH:mm:ss` | 心电图检查的日期 |
| 4 | DIAGNOSTIC_RESULT | 诊断结果 | VARCHAR | 500 | **是** | 无 | - | 心电图诊断结论 |
| 5 | REPORT_DESCRIPTION | 报告描述 | TEXT | - | 否 | NULL | - | 心电图详细描述 |

#### 3.9.3 建表SQL（SQL Server）

```sql
CREATE TABLE ECG_RESULT (
    ID                  BIGINT IDENTITY(1,1) PRIMARY KEY,
    SYXH                NVARCHAR(50) NOT NULL,
    REPORT_NAME         NVARCHAR(200),
    APPLY_DATE          NVARCHAR(20),
    DIAGNOSTIC_RESULT   NVARCHAR(500),
    REPORT_DESCRIPTION  NVARCHAR(MAX)
);

CREATE INDEX IX_ECG_RESULT_SYXH ON ECG_RESULT(SYXH);
```

#### 3.9.4 建表SQL（MySQL）

```sql
CREATE TABLE ECG_RESULT (
    ID                  BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    SYXH                VARCHAR(50)  NOT NULL COMMENT '首页序号',
    REPORT_NAME         VARCHAR(200) COMMENT '检查项目名称',
    APPLY_DATE          VARCHAR(20)  COMMENT '检查日期',
    DIAGNOSTIC_RESULT   VARCHAR(500) COMMENT '诊断结果',
    REPORT_DESCRIPTION  TEXT         COMMENT '报告描述',
    INDEX IDX_SYXH (SYXH)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='心电图结果表';
```

#### 3.9.5 示例数据

```sql
INSERT INTO ECG_RESULT (SYXH, REPORT_NAME, APPLY_DATE, DIAGNOSTIC_RESULT) VALUES
('202401150001', '常规12导联心电图', '2024-01-10 09:00:00', '窦性心律，ST-T改变，提示心肌缺血可能。');
```

---

### 3.10 未归档手术表

#### 3.10.1 基本信息

| 属性 | 值 |
|------|-----|
| 标准表名 | `UNCATEGORIZED_SURGERIES` |
| 别名/视图名 | `SS_SSDJK` |
| 用途 | 存储已在手术登记表中登记但尚未正式归档的手术记录 |
| 主键 | 自增ID（建议） |
| 必需性 | 推荐提供 |

#### 3.10.2 字段规范

| 序号 | 字段名 | 中文名称 | 数据类型 | 长度 | 必填 | 默认值 | 取值范围/枚举值 | 说明 |
|------|--------|---------|---------|------|------|--------|----------------|------|
| 1 | SYXH | 首页序号 | VARCHAR | 50 | **是** | 无 | - | 关联患者就诊记录 |
| 2 | BLH | 病历号 | VARCHAR | 50 | 否 | NULL | - | 病案号 |
| 3 | SSDM | 手术代码 | VARCHAR | 50 | **是** | 无 | - | 手术在HIS系统中的代码 |
| 4 | SSMC | 手术名称 | VARCHAR | 200 | **是** | 无 | - | 手术的标准中文名称 |
| 5 | MEMO | 备注 | VARCHAR | 500 | 否 | NULL | - | 手术备注信息 |
| 6 | DJRQ | 登记日期 | VARCHAR | 20 | 否 | NULL | `YYYY-MM-DD` | 手术登记的日期 |
| 7 | MZMC | 麻醉名称 | VARCHAR | 100 | 否 | NULL | - | 麻醉方式名称 |
| 8 | DJMC | 等级名称 | VARCHAR | 50 | 否 | NULL | - | 手术等级名称 |

#### 3.10.3 建表SQL（SQL Server）

```sql
CREATE TABLE UNCATEGORIZED_SURGERIES (
    ID    BIGINT IDENTITY(1,1) PRIMARY KEY,
    SYXH  NVARCHAR(50) NOT NULL,
    BLH   NVARCHAR(50),
    SSDM  NVARCHAR(50),
    SSMC  NVARCHAR(200),
    MEMO  NVARCHAR(500),
    DJRQ  NVARCHAR(20),
    MZMC  NVARCHAR(100),
    DJMC  NVARCHAR(50)
);

CREATE INDEX IX_UNCATEGORIZED_SURGERIES_SYXH ON UNCATEGORIZED_SURGERIES(SYXH);
```

#### 3.10.4 建表SQL（MySQL）

```sql
CREATE TABLE UNCATEGORIZED_SURGERIES (
    ID    BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    SYXH  VARCHAR(50)  NOT NULL COMMENT '首页序号',
    BLH   VARCHAR(50)  COMMENT '病历号',
    SSDM  VARCHAR(50)  COMMENT '手术代码',
    SSMC  VARCHAR(200) COMMENT '手术名称',
    MEMO  VARCHAR(500) COMMENT '备注',
    DJRQ  VARCHAR(20)  COMMENT '登记日期',
    MZMC  VARCHAR(100) COMMENT '麻醉名称',
    DJMC  VARCHAR(50)  COMMENT '等级名称',
    INDEX IDX_SYXH (SYXH)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='未归档手术表';
```

#### 3.10.5 示例数据

```sql
INSERT INTO UNCATEGORIZED_SURGERIES (SYXH, SSDM, SSMC, DJRQ, MZMC, DJMC) VALUES
('202401150001', 'SS001', '冠状动脉搭桥术', '2024-01-15', '全身麻醉', '四级');
```

---

### 3.11 未登记手术说明

#### 3.11.1 概念定义

**未登记手术**是指患者住院期间实际实施但尚未在病案系统中完成正式登记归档的手术操作。这类手术通常具有以下特征：

- 手术已执行并记录在手术麻醉系统或临床系统中
- 病案首页的手术登记状态标记为"未登记"（`IsRegist=0`）
- 需要后续补充完善手术编码和归档流程

#### 3.11.2 数据来源

未登记手术数据来源于手术操作表（`PROCEDURES` / `SS_SSMZK`），通过以下筛选条件获取：

```sql
-- SQL Server 示例
SELECT *
FROM T_dmr_card_base a
INNER JOIN T_dmr_card_icpm b ON a.PatId = b.patid 
INNER JOIN SS_SSMZK ss ON b.OperIcpm = ss.id  
WHERE a.IsRegist = 0  -- 未登记标志
```

#### 3.11.3 字段规范

未登记手术使用与 [3.3 手术操作表](#33-手术操作表) 完全相同的字段结构，包括：

| 字段名 | 中文名称 | 数据类型 | 说明 |
|--------|---------|---------|------|
| SYXH | 首页序号 | VARCHAR(50) | 关联患者就诊记录 |
| BLH | 病历号 | VARCHAR(50) | 病案号 |
| DATE | 手术日期 | VARCHAR(20) | 手术实施日期 |
| CODE | 手术编码 | VARCHAR(20) | ICD-9-CM-3编码 |
| NAME | 手术名称 | VARCHAR(200) | 手术标准名称 |
| LEVEL | 手术级别 | VARCHAR(10) | 一级/二级/三级/四级 |
| ORD | 排序号 | VARCHAR(10) | 手术排列顺序 |
| MEMO | 备注 | VARCHAR(500) | 手术备注信息 |
| OPER_TYPE | 操作类型 | VARCHAR(50) | 手术/操作 |

#### 3.11.4 业务规则

| 规则项 | 说明 |
|--------|------|
| 数据完整性 | 未登记手术应包含完整的手术基本信息（日期、名称、编码） |
| 时效性要求 | 建议在手术后3个工作日内完成登记归档 |
| 编码要求 | 即使未登记，也应尽量提供ICD-9-CM-3手术编码 |
| 与已登记手术区分 | 平台通过 `IsRegist` 字段自动区分已登记和未登记手术 |

#### 3.11.5 接入建议

- **如果医院有手术登记状态管理**：请提供 `IsRegist` 字段或等效的状态标识字段
- **如果医院无此区分**：可将所有手术视为已登记，未登记手术列表返回空即可
- **字段映射**：如医院使用其他字段名表示登记状态，请在接入时说明映射关系

---

## 4. 数据格式标准

### 4.1 文本字段规范

| 规则 | 说明 |
|------|------|
| 禁止前后空格 | 所有文本字段值不得包含前导空格和尾随空格 |
| 禁止空字符串 | 无内容的文本字段应设为 `NULL`，不得使用 `''` |
| 禁止占位符 | 不得使用 `"无"`、`"-"`、`"N/A"`、`"暂无"` 等占位符代替 `NULL` |
| 特殊字符 | 文本中不得包含不可见控制字符（ASCII 0-31） |

### 4.2 日期时间格式

| 场景 | 格式 | 示例 |
|------|------|------|
| 纯日期 | `YYYY-MM-DD` | `2024-01-20` |
| 日期+时间 | `YYYY-MM-DD HH:mm:ss` | `2024-01-20 10:30:00` |

**校验规则**：
- 月份范围：`01`-`12`
- 日期范围：`01`-`31`（需与月份匹配）
- 小时范围：`00`-`23`
- 分钟范围：`00`-`59`
- 秒钟范围：`00`-`59`

### 4.3 编码字段规范

| 编码类型 | 标准 | 格式要求 | 示例 |
|---------|------|---------|------|
| ICD-10诊断编码 | WHO ICD-10 | 大写字母+数字，可含小数点 | `I10`、`E11`、`C34.9` |
| ICD-9-CM-3手术编码 | WHO ICD-9-CM-3 | 数字，可含小数点 | `36.1`、`39.5` |

### 4.4 性别字段规范

| 允许值 | 说明 |
|--------|------|
| `男` | 男性 |
| `女` | 女性 |

> 不得使用 `M`/`F`、`1`/`2`、`male`/`female` 等其他表示方式。

---

## 5. 数据质量要求

### 5.1 完整性要求

| 检查项 | 要求 | 说明 |
|--------|------|------|
| SYXH关联完整性 | 100% | 所有数据表中的SYXH必须能在PATIENTS表中找到对应记录 |
| 必填字段完整率 | 100% | 标记为"必填"的字段不得为NULL |
| 主要诊断唯一性 | 100% | 每条就诊记录有且仅有1条FLAG=0的诊断记录 |

### 5.2 一致性要求

| 检查项 | 要求 | 说明 |
|--------|------|------|
| 日期逻辑一致性 | 100% | 出院日期不得早于入院日期，手术日期应在入院日期和出院日期之间 |
| 性别一致性 | 100% | 同一患者的性别在不同就诊记录中应保持一致 |
| 编码格式一致性 | 100% | ICD编码应符合标准格式 |

### 5.3 准确性要求

| 检查项 | 要求 | 说明 |
|--------|------|------|
| ICD编码有效性 | ≥ 95% | 诊断编码应为有效的ICD-10编码 |
| 手术编码有效性 | ≥ 95% | 手术编码应为有效的ICD-9-CM-3编码 |

---

## 6. 接入方式说明

### 6.1 方式一：数据库直连（推荐）

医院提供只读数据库账号，平台通过JDBC直连读取数据。

**要求**：
- 提供数据库类型（MySQL / SQL Server / Oracle）
- 提供数据库连接地址和端口
- 提供只读账号和密码
- 确保平台服务器IP可访问数据库

### 6.2 方式二：视图提供

医院在现有数据库上创建视图，平台通过视图读取数据。

**要求**：
- 视图字段名和数据类型须与本文档规范一致
- 视图查询性能应满足平台响应时间要求（单患者查询 < 2秒）

### 6.3 方式三：文件导出

医院定期导出CSV或Excel文件，平台通过SFTP或共享目录获取。

**要求**：
- 文件编码为UTF-8
- CSV文件首行为字段名（与本文档规范一致）
- 日期时间格式符合本文档规范

---

## 7. 常见问题（FAQ）

### Q1：医院HIS系统中的表名与文档不一致怎么办？

平台支持字段映射配置。接入时只需提供医院实际表名和字段名与标准字段的对应关系，平台会自动完成映射。无需修改医院现有系统。

### Q2：医院使用PAT_ID而非SYXH怎么办？

`PAT_ID` 与 `SYXH` 在业务含义上等价，平台会自动处理。只需确保所有数据表中的患者标识字段值一致即可。

### Q3：部分数据表医院暂时无法提供怎么办？

请按照以下优先级准备数据：
1. **P0（必须提供）**：患者基本信息、诊断信息、电子病历
2. **P1（强烈建议）**：手术操作、医嘱信息、检查报告、检验结果
3. **P2（推荐提供）**：病理报告、心电图、未归档手术

### Q4：一个患者多次住院，SYXH如何处理？

每次住院产生独立的SYXH。同一患者的多次住院通过BLH（病案号）关联，但数据查询以SYXH为单位。

### Q5：诊断编码使用ICD-10临床版还是医保版？

平台优先使用ICD-10临床版编码。如医院同时提供多个版本，请在接入时说明各版本对应的字段。

### Q6：电子病历的文本内容有长度限制吗？

建议单条记录不超过10MB。如病历内容过长，请分段存储为多条记录。

---

## 8. 附录

### 8.1 数据表清单汇总

| 序号 | 表名 | 中文名称 | 必需性 | 主键 | 说明 |
|------|------|---------|--------|------|------|
| 1 | PATIENTS | 患者基本信息表 | **必需** | SYXH | 患者基本人口学信息 |
| 2 | DIAGNOSIS | 诊断信息表 | **必需** | SYXH + ORD | 疾病诊断信息 |
| 3 | PROCEDURES | 手术操作表 | **必需** | SYXH + ORD | 已登记的手术操作 |
| 4 | EMR_RECORD | 电子病历表 | **必需** | 自增ID | 各类病历文书 |
| 5 | MEDICAL_ORDERS | 医嘱信息表 | **必需** | 自增ID | 长期和临时医嘱 |
| 6 | RIS_RESULTS | 检查报告表 | **必需** | 自增ID | 影像检查报告 |
| 7 | EXAM_RESULT | 检验结果表 | **必需** | 自增ID | 实验室检验结果 |
| 8 | PATHOLOGY_REPORT | 病理报告表 | **必需** | 自增ID | 组织病理学报告 |
| 9 | ECG_RESULT | 心电图结果表 | **必需** | 自增ID | 心电图检查结果 |
| 10 | UNCATEGORIZED_SURGERIES | 未归档手术表 | 推荐 | 自增ID | 已登记但未归档的手术 |
| 11 | - | 未登记手术 | 推荐 | - | 使用PROCEDURES表，通过IsRegist=0筛选 |

### 8.2 字段映射模板

接入时请填写以下字段映射表，将医院实际字段名与标准字段名对应：

| 标准字段名 | 医院实际字段名 | 备注 |
|-----------|---------------|------|
| SYXH | ___________ | |
| BLH | ___________ | |
| HZXM | ___________ | |
| ... | ___________ | |

### 8.3 联系方式

如在数据准备过程中遇到任何问题，请联系平台技术支持团队。

---

## 文档修订记录

| 版本 | 日期 | 修订内容 | 修订人 |
|------|------|---------|--------|
| V1.0 | 2024-03-27 | 初始版本 | 技术架构组 |
| V2.0 | 2026-05-13 | 重构为正式外部接入规范，补充字段属性、数据格式标准、FAQ | 技术架构组 |