# 患者数据源配置说明

## 概述

患者数据源配置支持从 YAML 配置文件读取默认数据源类型，并支持多环境配置（local、dev、test、prod）。

## 配置文件结构

### 主配置文件：application.yml

包含所有环境的通用配置，如数据库连接池、管理端点、线程池等。

```yaml
medical:
  record:
    patient:
      # 数据源类型：json, database
      # json - 从JSON文件读取
      # database - 从数据库读取
      data-source: json
      # JSON数据源配置
      json:
        file-path: medical-records-2024-02.json
```

### 环境配置文件

- `application-local.yml` - 本地开发环境（使用JSON数据源）
- `application-dev.yml` - 开发环境（使用JSON数据源，详细日志）
- `application-test.yml` - 测试环境（使用JSON数据源）
- `application-prod.yml` - 生产环境（使用数据库数据源）

## 数据源类型说明

### 1. JSON 数据源 (json)

从本地 JSON 文件读取患者数据。

**配置示例：**
```yaml
medical:
  record:
    patient:
      data-source: json
      json:
        file-path: medical-records-2024-02.json
```

**适用场景：**
- 开发和测试环境
- 需要快速迭代和调试
- 没有数据库访问权限的场景

### 2. 数据库数据源 (database)

从数据库读取患者数据。

**配置示例：**
```yaml
medical:
  record:
    patient:
      data-source: database
```

**适用场景：**
- 生产环境
- 需要实时数据的场景
- 数据已经存储在数据库中

## 环境配置详情

### 本地环境 (local)

```yaml
# 使用JSON数据源，数据库连接池禁用
medical:
  record:
    patient:
      data-source: json

# 定时任务关闭
schedule:
  medical-record:
    enabled: false

# 详细日志
logging:
  level:
    com.medical.record: DEBUG
```

**启动命令：**
```bash
java -jar medical-record.jar --spring.profiles.active=local
```

**适用场景：** 本地开发、调试，不依赖数据库

### 开发环境 (dev)

```yaml
# 使用JSON数据源
medical:
  record:
    patient:
      data-source: json

# 定时任务关闭
schedule:
  medical-record:
    enabled: false

# 最详细日志
logging:
  level:
    com.medical.record: DEBUG
    com.medical.record.service: TRACE
```

**启动命令：**
```bash
java -jar medical-record.jar --spring.profiles.active=dev
```

**适用场景：** 开发服务器、功能测试

### 测试环境 (test)

```yaml
# 使用JSON数据源（也可配置为测试数据库）
medical:
  record:
    patient:
      data-source: json

# 定时任务关闭
schedule:
  medical-record:
    enabled: false

# DEBUG日志
logging:
  level:
    com.medical.record: DEBUG
```

**启动命令：**
```bash
java -jar medical-record.jar --spring.profiles.active=test
```

**适用场景：** 集成测试、自动化测试

### 生产环境 (prod)

```yaml
# 使用数据库数据源
medical:
  record:
    patient:
      data-source: database

# 定时任务启用（每天凌晨2:00）
schedule:
  medical-record:
    enabled: true
    cron: "0 00 2 * * ?"

# Python服务启用重试
python:
  api:
    max-retries: 2

# INFO日志
logging:
  level:
    com.medical.record: INFO
    org.springframework: WARN
```

**启动命令：**
```bash
java -jar medical-record.jar --spring.profiles.active=prod
```

**适用场景：** 生产部署、正式运行

## 配置覆盖规则

Spring Boot 配置文件的加载顺序：

1. `application.yml` - 基础配置
2. `application-{profile}.yml` - 环境特定配置

**环境特定配置会覆盖基础配置中的相同属性。**

示例：
```yaml
# application.yml
medical:
  record:
    patient:
      data-source: json

# application-prod.yml
medical:
  record:
    patient:
      data-source: database  # 覆盖基础配置
```

当激活 `prod` profile 时，实际使用的配置是 `data-source: database`。

## 动态切换数据源

除了通过配置文件设置默认数据源外，还可以在运行时动态切换数据源：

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

## 配置属性类

项目中提供了 `PatientDataSourceConfig` 配置属性类，用于读取配置：

```java
@Component
@ConfigurationProperties(prefix = "medical.record.patient")
public class PatientDataSourceConfig {
    private String dataSource = "json";
    private JsonConfig json = new JsonConfig();

    public String getDataSource() {
        return dataSource;
    }

    // getters and setters
}
```

## 配置文件清单

| 文件名 | 说明 | 数据源 | 定时任务 | 日志级别 |
|--------|------|--------|----------|----------|
| application.yml | 基础配置（所有环境共享） | json | false | INFO |
| application-local.yml | 本地环境 | json | false | DEBUG |
| application-dev.yml | 开发环境 | json | false | DEBUG/TRACE |
| application-test.yml | 测试环境 | json | false | DEBUG |
| application-prod.yml | 生产环境 | database | true | INFO |

## 最佳实践

1. **环境隔离**：每个环境使用独立的配置文件，避免配置混乱
2. **生产环境优先使用数据库**：保证数据的实时性和一致性
3. **开发测试环境使用JSON**：提高开发效率和测试便捷性
4. **定时任务控制**：开发测试环境关闭定时任务，避免干扰
5. **日志级别管理**：生产环境使用INFO，开发环境使用DEBUG
6. **配置管理**：将敏感信息（数据库密码）使用配置中心管理
7. **数据库连接池**：本地环境禁用连接池，避免连接失败

## 故障排查

### 配置未生效

1. 检查配置文件路径是否正确
2. 确认激活的 profile 是否正确
3. 查看启动日志中的配置加载信息
4. 确认配置文件格式正确（YAML缩进）

### 数据源切换失败

1. 检查数据源策略是否已注册
2. 查看日志中的错误信息
3. 确认数据源类型拼写是否正确（json/database）

### JSON文件未找到

1. 检查文件路径配置是否正确
2. 确认文件是否存在
3. 检查文件读取权限

### 环境配置未覆盖

1. 检查配置的层级结构是否正确
2. 确认属性名拼写是否正确
3. 查看启动日志中的配置合并信息

## 相关类

- `PatientServiceImpl` - 患者服务实现类
- `PatientDataSourceConfig` - 患者数据源配置类
- `PatientDataSourceStrategyManager` - 数据源策略管理器
- `PatientDataSourceStrategy` - 数据源策略接口

