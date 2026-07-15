# H2本地开发环境配置指南

## 📋 问题背景

H2数据库不支持schema名称中包含点号(如 `CISDB.dbo`),会报错:`Schema "CISDB" not found`

但生产环境的SQL Server使用 `CISDB.dbo.` 这样的schema前缀,直接修改XML会影响线上部署。

---

## ✅ 最佳解决方案:MyBatis databaseId机制

### 方案原理

MyBatis官方支持的多数据库方案,通过`databaseId`属性,在同一个XML中编写不同数据库的SQL版本,运行时根据配置自动选择。

**核心优势:**
- ✅ 生产代码无需改动
- ✅ 本地开发独立SQL
- ✅ 自动切换,零配置
- ✅ 官方标准方案

---

## 🚀 实施步骤

### 步骤1:配置databaseId

已在以下文件中配置:

**application.yml** (主配置):
```yaml
mybatis-plus:
  configuration:
    database-id: ${mybatis.database-id:sqlserver}  # 默认sqlserver
```

**application-local.yml** (本地环境):
```yaml
mybatis:
  database-id: h2  # 本地使用H2
```

**其他环境** (dev/test/prod):
```yaml
# 不需要配置,使用默认值 sqlserver
```

### 步骤2:编写双版本SQL

在Mapper XML中,为每个查询编写两个版本:

```xml
<!-- SQL Server版本 (生产/测试/开发) -->
<select id="selectPatients" resultMap="PatientResultMap" databaseId="sqlserver">
    SELECT * FROM CISDB.dbo.CPOE_BRSYK sy(nolock)
    INNER JOIN CISDB.dbo.EMR_SYS_KSBMK ks(nolock) ON sy.RYKSDM = ks.ID
</select>

<!-- H2版本 (本地开发) -->
<select id="selectPatients" resultMap="PatientResultMap" databaseId="h2">
    SELECT * FROM CISDB_dbo.CPOE_BRSYK sy
    INNER JOIN CISDB_dbo.EMR_SYS_KSBMK ks ON sy.RYKSDM = ks.ID
</select>
```

### 步骤3:H2数据库初始化

SQL初始化脚本已修改为使用下划线schema:
- `CISDB.dbo` → `CISDB_dbo`
- `u_medcardV10.dbo` → `u_medcardV10_dbo`
- `MIIS6.0.dbo` → `MIIS6_0_dbo`

文件位置: `src/main/resources/sql/init_database_h2.sql`

---

## 📝 Mapper改造示例

### PatientMapper.xml 改造

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.medical.record.mapper.PatientMapper">

    <resultMap id="PatientResultMap" type="com.medical.record.entity.Patients">
        <id column="SYXH" property="syxh" />
        <result column="BLH" property="blh" />
        <!-- 其他字段映射 -->
    </resultMap>

    <!-- ============ 查询1: 根据ID列表查询 ============ -->
    
    <!-- SQL Server版本 -->
    <select id="selectPatientsByPatIdList" resultMap="PatientResultMap" databaseId="sqlserver">
        SELECT DISTINCT
            sy.SYXH, sy.BLH, sy.HZXM, sy.SEX, sy.BIRTH, sy.XSNL, ks.NAME AS ryksmc,
            sy.KSMC AS cyksmc, sy.BQDM, sy.RYRQ, sy.CYRQ
        FROM CISDB.dbo.CPOE_BRSYK sy(nolock)
        INNER JOIN CISDB.dbo.EMR_SYS_KSBMK ks(nolock) ON sy.RYKSDM = ks.ID
        WHERE sy.SYXH IN
        <foreach collection="patIdList" item="patId" open="(" separator="," close=")">
            #{patId}
        </foreach>
    </select>

    <!-- H2版本 -->
    <select id="selectPatientsByPatIdList" resultMap="PatientResultMap" databaseId="h2">
        SELECT DISTINCT
            sy.SYXH, sy.BLH, sy.HZXM, sy.SEX, sy.BIRTH, sy.XSNL, ks.NAME AS ryksmc,
            sy.KSMC AS cyksmc, sy.BQDM, sy.RYRQ, sy.CYRQ
        FROM CISDB_dbo.CPOE_BRSYK sy
        INNER JOIN CISDB_dbo.EMR_SYS_KSBMK ks ON sy.RYKSDM = ks.ID
        WHERE sy.SYXH IN
        <foreach collection="patIdList" item="patId" open="(" separator="," close=")">
            #{patId}
        </foreach>
    </select>

    <!-- ============ 查询2: 查询所有患者 ============ -->
    
    <!-- SQL Server版本 -->
    <select id="selectAllPatients" resultMap="PatientResultMap" databaseId="sqlserver">
        SELECT DISTINCT
            sy.SYXH, sy.BLH, sy.HZXM, sy.SEX, sy.BIRTH, sy.XSNL, ks.NAME AS ryksmc,
            sy.KSMC AS cyksmc, sy.BQDM, sy.RYRQ, sy.CYRQ
        FROM CISDB.dbo.CPOE_BRSYK sy(nolock)
        INNER JOIN CISDB.dbo.EMR_SYS_KSBMK ks(nolock) ON sy.RYKSDM = ks.ID
        ORDER BY sy.RYRQ DESC
    </select>

    <!-- H2版本 (去掉nolock提示) -->
    <select id="selectAllPatients" resultMap="PatientResultMap" databaseId="h2">
        SELECT DISTINCT
            sy.SYXH, sy.BLH, sy.HZXM, sy.SEX, sy.BIRTH, sy.XSNL, ks.NAME AS ryksmc,
            sy.KSMC AS cyksmc, sy.BQDM, sy.RYRQ, sy.CYRQ
        FROM CISDB_dbo.CPOE_BRSYK sy
        INNER JOIN CISDB_dbo.EMR_SYS_KSBMK ks ON sy.RYKSDM = ks.ID
        ORDER BY sy.RYRQ DESC
    </select>

    <!-- 其他查询同理... -->

