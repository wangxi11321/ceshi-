# 医疗记录系统 - 病例编码模块数据库初始化指南

## 1. 脚本说明

### 1.1 用途

该SQL脚本用于初始化医疗记录系统中病例编码模块的数据库表结构，包括：

- `case_coding_base`：病例编码基础信息表
- `case_coding_records`：病例编码记录表
- `v_patients`：患者信息视图（兼容原有系统）

### 1.2 数据库兼容性

- **目标数据库**：SQL Server 2012及以上版本
- **字符集**：支持Unicode字符集（NVARCHAR类型）
- **语法**：标准T-SQL语法

### 1.3 脚本特点

- **幂等性**：使用 `IF OBJECT_ID()`检查对象是否存在，避免重复创建
- **完整性**：包含表结构、主键、外键、索引等完整定义
- **可维护性**：清晰的注释和模块化结构
- **兼容性**：兼容原有系统的表结构设计

## 2. 执行准备

### 2.1 前提条件

- 已安装SQL Server数据库实例
- 已创建数据库：`MedicalRecordDB`
- 具有数据库管理员或DBA权限的账号
- 已配置好数据库连接

### 2.2 工具准备

- **SQL Server Management Studio (SSMS)**：图形化工具（推荐）
- **sqlcmd**：命令行工具（适用于自动化部署）
- **Azure Data Studio**：跨平台图形化工具

## 3. 执行方法

### 3.1 使用SQL Server Management Studio (SSMS)

#### 步骤1：连接到数据库

1. 打开SQL Server Management Studio
2. 连接到目标SQL Server实例
3. 展开数据库节点，选择 `MedicalRecordDB`数据库

#### 步骤2：执行脚本

1. 在SSMS中，点击 `文件` > `打开` > `文件`
2. 导航到 `src/main/resources/sql/init_database.sql`文件
3. 点击 `执行`按钮（或按F5键）
4. 观察 `消息`窗口中的执行结果

### 3.2 使用sqlcmd命令行工具

#### 步骤1：打开命令提示符

- Windows：按下 `Win + R`，输入 `cmd`，回车
- macOS/Linux：打开终端

#### 步骤2：执行SQL脚本

```bash
# 基本语法
sqlcmd -S <服务器名> -d <数据库名> -U <用户名> -P <密码> -i <脚本文件路径>

# 示例（替换为实际值）
sqlcmd -S localhost -d MedicalRecordDB -U SA -P "MedRecord@2024#" -i "./src/main/resources/sql/init_database.sql"
```

#### 步骤3：验证执行结果

- 观察命令行输出，检查是否有错误信息
- 执行成功时，会显示表创建成功的提示信息

### 3.3 使用Docker容器中的SQL Server

如果使用Docker运行SQL Server，可以通过以下方式执行脚本：

```bash
# 1. 将SQL脚本复制到Docker容器中
docker cp ./src/main/resources/sql/init_database.sql <容器名>:/tmp/init_database.sql

# 2. 进入Docker容器
docker exec -it <容器名> /bin/bash

# 3. 在容器内执行SQL脚本
sqlcmd -S localhost -d MedicalRecordDB -U SA -P "MedRecord@2024#" -i /tmp/init_database.sql
```

## 4. 验证执行结果

### 4.1 使用SSMS验证

1. 展开 `MedicalRecordDB`数据库节点
2. 检查 `表`节点中是否存在以下表：
   - `case_coding_base`
   - `case_coding_records`
3. 检查 `视图`节点中是否存在：
   - `v_patients`
4. 右键点击表，选择 `设计`，查看表结构是否正确

### 4.2 使用sqlcmd验证

```bash
# 连接到数据库并查询表信息
sqlcmd -S localhost -d MedicalRecordDB -U SA -P "MedRecord@2024#" -Q "SELECT name FROM sys.tables WHERE name IN ('case_coding_base', 'case_coding_records')"

# 查询视图信息
sqlcmd -S localhost -d MedicalRecordDB -U SA -P "MedRecord@2024#" -Q "SELECT name FROM sys.views WHERE name = 'v_patients'"
```

### 4.3 预期输出

执行上述查询后，应返回以下结果：

```
name
--------------------------
case_coding_base
case_coding_records

(2 rows affected)

name
--------------------------
v_patients

(1 row affected)
```

## 5. 错误处理

### 5.1 常见错误及解决方案

| 错误信息                                                          | 可能原因         | 解决方案                                          |
| ----------------------------------------------------------------- | ---------------- | ------------------------------------------------- |
| `Login failed for user 'SA'`                                    | 用户名或密码错误 | 确认SA用户密码是否正确，或使用其他具有权限的账号  |
| `Cannot open database "MedicalRecordDB" requested by the login` | 数据库不存在     | 先创建数据库：`CREATE DATABASE MedicalRecordDB` |
| `Permission denied`                                             | 账号权限不足     | 使用具有DBA权限的账号执行脚本                     |
| `Invalid object name 'CPOE_BRSYK'`                              | 源表不存在       | 该错误发生在创建视图时，不影响主表创建，可以忽略  |

### 5.2 日志记录

- SQL Server会将执行过程记录到 `错误日志`中
- SSMS的 `消息`窗口会显示详细的执行日志
- sqlcmd会将执行结果输出到控制台

## 6. 后续操作

### 6.1 应用程序配置

执行完SQL脚本后，需要确保应用程序的数据库连接配置正确：

```yaml
spring:
  datasource:
    url: jdbc:sqlserver://localhost:1433;databaseName=MedicalRecordDB;encrypt=true;trustServerCertificate=true;
    username: SA
    password: MedRecord@2024#
    driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver
```

### 6.2 数据迁移（可选）

如果需要从原有系统迁移数据，可以使用：

- SQL Server Integration Services (SSIS)
- Azure Data Factory
- 自定义数据迁移脚本

### 6.3 性能优化（可选）

根据实际业务量，可以考虑：

- 调整索引策略
- 配置分区表
- 设置适当的填充因子
- 优化统计信息

## 7. 维护说明

### 7.1 定期备份

建议定期备份数据库，包括：

- 完整备份：每周一次
- 差异备份：每天一次
- 事务日志备份：每小时一次

### 7.2 监控建议

- 监控表空间使用情况
- 监控索引碎片
- 监控查询性能
- 监控死锁情况

### 7.3 版本管理

- 建议使用版本控制工具管理SQL脚本
- 每次修改脚本时，更新版本号和修改日期
- 记录脚本的变更历史

## 8. 联系方式

如有任何问题或建议，请联系系统管理员：

- 邮箱：admin@medical-record-system.com
- 电话：138-0000-0000
- 文档：https://docs.medical-record-system.com

---

**更新日期**：2025-12-03
**版本**：v1.0.0
**作者**：medical-record-system team
