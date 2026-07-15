# 数据库表结构要求文档 - 完整性评估报告

## 文档信息

| 项目 | 内容 |
|-----|------|
| 评估文档 | `数据库表结构要求文档.md` |
| 评估日期 | 2026-05-13 |
| 评估范围 | 文档覆盖度、字段完整性、与实际代码一致性 |
| 评估方法 | 逐表对比文档定义 ↔ Java实体类 ↔ Mapper XML ↔ SQL建表脚本 |

---

## 1. 总体评估结论

### 1.1 文档定位

该文档本质上是一份**面向医院/第三方的数据接入规范文档**，而非项目内部的数据字典。它告诉接入方"需要准备哪些数据表、每个表需要哪些字段"，属于**需求规格说明**层面。

### 1.2 核心评估结果

| 评估维度 | 评分 | 说明 |
|---------|------|------|
| 数据实体覆盖度 | ⭐⭐⭐⭐ (80%) | 覆盖了10类核心业务数据，但缺少AI预测、编码对比等内部实体 |
| 字段属性完整性 | ⭐⭐⭐ (65%) | 缺少数据类型、长度限制、默认值、是否必填等关键属性 |
| 与实际代码一致性 | ⭐⭐⭐ (60%) | 存在多处字段差异和命名不一致 |
| 字段关联关系说明 | ⭐⭐ (40%) | 仅提及SYXH关联，缺少表间JOIN关系说明 |
| 通用/业务字段区分 | ⭐ (20%) | 完全没有区分通用标准字段与特定业务场景字段 |

---

## 2. 数据实体覆盖度分析

### 2.1 文档已覆盖的实体（10个）

| 序号 | 文档表名 | 对应Java实体 | 对应Mapper XML | 状态 |
|------|---------|-------------|---------------|------|
| 1 | PATIENTS | Patients.java | PatientMapper.xml | ✅ 已实现 |
| 2 | DIAGNOSIS | MainCode.java | DiagnosisMapper.xml | ✅ 已实现 |
| 3 | PROCEDURES | Procedures.java | ProcedureMapper.xml | ✅ 已实现 |
| 4 | EMR_RECORD | EmrRecord.java | EmrRecordMapper.xml | ✅ 已实现 |
| 5 | MEDICAL_ORDERS | TempMedicalOrders.java | MedicalOrderMapper.xml | ✅ 已实现 |
| 6 | RIS_RESULTS | RisResults.java | RisReportMapper.xml | ✅ 已实现 |
| 7 | EXAM_RESULT | ExamResult.java | ExamResultMapper.xml | ✅ 已实现 |
| 8 | PATHOLOGY_REPORT | RisResults.java（复用） | PathologyReportMapper.xml | ✅ 已实现 |
| 9 | ECG_RESULT | EcgResult.java | EcgResultMapper.xml | ✅ 已实现 |
| 10 | UNCATEGORIZED_SURGERIES | UncategorizedSurgeries.java | UncategorizedSurgeriesMapper.xml | ✅ 已实现 |

### 2.2 文档未覆盖的实体（12个）⚠️

| 序号 | Java实体 | 用途 | 重要程度 |
|------|---------|------|---------|
| 1 | Diagnoses.java | 诊断聚合类（main + others + pathologys） | 高 |
| 2 | RisOrPathologyResult.java | 检查/病理结果简化版 | 中 |
| 3 | ExamReport.java | 检查报告实体 | 中 |
| 4 | MedicalRecordSummary.java | 诊疗记录摘要 | 中 |
| 5 | MedicationRecord.java | 用药记录 | 中 |
| 6 | MedicalRecordPrediction.java | AI预测编码结果（有@TableName） | 高 |
| 7 | PredictionLog.java | 大模型预测日志（有@TableName） | 高 |
| 8 | EmrPredictionLog.java | 电子病历预测日志（有@TableName） | 高 |
| 9 | AiCoding.java | AI编码查询结果 | 高 |
| 10 | ClinicalCoding.java | 临床编码查询结果 | 高 |
| 11 | CodingCompareResult.java | 编码对比结果 | 中 |
| 12 | TripleCodingCompareResult.java | 三方编码对比结果 | 中 |
| 13 | BaId.java | 病案ID映射 | 低 |

> **结论**：文档遗漏了约55%的实体类，特别是AI预测、编码对比等核心业务实体。

---

## 3. 字段属性完整性分析

### 3.1 文档提供的字段属性

文档对每个字段提供了以下属性：

