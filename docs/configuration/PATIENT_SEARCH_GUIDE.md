# 患者多条件搜索使用指南

## 概述

患者多条件搜索支持从 JSON 文件和数据库两种数据源查询患者信息，返回符合条件患者列表。

支持以下参数：
- `syxh` - 首页序号（精确匹配）
- `blh` - 病案号（精确匹配）
- `name` - 姓名（模糊匹配）
- `dischargeDate` - 出院时间（精确匹配，格式：YYYY-MM-DD）

## 使用方式

### 1. 通过 Service 层调用

```java
@Autowired
private IPatientService patientService;

// 搜索示例1：根据首页序号查询
Map<String, String> params1 = new HashMap<>();
params1.put("syxh", "123456");
List<CaseCoding> patients1 = patientService.searchPatientsByParams(params1);

// 搜索示例2：根据病案号查询
Map<String, String> params2 = new HashMap<>();
params2.put("blh", "BLH2024001");
List<CaseCoding> patients2 = patientService.searchPatientsByParams(params2);

// 搜索示例3：根据姓名模糊查询
Map<String, String> params3 = new HashMap<>();
params3.put("name", "张三");
List<CaseCoding> patients3 = patientService.searchPatientsByParams(params3);

// 搜索示例4：根据出院时间查询
Map<String, String> params4 = new HashMap<>();
params4.put("dischargeDate", "2024-02-15");
List<CaseCoding> patients4 = patientService.searchPatientsByParams(params4);

// 搜索示例5：多条件组合查询
Map<String, String> params5 = new HashMap<>();
params5.put("name", "张三");
params5.put("dischargeDate", "2024-02-15");
List<CaseCoding> patients5 = patientService.searchPatientsByParams(params5);

// 处理结果
for (CaseCoding patient : patients1) {
    System.out.println("患者ID: " + patient.getPatId());
    System.out.println("病案号: " + patient.getBlh());
}
```

### 2. 通过 Controller 层调用

```java
@RestController
@RequestMapping("/api/patients")
public class PatientController {

    @Autowired
    private IPatientService patientService;

    /**
     * 多条件搜索患者
     */
    @GetMapping("/search")
    public ResponseEntity<List<CaseCoding>> searchPatients(
            @RequestParam(required = false) String syxh,
            @RequestParam(required = false) String blh,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String dischargeDate) {

        Map<String, String> params = new HashMap<>();
        if (syxh != null) params.put("syxh", syxh);
        if (blh != null) params.put("blh", blh);
        if (name != null) params.put("name", name);
        if (dischargeDate != null) params.put("dischargeDate", dischargeDate);

        List<CaseCoding> results = patientService.searchPatientsByParams(params);
        return ResponseEntity.ok(results);
    }
}
```

## 参数说明

### syxh（首页序号）
- **类型**：String
- **匹配方式**：精确匹配
- **必填**：否
- **示例**：`"123456"`

### blh（病案号）
- **类型**：String
- **匹配方式**：精确匹配
- **必填**：否
- **示例**：`"BLH2024001"`

### name（姓名）
- **类型**：String
- **匹配方式**：模糊匹配（LIKE '%name%'）
- **必填**：否
- **示例**：`"张三"`

### dischargeDate（出院时间）
- **类型**：String
- **匹配方式**：精确匹配
- **格式**：YYYY-MM-DD
- **必填**：否
- **示例**：`"2024-02-15"`

## 查询逻辑

### 1. 参数验证
- 至少需要提供一个有效的查询条件
- 参数值不能为空或空白字符
- 只支持预定义的参数名称

### 2. 查询策略
- **单条件查询**：根据提供的条件查询患者
- **多条件查询**：所有条件之间是 AND 关系
- **模糊查询**：姓名参数支持模糊匹配
- **返回策略**：
  - 返回所有符合条件的患者列表
  - 如果没有找到匹配记录，返回空列表
  - 数据源策略差异：
    - JSON 数据源：遍历所有记录进行匹配
    - 数据库数据源：使用 SQL 查询，按出院时间倒序排列

### 3. 数据源差异

#### JSON 数据源
```java
// JsonPatientDataSourceStrategy
- 遍历所有 JSON 记录
- 逐条匹配搜索条件
- 返回所有匹配的记录
- 性能：适合小数据量
```

#### 数据库数据源
```java
// DatabasePatientDataSourceStrategy
- 使用 SQL 查询
- 支持索引优化
- 按出院时间倒序排列
- 使用 nolock 提示避免锁等待
- 性能：适合大数据量
```

### 4. 性能优化
- **数据库**：
  - 查询结果按出院时间倒序排列
  - 使用 SQL Server 的 `nolock` 提示，避免锁等待
  - 支持组合索引优化查询性能
- **JSON**：
  - 适合开发和测试环境
  - 建议数据量不超过 10000 条

## SQL 查询示例（数据库数据源）

### 根据 syxh 查询
```sql
SELECT DISTINCT
    sy.SYXH, sy.BLH, sy.HZXM, sy.SEX, sy.BIRTH, sy.XSNL,
    ks.NAME AS ryksmc, sy.KSMC AS cyksmc, sy.BQDM, sy.RYRQ, sy.CYRQ
FROM CISDB.dbo.CPOE_BRSYK sy(nolock)
INNER JOIN CISDB.dbo.EMR_SYS_KSBMK ks(nolock) ON sy.RYKSDM = ks.ID
WHERE sy.SYXH = '123456'
ORDER BY sy.CYRQ DESC
```

