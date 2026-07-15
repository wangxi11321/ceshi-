# DatabaseDataProvider 配置指南

## 📋 概述

由于每个医院的数据库表结构都不同（表名、字段名、查询条件等），`DatabaseDataProvider` 提供了**三种灵活的配置方式**来适配不同医院的数据源。

---

## 🎯 配置优先级

```
SQL模板（最高） > 表名映射 + 默认SQL > 纯默认配置
```

---

## 📝 配置方式一：SQL模板（推荐 ⭐⭐⭐⭐⭐）

**适用场景**：医院可以提供完整的SQL查询语句，最灵活、最可靠。

### 配置示例

```java
Map<String, Object> config = new HashMap<>();

// 基础连接配置
config.put("driverClassName", "com.mysql.cj.jdbc.Driver");
config.put("jdbcUrl", "jdbc:mysql://hospital-a-db:3306/his_db");
config.put("username", "readonly_user");
config.put("password", "secure_password");

// SQL查询模板（9类医疗数据）
Map<String, String> sqlTemplates = new HashMap<>();

// 1. 患者基本信息
sqlTemplates.put("patients", 
    "SELECT patient_id as SYXH, name, gender, age, id_card, phone, address " +
    "FROM t_patient_info WHERE patient_id = ?");

// 2. 诊断信息
sqlTemplates.put("diagnosis", 
    "SELECT diag_id, patient_id as SYXH, diag_code, diag_name, diag_type, " +
    "diag_date, doctor_name " +
    "FROM t_diagnosis_record WHERE patient_id = ? ORDER BY diag_date DESC");

// 3. 手术操作
sqlTemplates.put("procedures", 
    "SELECT proc_id, patient_id as SYXH, proc_code, proc_name, proc_date, " +
    "surgeon_name, anesthesia_type " +
    "FROM t_surgery_record WHERE patient_id = ? ORDER BY proc_date DESC");

// 4. 电子病历
sqlTemplates.put("emr_record", 
    "SELECT emr_id, patient_id as SYXH, record_type, content, create_time, " +
    "doctor_name " +
    "FROM t_emr_document WHERE patient_id = ?");

// 5. 医嘱信息
sqlTemplates.put("medical_orders", 
    "SELECT order_id, pat_id as SYXH, order_type, order_content, " +
    "order_time, doctor_name, status " +
    "FROM t_medical_order WHERE pat_id = ? ORDER BY order_time DESC");

// 6. 检查报告（RIS）
sqlTemplates.put("ris_results", 
    "SELECT report_id, pat_id as SYXH, exam_type, exam_item, result_desc, " +
    "report_time, radiologist " +
    "FROM t_ris_report WHERE pat_id = ? ORDER BY report_time DESC");

// 7. 检验结果
sqlTemplates.put("exam_result", 
    "SELECT exam_id, syxh as SYXH, test_item, test_value, unit, ref_range, " +
    "approve_date, lab_name " +
    "FROM t_lab_result WHERE syxh = ? ORDER BY approve_date DESC");

// 8. 病理报告
sqlTemplates.put("pathology_report", 
    "SELECT path_id, pat_id as SYXH, specimen_type, path_result, " +
    "report_time, pathologist " +
    "FROM t_pathology_report WHERE pat_id = ? ORDER BY report_time DESC");

// 9. 心电图结果
sqlTemplates.put("ecg_result", 
    "SELECT ecg_id, syxh as SYXH, ecg_findings, ecg_diagnosis, " +
    "apply_date, doctor_name " +
    "FROM t_ecg_report WHERE syxh = ? ORDER BY apply_date DESC");

config.put("sqlTemplates", sqlTemplates);

// 配置数据提供者
dataProvider.configure(config);
```

### 优点
- ✅ **完全灵活**：可以编写任意复杂的SQL（JOIN、子查询、聚合等）
- ✅ **字段别名**：直接在SQL中使用 `AS` 将医院字段映射为标准字段
- ✅ **性能优化**：可以添加索引提示、优化查询计划
- ✅ **过滤条件**：可以添加额外的WHERE条件（如时间范围、状态等）

---

## 📝 配置方式二：表名映射（简单场景 ⭐⭐⭐）

**适用场景**：医院表结构与默认SQL格式兼容，只需要修改表名。

### 配置示例