| 属性 | 是否提供 | 说明 |
|------|---------|------|
| 字段名 | ✅ 是 | 中英文名称 |
| 数据类型 | ⚠️ 部分 | 仅标注VARCHAR/TEXT/INT，未标注具体长度 |
| 长度限制 | ⚠️ 部分 | 部分字段标注了长度，如VARCHAR(50) |
| 格式要求 | ⚠️ 部分 | 仅日期字段标注了YYYY-MM-DD格式 |
| 默认值 | ❌ 否 | 建表SQL中有DEFAULT，但字段说明表中未列出 |
| 是否必填 | ⚠️ 部分 | 用✅/⚠️标记，但标准不统一 |
| 示例值 | ⚠️ 部分 | 仅少数字段提供了示例 |
| 枚举值范围 | ❌ 否 | 如FLAG字段的0/1/2含义在注释中，但未系统化 |
| 业务规则 | ❌ 否 | 如"SYXH全平台唯一"等约束未明确 |

### 3.2 缺失的关键属性

以PATIENTS表为例，文档提供的字段说明：

```
| SYXH | VARCHAR(50) | ✅ | 首页序号，患者当次就诊的唯一标识 | "202401150001" |
```

**缺失的属性**：
- ❌ 是否为主键
- ❌ 是否有索引
- ❌ 是否自增
- ❌ 字符集/编码要求
- ❌ 是否可为NULL
- ❌ 默认值
- ❌ 外键约束
- ❌ 唯一性约束

---

## 4. 与实际代码一致性分析

### 4.1 PATIENTS 表对比

| 文档字段 | Java实体字段 | Mapper XML映射 | 一致性 |
|---------|-------------|---------------|--------|
| SYXH | syxh | SYXH | ✅ 一致 |
| BLH | blh | BLH | ✅ 一致 |
| VISIT_ID | visitId | ❌ 未映射 | ⚠️ 实体有，Mapper未映射 |
| HZXM | hzxm | ❌ 注释掉了 | ⚠️ Mapper中HZXM被注释 |
| SEX | sex | SEX | ✅ 一致 |
| BIRTH | birth | BIRTH | ✅ 一致 |
| XSNL | xsnl | XSNL | ✅ 一致 |
| KSDM | ksdm | ❌ 未映射 | ⚠️ 实体有，Mapper未映射 |
| BQDM | bqdm | BQDM | ✅ 一致 |
| RYKSMC | ryksmc | ryksmc | ✅ 一致 |
| CYKSMC | cyksmc | cyksmc | ✅ 一致 |
| BQMC | bqmc | bqmc | ✅ 一致 |
| RYRQ | ryrq | RYRQ | ✅ 一致 |
| RQRQ | rqrq | ❌ 未映射 | ⚠️ 实体有，Mapper未映射 |
| CQRQ | cqrq | ❌ 未映射 | ⚠️ 实体有，Mapper未映射 |
| CYRQ | cyrq | CYRQ | ✅ 一致 |
| YSDM | ysdm | ysdm | ✅ 一致 |
| CREATE_TIME | ❌ 无 | ❌ 无 | ⚠️ 文档有，代码无 |
| UPDATE_TIME | ❌ 无 | ❌ 无 | ⚠️ 文档有，代码无 |

**差异总结**：
1. `VISIT_ID`、`KSDM`、`RQRQ`、`CQRQ` 在实体中定义但Mapper XML未映射
2. `HZXM` 在Mapper XML中被注释掉（`<!-- <result column="HZXM" property="hzxm" /> -->`）
3. `CREATE_TIME`、`UPDATE_TIME` 文档有但代码中完全不存在

### 4.2 DIAGNOSIS 表对比

| 文档字段 | Java实体字段 | Mapper XML映射 | 一致性 |
|---------|-------------|---------------|--------|
| ID | ❌ 无 | ❌ 无 | ⚠️ 文档有，代码无 |
| SYXH | syxh | syxh | ✅ 一致 |
| BAH | bah | bah | ✅ 一致 |
| FLAG | flag | flag | ✅ 一致 |
| CODE | code | code | ✅ 一致 |
| NAME | name | name | ✅ 一致 |
| ORD | ord | ord | ✅ 一致 |
| CODE_TYPE | codeType | codeType | ✅ 一致 |
| TYPE_NAME | typeName | typeName | ✅ 一致 |
| CODE_NAME | codeName | codeName | ✅ 一致 |
| CREATE_TIME | ❌ 无 | ❌ 无 | ⚠️ 文档有，代码无 |

**差异总结**：
1. 文档中的`ID`（自增主键）在代码中不存在——因为实际数据来自视图`vw_icde_yy`，不是实体表
2. 文档中的`CREATE_TIME`在代码中不存在