### 根据 blh 查询
```sql
SELECT DISTINCT
    sy.SYXH, sy.BLH, sy.HZXM, sy.SEX, sy.BIRTH, sy.XSNL,
    ks.NAME AS ryksmc, sy.KSMC AS cyksmc, sy.BQDM, sy.RYRQ, sy.CYRQ
FROM CISDB.dbo.CPOE_BRSYK sy(nolock)
INNER JOIN CISDB.dbo.EMR_SYS_KSBMK ks(nolock) ON sy.RYKSDM = ks.ID
WHERE sy.BLH = 'BLH2024001'
ORDER BY sy.CYRQ DESC
```

### 根据姓名模糊查询
```sql
SELECT DISTINCT
    sy.SYXH, sy.BLH, sy.HZXM, sy.SEX, sy.BIRTH, sy.XSNL,
    ks.NAME AS ryksmc, sy.KSMC AS cyksmc, sy.BQDM, sy.RYRQ, sy.CYRQ
FROM CISDB.dbo.CPOE_BRSYK sy(nolock)
INNER JOIN CISDB.dbo.EMR_SYS_KSBMK ks(nolock) ON sy.RYKSDM = ks.ID
WHERE sy.HZXM LIKE '%张三%'
ORDER BY sy.CYRQ DESC
```

### 多条件组合查询
```sql
SELECT DISTINCT
    sy.SYXH, sy.BLH, sy.HZXM, sy.SEX, sy.BIRTH, sy.XSNL,
    ks.NAME AS ryksmc, sy.KSMC AS cyksmc, sy.BQDM, sy.RYRQ, sy.CYRQ
FROM CISDB.dbo.CPOE_BRSYK sy(nolock)
INNER JOIN CISDB.dbo.EMR_SYS_KSBMK ks(nolock) ON sy.RYKSDM = ks.ID
WHERE sy.HZXM LIKE '%张三%'
  AND CONVERT(varchar, sy.CYRQ, 23) = '2024-02-15'
ORDER BY sy.CYRQ DESC
```

## 错误处理

### 参数验证失败
```java
// 场景1：参数为空
Map<String, String> params = new HashMap<>();
List<CaseCoding> result = patientService.searchPatientsByParams(params);
// 返回：空列表 []
// 日志："查询参数不能为空" 或 "至少需要提供一个有效的查询条件"

// 场景2：参数值为空
Map<String, String> params = new HashMap<>();
params.put("syxh", "");
List<CaseCoding> result = patientService.searchPatientsByParams(params);
// 返回：空列表 []
// 日志："至少需要提供一个有效的查询条件"

// 场景3：不支持的参数
Map<String, String> params = new HashMap<>();
params.put("invalidParam", "value");
List<CaseCoding> result = patientService.searchPatientsByParams(params);
// 返回：空列表 []
// 日志："不支持的查询参数: invalidParam"
```

### 未找到记录
```java
Map<String, String> params = new HashMap<>();
params.put("syxh", "999999");
List<CaseCoding> result = patientService.searchPatientsByParams(params);
// 返回：空列表 []
// 日志："未找到符合条件的患者记录，参数: {syxh=999999}"
```

### 数据源异常
```java
// JSON 数据未加载（JSON 数据源）
List<CaseCoding> result = patientService.searchPatientsByParams(params);
// 返回：空列表 []
// 日志："JSON数据未加载"

// 数据库连接异常（数据库数据源）
// 抛出：RuntimeException
// 日志："多条件搜索患者时发生异常"
```

## 最佳实践

1. **使用合适的查询条件**
   - 首页序号（syxh）是最精确的查询条件，优先使用
   - 姓名查询可能会返回多条记录，建议配合其他条件使用
   - 病案号（blh）也是精确查询，适合用于唯一性查询

2. **性能考虑**
   - 避免单独使用姓名进行模糊查询（可能返回大量数据）
   - 组合查询时，将精确条件放在前面
   - 考虑为常用查询条件添加索引
   - 大数据量场景优先使用数据库数据源

3. **错误处理**
   - 始终检查返回列表是否为空
   - 记录查询失败的原因
   - 提供友好的错误提示
   - 处理空列表的情况

4. **分页处理**
   - 如果预计返回大量记录，建议实现分页查询
   - 可以结合 `getAllPatientsList()` 方法和过滤逻辑
   - 考虑添加分页参数支持

5. **缓存策略**
   - `PatientServiceImpl` 会自动缓存查询结果
   - 切换数据源会自动清空缓存
   - 可以通过 `getPatientCache()` 方法查看缓存

6. **数据源选择**
   - 开发测试环境：使用 JSON 数据源
   - 生产环境：使用数据库数据源
   - 运行时可以动态切换数据源

## 数据源切换

```java
@Autowired
private IPatientService patientService;

// 切换到 JSON 数据源
patientService.setQuerySource("json");

// 切换到数据库数据源
patientService.setQuerySource("database");

// 查询当前数据源
String currentSource = patientService.getQuerySource();

// 使用不同数据源查询
List<CaseCoding> results = patientService.searchPatientsByParams(params);
```

## 相关类

- `IPatientService` - 患者服务接口
- `PatientServiceImpl` - 患者服务实现
- `PatientDataSourceStrategy` - 数据源策略接口
- `JsonPatientDataSourceStrategy` - JSON 数据源策略实现
- `DatabasePatientDataSourceStrategy` - 数据库数据源策略实现
- `PatientMapper` - 患者信息 Mapper 接口
- `PatientMapper.xml` - SQL 映射文件
- `PatientDataSourceConfig` - 数据源配置类