```java
Map<String, Object> config = new HashMap<>();

// 基础连接配置
config.put("driverClassName", "com.oracle.jdbc.OracleDriver");
config.put("jdbcUrl", "jdbc:oracle:thin:@hospital-b-db:1521:orcl");
config.put("username", "his_readonly");
config.put("password", "oracle_password");

// 表名映射
Map<String, String> tableMappings = new HashMap<>();
tableMappings.put("patients", "HIS_PATIENT_BASE");
tableMappings.put("diagnosis", "HIS_DIAGNOSIS_INFO");
tableMappings.put("procedures", "HIS_SURGERY_LOG");
tableMappings.put("emr_record", "HIS_EMR_DOCS");
tableMappings.put("medical_orders", "HIS_ORDERS");
tableMappings.put("ris_results", "HIS_RIS_REPORTS");
tableMappings.put("exam_result", "HIS_LAB_RESULTS");
tableMappings.put("pathology_report", "HIS_PATHOLOGY");
tableMappings.put("ecg_result", "HIS_ECG_DATA");

config.put("tableMappings", tableMappings);

// 配置数据提供者
dataProvider.configure(config);
```

### 使用的默认SQL格式

```sql
-- 患者信息
SELECT * FROM {table} WHERE SYXH = ?

-- 诊断信息
SELECT * FROM {table} WHERE SYXH = ? ORDER BY ORD

-- 手术操作
SELECT * FROM {table} WHERE SYXH = ? ORDER BY DATE

-- 其他类似...
```

### 优点
- ✅ **配置简单**：只需提供表名
- ✅ **快速接入**：适合表结构标准的医院

### 缺点
- ❌ **灵活性低**：只能使用固定的SQL格式
- ❌ **字段依赖**：要求医院表必须有SYXH等标准字段名

---

## 📝 配置方式三：表名 + 字段映射（中等复杂度 ⭐⭐⭐⭐）

**适用场景**：医院表名和字段名都与标准不一致，需要两层映射。

### 配置示例

```java
Map<String, Object> config = new HashMap<>();

// 基础连接配置
config.put("driverClassName", "com.microsoft.sqlserver.jdbc.SQLServerDriver");
config.put("jdbcUrl", "jdbc:sqlserver://hospital-c-db:1433;databaseName=HIS");
config.put("username", "sa");
config.put("password", "mssql_password");

// 表名映射
Map<String, String> tableMappings = new HashMap<>();
tableMappings.put("patients", "PatientMaster");
tableMappings.put("diagnosis", "DiagnosisDetail");
// ... 其他表名映射

config.put("tableMappings", tableMappings);

// 字段映射（将医院原始字段映射为标准字段）
Map<String, Map<String, String>> fieldMappings = new HashMap<>();

// 患者信息字段映射
Map<String, String> patientFieldMapping = new HashMap<>();
patientFieldMapping.put("PatientID", "syxh");           // 患者ID
patientFieldMapping.put("PatientName", "name");         // 姓名
patientFieldMapping.put("Sex", "gender");               // 性别
patientFieldMapping.put("Age", "age");                  // 年龄
patientFieldMapping.put("IDCardNo", "id_card");         // 身份证
patientFieldMapping.put("PhoneNo", "phone");            // 电话
patientFieldMapping.put("HomeAddress", "address");      // 地址
fieldMappings.put("patients", patientFieldMapping);

// 诊断信息字段映射
Map<String, String> diagnosisFieldMapping = new HashMap<>();
diagnosisFieldMapping.put("DiagCode", "diag_code");     // 诊断编码
diagnosisFieldMapping.put("DiagName", "diag_name");     // 诊断名称
diagnosisFieldMapping.put("DiagType", "diag_type");     // 诊断类型
diagnosisFieldMapping.put("DiagDate", "diag_date");     // 诊断日期
diagnosisFieldMapping.put("DoctorName", "doctor_name"); // 医生姓名
fieldMappings.put("diagnosis", diagnosisFieldMapping);

// ... 其他数据类型字段映射

config.put("fieldMappings", fieldMappings);

// 配置数据提供者
dataProvider.configure(config);
```

### 优点
- ✅ **平衡灵活性和复杂度**：比SQL模板简单，比纯表名映射灵活
- ✅ **标准化输出**：自动将医院字段转换为标准字段名

### 缺点
- ❌ **配置较多**：需要维护字段映射表
- ❌ **不支持复杂查询**：无法处理JOIN、子查询等

---

## 🔧 完整配置流程

### 步骤1：了解医院数据库结构

与医院IT部门沟通，获取以下信息：
- 数据库类型（MySQL/Oracle/SQL Server等）
- 连接地址、端口、数据库名
- 只读账号和密码
- 相关表的表名和字段名
- 患者ID字段名（关键！）

