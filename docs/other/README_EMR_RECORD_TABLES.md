# 严格按照SQL语句创建的EMR记录表结构

## 概述

本文档提供了严格按照您提供的EmrRecordMapper.xml中的SQL语句创建的表结构，确保字段完全匹配，不多不少。

## SQL语句分析

您提供的SQL语句：
```sql
SELECT 
    sy.SYXH, 
    sy.HZXM, 
    MBKMC, 
    b.WJJGMC, 
    b.WBNR 
FROM CPOE_BRSYK sy(nolock)
INNER JOIN EMR_CPOE_BLJLK a(nolock) ON sy.EMRXH = a.EMRXH
INNER JOIN CISDB_DATA.dbo.EMR_CPOE_BLWJJGNRK b(nolock) ON a.EMRXH = b.EMRXH AND a.XH = b.BLXH
WHERE (MBKMC LIKE '%入院记录%' OR MBKMC LIKE '%出院记录%' OR MBKMC LIKE '%手术记录%' OR MBKMC LIKE '%死亡记录%')
AND sy.SYXH IN 
<foreach collection="patidList" item="patid" open="(" separator="," close=")"> 
    #{patid} 
</foreach>
```

## 表结构说明

### 1. CPOE_BRSYK表（患者基本信息表）

| 字段名 | 类型 | 说明 | 来源 |
|--------|------|------|------|
| SYXH | NVARCHAR(50) | 患者流水号（主键） | SQL语句select字段和where条件 |
| HZXM | NVARCHAR(100) | 患者姓名 | SQL语句select字段 |
| EMRXH | NVARCHAR(50) | 电子病历序号 | SQL语句join条件 |

### 2. EMR_CPOE_BLJLK表（病历记录链接表）

| 字段名 | 类型 | 说明 | 来源 |
|--------|------|------|------|
| EMRXH | NVARCHAR(50) | 电子病历序号（外键） | SQL语句join条件 |
| XH | NVARCHAR(50) | 序号（外键） | SQL语句join条件 |
| MBKMC | NVARCHAR(200) | 病历模板名称 | SQL语句select字段和where条件 |

### 3. EMR_CPOE_BLWJJGNRK表（病历文件结构内容表）

| 字段名 | 类型 | 说明 | 来源 |
|--------|------|------|------|
| EMRXH | NVARCHAR(50) | 电子病历序号（外键） | SQL语句join条件 |
| BLXH | NVARCHAR(50) | 病历序号（外键） | SQL语句join条件 |
| WJJGMC | NVARCHAR(200) | 文件结构名称 | SQL语句select字段 |
| WBNR | NVARCHAR(MAX) | 文本内容 | SQL语句select字段 |

## 表关系说明

1. **CPOE_BRSYK → EMR_CPOE_BLJLK**
   - 关联字段：CPOE_BRSYK.EMRXH = EMR_CPOE_BLJLK.EMRXH
   - 关系类型：一对多（一个患者可以有多个病历记录）

2. **EMR_CPOE_BLJLK → EMR_CPOE_BLWJJGNRK**
   - 关联字段：EMR_CPOE_BLJLK.EMRXH = EMR_CPOE_BLWJJGNRK.EMRXH AND EMR_CPOE_BLJLK.XH = EMR_CPOE_BLWJJGNRK.BLXH
   - 关系类型：一对一（一个病历记录对应一个文件内容）

## 数据库说明

1. **CPOE_BRSYK** 和 **EMR_CPOE_BLJLK** 表位于 **emrDb** 数据库中
2. **EMR_CPOE_BLWJJGNRK** 表位于 **CISDB_DATA** 数据库中
3. 由于跨数据库，无法在EMR_CPOE_BLJLK和EMR_CPOE_BLWJJGNRK之间创建物理外键约束

## 文件说明

### 1. emr_record_tables_creation.sql
- **完整版本**，包含5条患者数据和对应的病历记录
- 包含完整的外键约束（同数据库内）
- 包含数据验证和查询测试
- 自动创建CISDB_DATA数据库

### 2. emr_record_minimal_test_data.sql
- **简化版本**，仅包含3条患者数据和对应的病历记录
- 适合快速测试和验证
- 最小化数据量，便于调试

## 关键特性

### 外键关系
- CPOE_BRSYK.EMRXH → EMR_CPOE_BLJLK.EMRXH（同数据库内，可创建物理外键）
- EMR_CPOE_BLJLK → EMR_CPOE_BLWJJGNRK（跨数据库，无法创建物理外键，需应用层保证）

### 查询兼容性
表结构完全匹配SQL语句中的字段，确保以下查询能够正常执行：

```sql
-- 原始查询语句可以直接执行
SELECT DISTINCT
    sy.SYXH, 
    sy.HZXM, 
    a.MBKMC, 
    b.WJJGMC, 
    b.WBNR 
FROM CPOE_BRSYK sy (NOLOCK)
INNER JOIN EMR_CPOE_BLJLK a (NOLOCK) ON sy.EMRXH = a.EMRXH
INNER JOIN CISDB_DATA.dbo.EMR_CPOE_BLWJJGNRK b (NOLOCK) ON a.EMRXH = b.EMRXH AND a.XH = b.BLXH
WHERE (a.MBKMC LIKE '%入院记录%' OR a.MBKMC LIKE '%出院记录%' OR a.MBKMC LIKE '%手术记录%' OR a.MBKMC LIKE '%死亡记录%')
AND sy.SYXH IN ('PAT001', 'PAT002', 'PAT003')
```

## 使用说明

### 执行顺序
1. 首先执行表创建脚本（会自动创建CISDB_DATA数据库）
2. 然后执行数据插入
3. 最后运行查询测试验证

### 数据库要求
- SQL Server 2012及以上版本
- 需要创建多个数据库（emrDb和CISDB_DATA）
- 支持中文字符（NVARCHAR类型）

## 注意事项

1. **字段精确匹配**：只包含SQL语句中出现的字段，没有额外字段
2. **跨数据库查询**：EMR_CPOE_BLWJJGNRK表位于CISDB_DATA数据库中
3. **外键约束**：同数据库内可以创建物理外键，跨数据库无法创建
4. **主键设计**：
   - CPOE_BRSYK：SYXH作为主键
   - EMR_CPOE_BLJLK：复合主键(EMRXH, XH)
   - EMR_CPOE_BLWJJGNRK：复合主键(EMRXH, BLXH)
5. **NOLOCK提示**：测试查询中保留了NOLOCK提示，与原始SQL一致

## 验证测试

每个脚本都包含了验证查询，执行后会显示：
- 各表的数据量
- 原始SQL语句的测试结果

这样可以确保表结构创建正确，数据插入成功，查询能够正常执行。

## 与原有表的关系

如果您的系统中已经存在CPOE_BRSYK表，可能需要根据实际情况调整：
1. 可以将EMRXH字段添加到现有表中
2. 或者创建视图映射现有字段到新结构
3. 确保数据一致性和完整性