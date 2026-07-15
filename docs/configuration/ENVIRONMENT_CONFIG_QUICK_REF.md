# 环境配置快速参考

## 快速启动

```bash
# 本地开发
java -jar medical-record.jar --spring.profiles.active=local

# 开发环境
java -jar medical-record.jar --spring.profiles.active=dev

# 测试环境
java -jar medical-record.jar --spring.profiles.active=test

# 生产环境
java -jar medical-record.jar --spring.profiles.active=prod
```

## 配置对比

| 配置项 | local | dev | test | prod |
|--------|-------|-----|------|------|
| **数据源** | json | json | json | database |
| **定时任务** | 关闭 | 关闭 | 关闭 | 开启（凌晨2:00） |
| **日志级别** | DEBUG | DEBUG/TRACE | DEBUG | INFO |
| **Python API重试** | 0 | 0 | 0 | 2 |
| **数据库连接池** | 禁用 | 启用 | 启用 | 启用 |

## 环境特定配置

### local（本地开发）
- ✅ JSON数据源，快速启动
- ✅ 数据库连接池禁用，避免连接失败
- ✅ 定时任务关闭
- ✅ DEBUG日志

### dev（开发环境）
- ✅ JSON数据源
- ✅ 定时任务关闭
- ✅ DEBUG/TRACE详细日志
- ✅ 连接正式Python服务

### test（测试环境）
- ✅ JSON数据源
- ✅ 定时任务关闭
- ✅ DEBUG日志
- ✅ 可配置本地mock服务

### prod（生产环境）
- ✅ 数据库数据源
- ✅ 定时任务启用
- ✅ INFO日志
- ✅ Python API启用重试
- ✅ 性能优化

## 配置文件结构

```
src/main/resources/
├── application.yml                    # 基础配置（所有环境共享）
├── application-local.yml             # 本地环境配置
├── application-dev.yml               # 开发环境配置
├── application-test.yml              # 测试环境配置
└── application-prod.yml              # 生产环境配置
```

## 患者数据源配置

### JSON数据源
```yaml
medical:
  record:
    patient:
      data-source: json
      json:
        file-path: medical-records-2024-02.json
```

### 数据库数据源
```yaml
medical:
  record:
    patient:
      data-source: database
```

## 运行时动态切换

```java
@Autowired
private IPatientService patientService;

// 切换到JSON数据源
patientService.setQuerySource("json");

// 切换到数据库数据源
patientService.setQuerySource("database");

// 查询当前数据源
String currentSource = patientService.getQuerySource();
```

## 配置优先级

环境特定配置 > 基础配置

示例：
```yaml
# application.yml
data-source: json

# application-prod.yml
data-source: database  # prod环境使用database
```

## 常见问题

### Q: 如何添加新环境？
A: 创建 `application-{env}.yml` 文件，然后使用 `--spring.profiles.active={env}` 启动

### Q: 如何修改默认数据源？
A: 在对应环境的配置文件中修改 `medical.record.patient.data-source`

### Q: 本地环境如何连接数据库？
A: 删除或注释 `application-local.yml` 中的连接池禁用配置

### Q: 如何查看当前激活的环境？
A: 查看启动日志中的 `The following profiles are active:`

## 相关文档

- 详细配置说明：`PATIENT_DATA_SOURCE_CONFIG.md`
- 项目架构：`ARCHITECTURE.md`
- API文档：`API_DOCS.md`