### 步骤2：选择配置方式

根据医院情况选择：
- **推荐**：让医院DBA提供9个SQL查询模板
- **备选**：如果医院表结构标准，使用表名映射
- **折中**：如果需要字段标准化，使用表名+字段映射

### 步骤3：测试连接

```java
IDataProvider provider = new DatabaseDataProvider();
provider.configure(config);

boolean connected = provider.testConnection();
if (connected) {
    log.info("数据库连接成功！");
} else {
    log.error("数据库连接失败，请检查配置");
}
```

### 步骤4：测试数据查询

```java
// 测试获取单个患者数据
MedicalRecordDataContainer data = provider.getPatientData("12345");

log.info("患者姓名: {}", data.getPatientInfo().get("name"));
log.info("诊断数量: {}", data.getDiagnoses().size());
log.info("手术数量: {}", data.getProcedures().size());
```

### 步骤5：注册到DataProviderManager

```java
@DataProviderManager manager = ...;
manager.registerProvider(provider);
```

---

## 📊 配置对比表

| 特性 | SQL模板 | 表名映射 | 表名+字段映射 |
|-----|---------|---------|-------------|
| **灵活性** | ⭐⭐⭐⭐⭐ | ⭐⭐ | ⭐⭐⭐ |
| **配置复杂度** | 高 | 低 | 中 |
| **适应性** | 任何表结构 | 标准表结构 | 非标准字段名 |
| **维护成本** | 中 | 低 | 高 |
| **推荐程度** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐⭐ |

---

## 💡 最佳实践

### 1. 优先使用SQL模板

```java
// ✅ 推荐：SQL模板，字段别名直接标准化
sqlTemplates.put("patients", 
    "SELECT pid AS syxh, pname AS name, psex AS gender FROM patient_table WHERE pid = ?");

// ❌ 不推荐：依赖字段映射，增加配置复杂度
tableMappings.put("patients", "patient_table");
fieldMappings.put("patients", Map.of("pid", "syxh", "pname", "name", ...));
```

### 2. 使用只读账号

```sql
-- 创建只读用户
CREATE USER 'readonly'@'%' IDENTIFIED BY 'secure_password';
GRANT SELECT ON his_db.* TO 'readonly'@'%';
FLUSH PRIVILEGES;
```

### 3. 添加查询超时

```java
// 在SQL模板中添加超时提示
sqlTemplates.put("patients", 
    "/*+ MAX_EXECUTION_TIME(5000) */ SELECT * FROM patients WHERE syxh = ?");
```

### 4. 记录配置版本

```java
config.put("configVersion", "v1.0");
config.put("hospitalCode", "HOSPITAL_A");
config.put("lastUpdated", "2024-01-20");
```

### 5. 测试边界情况

- 患者不存在的情况
- 某类数据为空的情况（如无手术记录）
- 大数据量查询的性能
- 并发查询的稳定性

---

## 🚨 常见问题

### Q1: 医院有多个患者ID字段怎么办？

**答**：在SQL模板中明确指定使用哪个字段：

```sql
SELECT * FROM patients WHERE visit_id = ?  -- 使用就诊ID
-- 或
SELECT * FROM patients WHERE patient_no = ?  -- 使用病案号
```

### Q2: 医院表中有软删除标记怎么办？

**答**：在SQL模板中添加过滤条件：

```sql
SELECT * FROM patients WHERE syxh = ? AND is_deleted = 0
```

### Q3: 需要关联多张表怎么办？

**答**：SQL模板支持任意复杂查询：

```sql
SELECT p.*, d.diag_name, s.proc_name 
FROM patients p
LEFT JOIN diagnosis d ON p.syxh = d.syxh
LEFT JOIN surgeries s ON p.syxh = s.syxh
WHERE p.syxh = ?
```

### Q4: 字段映射后原始字段还会保留吗？

**答**：不会。字段映射会替换原始字段名。如果需要保留，可以在SQL模板中使用别名：

```sql
SELECT original_field AS standard_field, original_field FROM table WHERE ...
```

---

## 📞 技术支持

如有配置问题，请联系平台技术团队：
- 邮箱：platform-support@medical-record.com
- 文档：[OPEN_PLATFORM_COMPLETE_GUIDE.md](./OPEN_PLATFORM_COMPLETE_GUIDE.md)
- 示例代码：`src/test/java/com/medical/record/platform/provider/DatabaseDataProviderTest.java`

---

**最后更新**: 2024-01-20  
**版本**: v1.0