### 4.3 EMR_RECORD 表对比

| 文档字段 | Java实体字段 | Mapper XML映射 | 一致性 |
|---------|-------------|---------------|--------|
| ID | ❌ 无 | ❌ 无 | ⚠️ 文档有，代码无 |
| SYXH | syxh | SYXH | ✅ 一致 |
| HZXM | hzxm | HZXM | ✅ 一致 |
| KSMC | ksmc | ❌ 未映射 | ⚠️ 实体有，Mapper未映射 |
| WJJGMC | wjjgmc | WJJGMC | ✅ 一致 |
| WBNR | wbnr | WBNR | ✅ 一致 |
| MBKMC | mbkmc | MBKMC | ✅ 一致 |
| CREATE_TIME | ❌ 无 | ❌ 无 | ⚠️ 文档有，代码无 |

**差异总结**：
1. `KSMC` 在实体中定义但Mapper XML的resultMap未映射（虽然SQL查询中有该字段）
2. 文档中的`ID`和`CREATE_TIME`在代码中不存在

### 4.4 命名风格不一致

| 位置 | 风格 | 示例 |
|------|------|------|
| 文档 | 大写+下划线 | `OPERATION_ORDER_TIME` |
| Java实体 | 驼峰命名 | `operationOrderTime` |
| Mapper XML列名 | 混合风格 | 有的用`operationOrderTime`，有的用`SYXH` |

---

## 5. 字段关联关系分析

### 5.1 文档中说明的关联关系

文档仅说明了以下关联：

| 关联 | 说明 |
|------|------|
| SYXH → 所有表 | "所有表通过SYXH关联患者" |

### 5.2 实际代码中的关联关系（文档未说明）

| 关联关系 | 涉及表 | 说明 |
|---------|--------|------|
| PAT_ID ↔ SYXH | MEDICAL_ORDERS, RIS_RESULTS | 部分表使用PAT_ID而非SYXH |
| EMRXH + BLXH | EMR_RECORD | 电子病历通过EMRXH和BLXH关联 |
| Queryid | EXAM_RESULT | Orders. Queryid = ExamResult. Queryid = ExamReport. QueryId |
| ApplyNo | RIS_RESULTS | ris_list.ApplyNo = RIS_Result.ApplyNo |
| RYKSDM = ID | PATIENTS ↔ EMR_SYS_KSBMK | 入院科室代码关联科室名称 |
| patid + IsRegist | DIAGNOSIS | 诊断数据需要IsRegist=1过滤 |
| yzzt + yzlb | MEDICAL_ORDERS | 医嘱需要状态和类别过滤 |

### 5.3 缺失的关联说明

- ❌ 未说明PAT_ID与SYXH的等价关系
- ❌ 未说明诊断表与手术表的FLAG字段关联
- ❌ 未说明EMR_RECORD的多表JOIN查询逻辑
- ❌ 未说明检验结果的多表UNION查询逻辑
- ❌ 未说明病理报告与检查报告共用RisResults实体

---

## 6. 通用字段与业务特定字段区分

### 6.1 当前状态

文档**完全没有区分**通用标准字段与特定业务场景字段。所有字段平铺列出，未做任何分类标记。

### 6.2 建议的分类方式

#### 通用标准字段（所有表都应具备）

| 字段 | 说明 |
|------|------|
| SYXH / PAT_ID | 患者关联标识 |
| CREATE_TIME | 创建时间 |
| UPDATE_TIME | 更新时间 |

#### 业务特定字段（各表独有）

| 表 | 业务特定字段 |
|----|-------------|
| PATIENTS | HZXM, SEX, BIRTH, RYKSMC, CYKSMC... |
| DIAGNOSIS | CODE, NAME, FLAG, ORD... |
| PROCEDURES | CODE, NAME, DATE, LEVEL... |

---

## 7. 关键问题汇总

### 7.1 严重问题（P0）

| 编号 | 问题 | 影响 |
|------|------|------|
| P0-1 | 文档遗漏了MedicalRecordPrediction、PredictionLog等AI预测相关实体 | 接入方无法了解AI编码功能的数据结构 |
| P0-2 | PATIENTS表的HZXM字段在Mapper XML中被注释 | 患者姓名可能无法正确映射 |
| P0-3 | 文档中的PATHOLOGY_REPORT与实际代码不一致（代码复用RisResults） | 接入方可能按文档建表但代码无法读取 |

### 7.2 重要问题（P1）

