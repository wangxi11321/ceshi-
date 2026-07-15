# 医疗记录系统 - 本地开发指南

## 概述

本指南介绍了如何使用H2内存数据库 + Mock数据方案进行本地开发，实现完全离线开发，无需连接内网服务器。

## 方案特点

- **完全离线**：无需连接任何内网服务器
- **快速启动**：H2内存数据库启动速度快
- **数据隔离**：本地开发数据与生产环境完全隔离
- **易于调试**：支持详细的DEBUG日志
- **零配置**：开箱即用，无需额外安装数据库

## 技术架构

### 核心组件

1. **H2内存数据库**：替代SQL Server数据库
2. **Mock数据**：JSON格式的患者数据
3. **Spring Profile**：环境隔离机制
4. **Druid连接池**：数据库连接管理

### 数据库表结构

本方案包含以下主要表：

- `CPOE_BRSYK` - 患者基本信息表
- `EMR_SYS_KSBMK` - 科室信息表
- `vw_icde_yy` - 诊断信息表
- `BQ_LSYZK` - 临时医嘱表
- `VW_LSYZK` - 临时医嘱视图
- `VW_CQYZK` - 长期医嘱视图
- `BQ_CQYZK` - 长期医嘱表
- `Orders` - 检验订单表
- `ExamResult` - 检验结果表
- `ExamReport` - 检验报告表
- `ris_list` - 检查报告表
- `Instrument` - 检查设备表
- `RIS_Result` - 检查结果表
- `t_dmr_card_base` - 病历卡片基础表
- `T_dmr_card_icpm` - 病历卡片ICPM表
- `SS_SSMZK` - 手术名称库表
- `VW_BRSYK` - 患者视图
- `VW_BRZDQK` - 患者诊断视图

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- IDE（推荐IntelliJ IDEA）

### 2. 依赖配置

项目已添加H2数据库依赖，无需额外配置：

```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <version>2.2.224</version>
    <scope>runtime</scope>
</dependency>
```

### 3. 启动应用

使用以下命令启动本地开发环境：

```bash
# Maven方式
mvn spring-boot:run -Dspring-boot.run.profiles=local

# 或者打包后运行
mvn clean package
java -jar target/medical-record-system.jar --spring.profiles.active=local
```

### 4. 验证启动

应用启动后，可以通过以下方式验证：

1. 检查控制台日志，确认H2数据库初始化成功
2. 访问 `http://localhost:9210` 查看应用状态
3. 访问 `http://localhost:9210/actuator/health` 检查健康状态

## 配置说明

### application-local.yml 配置文件

本地开发环境配置文件位于：
`src/main/resources/application-local.yml`

#### 数据源配置

```yaml
spring:
  datasource:
    dynamic:
      enabled: true
      primary: mainDb
      datasource:
        mainDb:
          url: jdbc:h2:mem:mainDb;MODE=SQLServer;INIT=RUNSCRIPT FROM 'classpath:sql/init_database_h2.sql';DB_CLOSE_DELAY=-1
          username: sa
          password: sa
          driver-class-name: org.h2.Driver
```

**配置说明**：
- `jdbc:h2:mem:mainDb` - 使用内存数据库
- `MODE=SQLServer` - 兼容SQL Server语法
- `INIT=RUNSCRIPT FROM 'classpath:sql/init_database_h2.sql'` - 自动执行初始化脚本
- `DB_CLOSE_DELAY=-1` - 防止数据库在连接关闭后立即关闭

#### Python服务配置

```yaml
python:
  api:
    base-url: http://localhost:8080
    prediction-path: /mock-clinical-predict
    timeout: 30000
    max-retries: 0
```

**配置说明**：
- 指向本地Mock服务
- 超时时间设置为30秒
- 禁用重试机制

#### 日志配置

```yaml
logging:
  level:
    com.medical.record: DEBUG
    org.springframework.ai: DEBUG
    org.springframework: INFO
    root: WARN
```

**配置说明**：
- 应用代码使用DEBUG级别
- Spring AI相关使用DEBUG级别
- 其他框架使用INFO级别

## 数据初始化

### 初始化脚本

H2数据库初始化脚本位于：
`src/main/resources/sql/init_database_h2.sql`

该脚本包含：
1. 所有必要的表结构定义
2. 索引创建
3. 测试数据插入

### 测试数据

初始化脚本包含以下测试数据：

- **5个患者**：张三、李四、王五、赵六、钱七
- **5个科室**：心内科、呼吸内科、消化内科、神经内科、外科
- **诊断数据**：每个患者都有相应的诊断信息
- **医嘱数据**：包含临时医嘱和长期医嘱
- **检验数据**：血常规、生化检查等
- **检查数据**：心电图、X光、胃镜、CT等
- **手术数据**：包含手术操作信息

