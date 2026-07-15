# 医疗记录系统后台 - 生产环境离线部署指南

## 概述

本文档说明如何将医疗记录系统后台服务（Spring Boot + prod环境配置）打包为 Docker 镜像，并在离线服务器部署运行。

## 环境说明

- **环境名称**: prod
- **端口**: 9201
- **特性**:
  - 启用数据库连接池（Druid）
  - 启用定时任务
  - INFO 级别日志
  - 8G JVM 内存配置
  - Python 服务启用重试机制

## 打包流程（联网环境）

### 1. 执行打包脚本

```bash
# 赋予执行权限
chmod +x scripts/prepare-prod-offline.sh

# 执行打包（使用 prod 环境）
./scripts/prepare-prod-offline.sh
```

### 2. 输出文件

打包完成后生成：

```
prod-package/
├── medical-record-prod-1.0.0/
│   ├── medical-record-prod_1.0.0.tar      # Docker 镜像文件
│   ├── medical-record-prod_1.0.0.tar.md5  # MD5 校验文件
│   ├── deploy-prod-offline.sh             # 部署脚本
│   ├── docker-compose.prod.yml            # Docker Compose 配置
│   ├── Dockerfile                         # Dockerfile
│   └── README.txt                         # 部署说明
└── medical-record-prod-1.0.0.tar.gz       # 完整离线包
```

### 3. 传输到离线服务器

```bash
# 使用 scp 传输
scp prod-package/medical-record-prod-1.0.0.tar.gz user@offline-server:/opt/

# 或使用 USB/移动硬盘复制
```

## 部署流程（离线服务器）

### 1. 解压部署包

```bash
cd /opt
tar -xzvf medical-record-prod-1.0.0.tar.gz
cd medical-record-prod-1.0.0
```

### 2. 执行部署

**方式一：使用部署脚本（推荐）**

```bash
# 基础部署
./deploy-prod-offline.sh medical-record-prod_1.0.0.tar

# 自定义端口
./deploy-prod-offline.sh -p 9201 medical-record-prod_1.0.0.tar

# 调整内存限制（根据服务器配置）
./deploy-prod-offline.sh -m 16g medical-record-prod_1.0.0.tar
```

**方式二：使用 Docker Compose**

```bash
# 导入镜像
docker load -i medical-record-prod_1.0.0.tar

# 启动服务
docker-compose -f docker-compose.prod.yml up -d

# 查看日志
docker-compose -f docker-compose.prod.yml logs -f
```

**方式三：手动部署**

```bash
# 导入镜像
docker load -i medical-record-prod_1.0.0.tar

# 创建目录
mkdir -p logs config

# 启动容器
docker run -d \
    --name medical-record-prod \
    --restart always \
    -p 9201:9201 \
    --memory=10g \
    -v $(pwd)/logs:/app/logs \
    -v $(pwd)/config:/app/config \
    -e SPRING_PROFILES_ACTIVE=prod \
    medical-record-prod:1.0.0
```

## 验证部署

### 1. 检查容器状态

```bash
docker ps | grep medical-record-prod
```

### 2. 健康检查

```bash
# 检查服务健康状态
curl http://localhost:9201/actuator/health

# 查看 API 文档
curl http://localhost:9200/swagger-ui.html
curl http://localhost:9201/swagger-ui.html
```

### 3. 查看日志

```bash
# 实时查看日志
docker logs -f medical-record-prod

# 查看最后 100 行
docker logs --tail 100 medical-record-prod
```

## 配置说明

### 环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `SPRING_PROFILES_ACTIVE` | Spring 环境 | `prod` |
| `JAVA_OPTS` | JVM 参数 | `-Xms8g -Xmx8g ...` |
| `SERVER_PORT` | 服务端口 | `9201` |

### 生产环境特性

1. **数据库连接池**：启用 Druid 连接池，优化性能
2. **定时任务**：每天凌晨 2 点自动执行病历数据处理
3. **日志级别**：INFO 级别，减少日志量
4. **JVM 内存**：8G 堆内存，适合生产负载
5. **Python 服务**：启用重试机制，提高稳定性

## 运维管理

### 常用命令

```bash
# 停止服务
docker stop medical-record-prod

# 启动服务
docker start medical-record-prod

# 重启服务
docker restart medical-record-prod

# 进入容器
docker exec -it medical-record-prod /bin/bash

# 查看资源使用
docker stats medical-record-prod
```

### 日志文件位置

- 应用日志：`./logs/medical-record-system.log`

### 升级部署

```bash
# 1. 停止并删除旧容器
docker stop medical-record-prod
docker rm medical-record-prod

# 2. 删除旧镜像
docker rmi medical-record-prod:1.0.0

# 3. 导入新镜像
docker load -i medical-record-prod_2.0.0.tar

# 4. 启动新容器
docker run -d ...（同上）
```

## 故障排查

### 容器无法启动

```bash
# 查看错误日志
docker logs medical-record-prod

# 检查端口占用
netstat -tlnp | grep 9201
```

### 数据库连接失败

检查 prod 环境数据库配置是否正确，确保离线服务器可以访问数据库服务器。

## 安全建议

1. 修改默认端口映射（如需）
2. 配置防火墙限制访问
3. 定期备份日志和配置
4. 监控资源使用情况