</mapper>
```

---

## 🔄 两种数据库的主要差异

| 差异点 | SQL Server | H2 |
|-------|-----------|-----|
| **Schema名称** | `CISDB.dbo` | `CISDB_dbo` |
| **NOLOCK提示** | `table(nolock)` ✅ | 不支持 ❌ |
| **日期函数** | `GETDATE()` | `CURRENT_TIMESTAMP` |
| **日期格式化** | `CONVERT(VARCHAR, date, 112)` | `FORMATDATETIME(date, 'yyyyMMdd')` |
| **日期计算** | `DATEADD(MONTH, -6, GETDATE())` | `DATEADD('MONTH', -6, CURRENT_TIMESTAMP)` |
| **分页** | `OFFSET ... FETCH NEXT` | `LIMIT ... OFFSET` 或相同 |
| **字符串拼接** | `+` 或 `CONCAT()` | `||` 或 `CONCAT()` |

---

## 📂 Mapper文件改造清单 ✅ 已全部完成

### ✅ 1. PatientMapper.xml (已完成)
- ✅ `selectPatientsByPatIdList` - SQL Server + H2双版本
- ✅ `selectAllPatients` - SQL Server + H2双版本  
- ✅ `selectPatientsByParams` - SQL Server + H2双版本 (含日期函数和分页适配)
- ✅ `countPatientsByParams` - SQL Server + H2双版本 (含日期函数适配)

### ✅ 2. EmrRecordMapper.xml (已完成)
- ✅ `selectEmrRecordsByPatIdList` - SQL Server + H2双版本
- ✅ `selectTransferAndInvasiveRecordsByPatIdList` - SQL Server + H2双版本
- 涉及schema: `CISDB.dbo`, `CISDB_DATA.dbo`

### ✅ 3. RisReportMapper.xml (已完成)
- ✅ `selectRisReportsByPatIdList` - SQL Server + H2双版本
- 涉及schema: `MIIS6.0.dbo`, `RMIIS50.dbo`
- 注意: 同时修复了原SQL中硬编码的患者ID '1642262',改为动态参数

### ✅ 4. PathologyReportMapper.xml (已完成)
- ✅ `selectPathologyReportsByPatIdList` - SQL Server + H2双版本
- 涉及schema: `dbo` (无变化,仅去除nolock)

---

## 🛠️ 快速改造脚本

如果你想一次性改造所有Mapper,可以运行以下命令:

```bash
# 备份原文件
cp src/main/resources/mapper/PatientMapper.xml src/main/resources/mapper/PatientMapper.xml.bak

# 查找所有需要修改的文件
grep -r "CISDB\.dbo\|MIIS6\.0\.dbo\|RMIIS50\.dbo\|CISDB_DATA\.dbo" \
  src/main/resources/mapper/*.xml
```

---

## 🧪 测试验证

### 1. 启动本地H2环境
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

### 2. 访问H2控制台
- URL: http://localhost:9210/h2-console
- JDBC URL: `jdbc:h2:mem:mainDb`
- 用户名: `sa`
- 密码: `sa`

### 3. 验证SQL执行
```sql
-- 查看schema
SELECT * FROM INFORMATION_SCHEMA.SCHEMATA;

-- 查看表
SELECT * FROM CISDB_dbo.CPOE_BRSYK;
```

### 4. 测试API
```bash
curl http://localhost:9210/api/patients
```

---

## ⚠️ 注意事项

### 1. databaseId优先级
- 如果只写一个不带databaseId的SQL,所有数据库都会使用它
- 如果同时写了带和不带databaseId的SQL,优先匹配databaseId
- **建议**: 要么都带databaseId,要么都不带

### 2. nolock提示
- SQL Server的`(nolock)`在H2中会报错
- H2版本必须去掉所有`(nolock)`提示

### 3. 函数兼容性
- 日期函数、字符串函数等需要分别编写
- 可以参考H2官方文档的兼容模式说明

### 4. 性能差异
- H2是内存数据库,性能很好
- 但某些SQL Server优化技巧在H2中无效
- 本地开发主要验证逻辑,不追求性能一致

---

## 📚 参考资料

- [MyBatis databaseId官方文档](https://mybatis.org/mybatis-3/dynamic-sql.html)
- [H2数据库兼容模式](http://www.h2database.com/html/features.html#compatibility)
- [H2 SQL语法](http://www.h2database.com/html/grammar.html)

---

## 🎯 总结

使用MyBatis的databaseId机制,你可以:
1. ✅ 保持生产代码不变
2. ✅ 本地开发使用H2独立SQL
3. ✅ 启动时自动切换,无需手动干预
4. ✅ 维护成本最低

**推荐改造顺序**:
1. PatientMapper.xml (最常用)
2. EmrRecordMapper.xml
3. RisReportMapper.xml
4. PathologyReportMapper.xml
5. 其他按需改造