## Mock数据

### JSON数据文件

Mock数据文件位于项目根目录：
`medical-records-2024-02.json`

该文件包含5个患者的基本信息，格式如下：

```json
[
  {
    "syxh": "1001",
    "blh": "P20260001",
    "hzxm": "张三",
    "sex": "男",
    "birth": "1991-01-01",
    "xsnl": "35岁",
    "ryksmc": "心内科",
    "cyksmc": "心内科",
    "bqdm": "A101",
    "ryrq": "2026-04-01",
    "cyrq": "2026-04-05",
    "brzt": "3"
  }
]
```

### 数据源配置

```yaml
medical:
  record:
    patient:
      data-source: json
      json:
        file-path: medical-records-2024-02.json
```

## 开发工作流

### 1. 日常开发

```bash
# 启动本地开发环境
mvn spring-boot:run -Dspring-boot.run.profiles=local

# 代码修改后自动重启（如果使用Spring Boot DevTools）
# 或者手动重启应用
```

### 2. 调试

- 在IDE中设置断点
- 以DEBUG模式启动应用
- 使用浏览器或Postman测试API

### 3. 数据库访问

H2数据库提供Web控制台，可以通过以下方式访问：

1. 在`application-local.yml`中添加H2控制台配置：

```yaml
spring:
  h2:
    console:
      enabled: true
      path: /h2-console
```

2. 访问 `http://localhost:9210/h2-console`
3. 使用以下连接信息：
   - JDBC URL: `jdbc:h2:mem:mainDb`
   - 用户名: `sa`
   - 密码: `sa`

### 4. 测试

```bash
# 运行单元测试
mvn test

# 运行集成测试
mvn verify
```

## 常见问题

### 1. 应用启动失败

**问题**：应用启动时报错，提示数据库连接失败

**解决方案**：
- 确认H2依赖已正确添加
- 检查初始化脚本路径是否正确
- 查看详细错误日志

### 2. SQL语法错误

**问题**：某些SQL查询在H2中执行失败

**解决方案**：
- H2虽然支持SQL Server兼容模式，但并非完全兼容
- 查看H2文档，调整SQL语法
- 在初始化脚本中添加兼容性处理

### 3. 数据丢失

**问题**：重启应用后数据丢失

**解决方案**：
- 这是正常现象，H2内存数据库在应用关闭后会清空数据
- 如需持久化数据，可以修改配置使用文件数据库：
  ```yaml
  url: jdbc:h2:file:./data/mainDb;MODE=SQLServer;INIT=RUNSCRIPT FROM 'classpath:sql/init_database_h2.sql'
  ```

### 4. 性能问题

**问题**：应用运行缓慢

**解决方案**：
- 检查连接池配置
- 优化SQL查询
- 增加JVM内存配置

## 环境切换

### 切换到开发环境

```bash
java -jar medical-record-system.jar --spring.profiles.active=dev
```

### 切换到生产环境

```bash
java -jar medical-record-system.jar --spring.profiles.active=prod
```

### 默认环境

如果不指定profile，将使用`application.yml`中的默认配置。

## 最佳实践

### 1. 数据管理

- 定期更新测试数据，确保覆盖各种业务场景
- 使用版本控制管理初始化脚本和Mock数据
- 为不同测试场景准备不同的数据集

### 2. 性能优化

- 合理配置连接池参数
- 使用索引优化查询性能
- 避免在循环中执行数据库查询

### 3. 安全考虑

- 不要将生产环境配置提交到版本控制
- 使用环境变量管理敏感信息
- 定期更新依赖版本

### 4. 团队协作

- 统一开发环境配置
- 编写清晰的文档
- 使用Docker统一开发环境（可选）

## 扩展功能

### 1. 添加新的测试数据

编辑`init_database_h2.sql`文件，添加相应的INSERT语句。

### 2. 修改表结构

1. 修改`init_database_h2.sql`中的表定义
2. 重启应用使更改生效

### 3. 集成Mock服务

可以使用WireMock等工具模拟外部API服务：

```bash
# 启动WireMock
java -jar wiremock-standalone.jar --port 8080
```

## 总结

本H2内存数据库 + Mock数据方案为医疗记录系统提供了高效的本地开发环境，具有以下优势：

1. **零依赖**：无需安装任何数据库软件
2. **快速启动**：内存数据库启动速度快
3. **完全隔离**：不影响生产环境
4. **易于调试**：支持详细日志和数据库控制台
5. **团队友好**：配置简单，易于团队协作

通过本方案，开发人员可以在本地进行高效开发，无需频繁上传到内网环境进行调试，显著提升开发效率。
