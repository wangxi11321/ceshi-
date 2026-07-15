# 历史数据导出API使用说明

## 概述

历史数据导出功能提供了按月分批导出2020-2026年医疗记录的能力,具有以下特性:

- ✅ 按月分批拉取数据,每次只处理一个月的数据
- ✅ 每个月导出完成后自动暂停指定时间(默认60秒)
- ✅ 完善的异常处理机制,某个月份失败不影响其他月份
- ✅ 自动记录失败月份和异常详情
- ✅ 支持单独重试失败月份或批量重试所有失败月份
- ✅ 实时进度跟踪和监控

## API接口列表

### 1. 启动历史数据导出任务

**接口**: `POST /api/historical-export/start`

**请求体**:
```json
{
  "startYear": 2020,
  "startMonth": 1,
  "endYear": 2026,
  "endMonth": 12
}
```

**参数说明**:
- `startYear`: 开始年份(默认2020)
- `startMonth`: 开始月份(默认1)
- `endYear`: 结束年份(默认2026)
- `endMonth`: 结束月份(默认12)

**响应示例**:
```json
{
  "success": true,
  "message": "历史数据导出任务已启动",
  "taskId": "a1b2c3d4e5f6...",
  "startYear": 2020,
  "startMonth": 1,
  "endYear": 2026,
  "endMonth": 12
}
```

**使用示例**:
```bash
# 导出2020年1月到2026年12月的所有数据
curl -X POST "http://localhost:9210/api/historical-export/start" \
  -H "Content-Type: application/json" \
  -d '{
    "startYear": 2020,
    "startMonth": 1,
    "endYear": 2026,
    "endMonth": 12
  }'

# 只导出2024年的数据
curl -X POST "http://localhost:9210/api/historical-export/start" \
  -H "Content-Type: application/json" \
  -d '{
    "startYear": 2024,
    "startMonth": 1,
    "endYear": 2024,
    "endMonth": 12
  }'
```

---

### 2. 查看任务进度

**接口**: `GET /api/historical-export/progress`

**响应示例**:
```json
{
  "success": true,
  "taskId": "a1b2c3d4e5f6...",
  "status": "执行中",
  "totalMonths": 84,
  "completedMonths": 15,
  "successMonths": 14,
  "failedMonths": 1,
  "skippedMonths": 0,
  "completionPercentage": "17.9%",
  "currentExecuting": "2021-04",
  "monthlyRecords": [
    {
      "year": 2020,
      "month": 1,
      "status": "SUCCESS",
      "recordCount": 150,
      "filePath": "./export/medical-records-202001.json",
      "retryCount": 0
    },
    {
      "year": 2020,
      "month": 2,
      "status": "FAILED",
      "errorMessage": "数据库连接超时",
      "retryCount": 1
    }
  ]
}
```

**使用示例**:
```bash
curl "http://localhost:9210/api/historical-export/progress"
```

---

### 3. 查看进度报告(文本格式)

**接口**: `GET /api/historical-export/progress-report`

**响应示例**:
```json
{
  "success": true,
  "report": "========================================\n       历史数据导出任务进度报告        \n========================================\n任务ID: a1b2c3d4e5f6...\n任务状态: 执行中\n总月份数: 84\n已完成: 15\n成功: 14\n失败: 1\n跳过: 0\n完成百分比: 17.9%\n当前执行: 2021-04\n========================================\n\n月度详情:\n..."
}
```

**使用示例**:
```bash
curl "http://localhost:9210/api/historical-export/progress-report" | jq -r '.report'
```

---

### 4. 重试指定失败月份

**接口**: `POST /api/historical-export/retry-month`

**请求体**:
```json
{
  "year": 2020,
  "month": 2
}
```

**响应示例**:
```json
{
  "success": true,
  "message": "重试成功",
  "year": 2020,
  "month": 2
}
```

**使用示例**:
```bash
# 重试2020年2月的数据
curl -X POST "http://localhost:9210/api/historical-export/retry-month" \
  -H "Content-Type: application/json" \
  -d '{
    "year": 2020,
    "month": 2
  }'
```

---

### 5. 批量重试所有失败月份

**接口**: `POST /api/historical-export/retry-all-failed`

**响应示例**:
```json
{
  "success": true,
  "message": "批量重试完成",
  "retrySuccessCount": 5,
  "stillFailedCount": 1,
  "totalSuccessCount": 78
}
```

**使用示例**:
```bash
curl -X POST "http://localhost:9210/api/historical-export/retry-all-failed"
```

---

### 6. 查看失败月份列表

**接口**: `GET /api/historical-export/failed-months`

**响应示例**:
```json
{
  "success": true,
  "failedCount": 3,
  "failedRecords": [
    {
      "year": 2020,
      "month": 2,
      "status": "FAILED",
      "errorMessage": "数据库连接超时",
      "errorDetail": "java.sql.SQLException: Connection timeout...",
      "retryCount": 1
    },
    {
      "year": 2021,
      "month": 7,
      "status": "FAILED",
      "errorMessage": "查询超时",
      "retryCount": 0
    }
  ]
}
```