| 编号 | 问题 | 影响 |
|------|------|------|
| P1-1 | 字段属性不完整（缺少默认值、枚举范围、业务规则） | 接入方可能填入不符合要求的数据 |
| P1-2 | 表间关联关系说明不足 | 接入方不理解数据如何关联查询 |
| P1-3 | 未区分通用字段与业务字段 | 接入方不清楚哪些字段是必需的 |
| P1-4 | 文档中的ID/CREATE_TIME字段在代码中不存在 | 接入方按文档建表会产生无用字段 |

### 7.3 改进建议（P2）

| 编号 | 问题 | 影响 |
|------|------|------|
| P2-1 | 命名风格不统一（大写/驼峰混用） | 降低文档可读性 |
| P2-2 | 缺少字段示例值 | 接入方不清楚数据格式 |
| P2-3 | 缺少索引建议的说明 | 接入方可能遗漏性能优化 |

---

## 8. 改进建议

### 8.1 文档结构优化

建议将文档重构为以下结构：

```
1. 概述
   1.1 文档用途说明（明确这是接入规范，非内部数据字典）
   1.2 通用约定（字符编码、日期格式、命名规范）
   1.3 通用标准字段定义（SYXH、CREATE_TIME等）

2. 核心字段说明
   2.1 关键标识字段（SYXH、BLH、PAT_ID的关系说明）
   2.2 字段关联关系图（ER图或关联矩阵）

3. 数据表结构（每表包含）
   3.x.1 表基本信息（表名、用途、数据来源）
   3.x.2 字段详细说明（完整属性表）
   3.x.3 建表SQL
   3.x.4 索引建议
   3.x.5 示例数据
   3.x.6 关联关系

4. 内部业务实体（新增）
   4.1 AI预测编码表
   4.2 预测日志表
   4.3 编码对比结果表

5. 字段映射对照（医院字段 → 平台标准字段）
```

### 8.2 字段属性模板

建议每个字段使用以下完整属性表：

```markdown
| 属性 | 值 |
|------|-----|
| 字段名（中文） | 首页序号 |
| 字段名（英文） | SYXH |
| Java属性名 | syxh |
| 数据类型 | VARCHAR |
| 长度限制 | 50 |
| 是否主键 | 是 |
| 是否必填 | 是 |
| 是否唯一 | 是 |
| 默认值 | 无 |
| 格式要求 | 数字字符串 |
| 枚举范围 | 无 |
| 业务规则 | 全平台唯一，患者当次就诊标识 |
| 关联表 | 所有数据表 |
| 索引建议 | PRIMARY KEY |
| 示例值 | "202401150001" |
| 字段分类 | 通用标准字段 |
```

### 8.3 需要补充的实体

| 实体 | 优先级 | 说明 |
|------|--------|------|
| MedicalRecordPrediction | P0 | AI预测编码结果，核心业务表 |
| PredictionLog | P0 | 大模型调用日志，用于问题排查 |
| EmrPredictionLog | P0 | 电子病历预测日志 |
| AiCoding | P1 | AI编码查询结果视图 |
| ClinicalCoding | P1 | 临床编码查询结果视图 |
| CodingCompareResult | P1 | 编码对比结果 |
| TripleCodingCompareResult | P1 | 三方编码对比结果 |

---

## 9. 评估总结

### 9.1 文档优点

- ✅ 覆盖了10类核心医疗数据实体
- ✅ 提供了SQL Server和MySQL双版本的建表SQL
- ✅ 包含示例数据，便于理解
- ✅ 对SYXH核心关联字段有明确说明
- ✅ 结构清晰，按数据类型分章节

### 9.2 文档不足

- ❌ 遗漏了约55%的实体类（AI预测、编码对比等）
- ❌ 字段属性不完整（缺少默认值、枚举范围、业务规则等）
- ❌ 与实际代码存在多处不一致（字段缺失、命名差异）
- ❌ 表间关联关系说明严重不足
- ❌ 完全没有区分通用字段与业务特定字段
- ❌ 缺少字段分类标识和索引建议

### 9.3 综合评分

| 评估维度 | 得分 | 权重 | 加权得分 |
|---------|------|------|---------|
| 数据实体覆盖度 | 80% | 25% | 20.0 |
| 字段属性完整性 | 65% | 25% | 16.25 |
| 与实际代码一致性 | 60% | 20% | 12.0 |
| 字段关联关系说明 | 40% | 15% | 6.0 |
| 通用/业务字段区分 | 20% | 15% | 3.0 |
| **综合得分** | | | **57.25%** |

> **结论**：该文档作为医院接入规范基本可用，但作为标准化字段文档，完整性和准确性均不足，**综合得分57.25%，建议进行系统性修订后再作为团队参考文档使用**。