**使用示例**:
```bash
curl "http://localhost:9210/api/historical-export/failed-months" | jq '.failedRecords[] | {year, month, error: .errorMessage}'
```

---

## 配置说明

在 `application-local.yml` 中可以配置暂停时间:

```yaml
# 历史数据导出配置
historical:
  export:
    # 每个月导出后的暂停时间(秒),默认60秒
    pauseSeconds: 60
```

---

## 完整使用流程

### 场景1: 导出全部历史数据(2020-2026)

```bash
# 1. 启动导出任务
curl -X POST "http://localhost:9210/api/historical-export/start" \
  -H "Content-Type: application/json" \
  -d '{"startYear": 2020, "startMonth": 1, "endYear": 2026, "endMonth": 12}'

# 2. 查看进度(可随时查看)
curl "http://localhost:9210/api/historical-export/progress" | jq '{status, completionPercentage, currentExecuting}'

# 3. 如有失败,查看失败列表
curl "http://localhost:9210/api/historical-export/failed-months" | jq '.failedRecords[] | {year, month, error: .errorMessage}'

# 4. 重试所有失败月份
curl -X POST "http://localhost:9210/api/historical-export/retry-all-failed"
```

### 场景2: 只导出某一年的数据

```bash
# 导出2024年全年数据
curl -X POST "http://localhost:9210/api/historical-export/start" \
  -H "Content-Type: application/json" \
  -d '{"startYear": 2024, "startMonth": 1, "endYear": 2024, "endMonth": 12}'
```

### 场景3: 导出指定时间段

```bash
# 导出2023年6月到2024年6月的数据
curl -X POST "http://localhost:9210/api/historical-export/start" \
  -H "Content-Type: application/json" \
  -d '{"startYear": 2023, "startMonth": 6, "endYear": 2024, "endMonth": 6}'
```

---

## 监控脚本

### 实时监控进度

创建一个shell脚本持续监控进度:

```bash
#!/bin/bash
# monitor_export.sh

echo "开始监控历史数据导出进度..."
echo "================================"

while true; do
  progress=$(curl -s "http://localhost:9210/api/historical-export/progress")
  
  status=$(echo $progress | jq -r '.status')
  percentage=$(echo $progress | jq -r '.completionPercentage')
  current=$(echo $progress | jq -r '.currentExecuting')
  success=$(echo $progress | jq -r '.successMonths')
  failed=$(echo $progress | jq -r '.failedMonths')
  
  echo "[$(date '+%Y-%m-%d %H:%M:%S')] 状态: $status | 进度: $percentage | 当前: $current | 成功: $success | 失败: $failed"
  
  if [ "$status" = "SUCCESS" ] || [ "$status" = "FAILED" ]; then
    echo "================================"
    echo "任务已完成!"
    break
  fi
  
  sleep 30  # 每30秒检查一次
done
```

使用方式:
```bash
chmod +x monitor_export.sh
./monitor_export.sh
```

---

## 异常处理说明

### 自动处理
- 某个月份导出失败时,会自动记录错误信息和堆栈详情
- 任务不会因单个月份失败而中断,会继续处理后续月份
- 失败月份会自动标记为`FAILED`状态,并记录重试次数

### 手动处理
- 可通过`/failed-months`接口查看所有失败月份
- 可通过`/retry-month`接口重试单个失败月份
- 可通过`/retry-all-failed`接口批量重试所有失败月份

### 失败原因常见类型
1. **数据库连接超时**: 检查数据库连接是否正常
2. **查询超时**: 数据量过大,可考虑增加超时时间
3. **内存不足**: 检查JVM内存配置
4. **文件写入失败**: 检查磁盘空间和文件权限

---

## 日志说明

所有导出过程的日志会输出到:
- 控制台日志
- 文件日志: `logs/medical-record-system.log`

日志关键字:
- `历史数据导出任务` - 任务启动和完成
- `导出进度` - 每月导出进度
- `导出成功` - 单月导出成功
- `导出失败` - 单月导出失败
- `重试` - 重试操作

---

## 注意事项

1. **长时间运行**: 导出2020-2026年全部数据(84个月)可能需要较长时间,请确保应用持续运行
2. **磁盘空间**: 导出的JSON文件会占用磁盘空间,请确保有足够的存储空间
3. **数据库负载**: 虽然每个月之间有暂停时间,但仍会对数据库造成一定负载,建议在低峰期执行
4. **内存使用**: 导出过程会占用一定内存,建议JVM堆内存不少于2GB
5. **任务中断**: 如果应用重启,当前任务进度会丢失,需要重新启动导出任务

---

## 技术支持

如有问题,请查看日志文件联系技术支持。
