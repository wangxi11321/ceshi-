# 医疗记录系统 - 后端服务离线部署指南

## 概述

本文档说明如何将医疗记录系统**后端服务**（Spring Boot）打包为 Docker 镜像，并在离线服务器上部署。

## 架构说明

```
┌─────────────────────────────────────────┐
│           Docker Container             │
│  ┌─────────────────────────────────┐   │
│  │      Spring Boot Backend        │   │
│  │         (Port 9201)             │   │
│  │  - REST API                     │   │
│  │  - Database Connection          │   │
│  │  - Business Logic               │   │
│  └─────────────────────────────────┘   │
└─────────────────────────────────────────┘
```

## 文件说明

| 文件 | 说明 |
|------|------|
| `Dockerfile.backend` | 后端服务 Dockerfile |
| `docker-compose.backend.yml` | Docker Compose 配置 |
| `scripts/prepare-backend-offline.sh` | 离线包准备脚本 |
| `scripts/deploy-backend-offline.sh` | 离线部署脚本 |

---

## 一、联网环境准备离线包

### 1.1 前置要求

- Docker 20.10+ 已安装并运行
- Maven 3.8+ 已安装
- Java 17 已安装
- 至少 8GB 可用内存
- 至少 10GB 可用磁盘空间

### 1.2 执行打包脚本

```bash
# 进入项目目录
cd /Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/20260318/medical-record-java

# 赋予执行权限
chmod +x scripts/prepare-backend-offline.sh

# 执行打包（完整流程：编译 + 构建镜像 + 导出）
./scripts/prepare-backend-offline.sh

# 或跳过编译，使用已构建的 JAR
./scripts/prepare-backend-offline.sh -s

# 指定版本号
./scripts/prepare-backend-offline.sh -v 1.1.0
```

### 1.3 手动打包流程

如果不使用脚本，可以手动执行：

```bash
# 1. 编译后端（已编译可跳过）
mvn clean package -DskipTests -q

# 2. 构建 Docker 镜像
docker build -f Dockerfile.backend -t medical-record-backend:1.0.0 .

# 3. 导出镜像
docker save -o medical-record-backend_1.0.0.tar medical-record-backend:1.0.0

# 4. 生成 MD5 校验
md5sum medical-record-backend_1.0.0.tar > medical-record-backend_1.0.0.tar.md5
```

### 1.4 打包输出

执行成功后，将在 `backend-offline-package/` 目录生成：

```
backend-offline-package/
├── medical-record-backend-1.0.0/
│   ├── medical-record-backend_1.0.0.tar      # Docker 镜像文件
│   ├── medical-record-backend_1.0.0.tar.md5  # MD5 校验文件
│   ├── deploy-backend-offline.sh             # 部署脚本
│   ├── docker-compose.backend.yml            # Docker Compose 配置
│   ├── Dockerfile.backend                    # Dockerfile
│   └── README.txt                            # 快速说明
└── medical-record-backend-1.0.0.tar.gz       # 最终部署包
```

---

## 二、传输到离线服务器

### 2.1 传输方式

选择合适的方式将部署包传输到离线服务器：

#### 方式 1：USB/移动硬盘
```bash
cp backend-offline-package/medical-record-backend-1.0.0.tar.gz /mnt/usb/
```

#### 方式 2：SCP（如果内网可访问）
```bash
scp backend-offline-package/medical-record-backend-1.0.0.tar.gz user@offline-server:/opt/
```

### 2.2 需要传输的文件

- `medical-record-backend-1.0.0.tar.gz` - 完整部署包

---

## 三、离线服务器部署

### 3.1 前置要求

- Linux 操作系统（CentOS 7+/Ubuntu 18.04+/Debian 10+）
- Docker 20.10+ 已安装
- 至少 8GB 内存（推荐 16GB）
- 至少 10GB 可用磁盘空间

### 3.2 安装 Docker（如未安装）

#### CentOS/RHEL
```bash
sudo yum install -y docker-ce docker-ce-cli containerd.io
sudo systemctl start docker
sudo systemctl enable docker
```

#### Ubuntu/Debian
```bash
sudo apt-get update
sudo apt-get install -y docker.io
sudo systemctl start docker
sudo systemctl enable docker
```

### 3.3 部署步骤

#### 方式 1：使用部署脚本（推荐）

```bash
# 1. 解压部署包
tar -xzvf medical-record-backend-1.0.0.tar.gz

# 2. 进入目录
cd medical-record-backend-1.0.0

# 3. 赋予执行权限
chmod +x deploy-backend-offline.sh

# 4. 执行部署
./deploy-backend-offline.sh medical-record-backend_1.0.0.tar

# 5. 自定义端口和内存
./deploy-backend-offline.sh -p 8080 -m 16g medical-record-backend_1.0.0.tar
```

#### 方式 2：使用 Docker Compose

```bash
# 1. 解压部署包
tar -xzvf medical-record-backend-1.0.0.tar.gz
cd medical-record-backend-1.0.0

# 2. 导入镜像
docker load -i medical-record-backend_1.0.0.tar

# 3. 启动服务
docker-compose -f docker-compose.backend.yml up -d

# 4. 查看状态
docker-compose -f docker-compose.backend.yml ps
```

#### 方式 3：手动部署

```bash
# 1. 导入镜像
docker load -i medical-record-backend_1.0.0.tar

# 2. 验证镜像
docker images | grep medical-record-backend

# 3. 创建目录
mkdir -p logs config

# 4. 启动容器
docker run -d \
    --name medical-record-backend \
    --restart always \
    -p 9201:9201 \
    --memory=10g \
    -v $(pwd)/logs:/app/logs \
    -v $(pwd)/config:/app/config \
    -e JAVA_OPTS="-Xms8g -Xmx8g -XX:+UseG1GC -XX:MaxGCPauseMillis=200" \
    -e SPRING_PROFILES_ACTIVE=prod \
    medical-record-backend:1.0.0

# 5. 查看日志
docker logs -f medical-record-backend
```

---

## 四、配置说明

### 4.1 环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `JAVA_OPTS` | JVM 参数 | `-XX:MaxRAMPercentage=70.0 ...` |
| `SPRING_PROFILES_ACTIVE` | Spring 环境 | `prod` |
| `SERVER_PORT` | 服务端口 | `9201` |

### 4.2 数据库配置

通过环境变量配置数据库连接：

```bash
# SQL Server 主数据库
SPRING_DATASOURCE_DYNAMIC_DATASOURCE_MAINDB_URL=jdbc:sqlserver://host:port;databaseName=DB;encrypt=false;
SPRING_DATASOURCE_DYNAMIC_DATASOURCE_MAINDB_USERNAME=username
SPRING_DATASOURCE_DYNAMIC_DATASOURCE_MAINDB_PASSWORD=password
```

### 4.3 生产环境 JVM 配置（推荐）

```bash
-Xms8g -Xmx8g \
-XX:MaxGCPauseMillis=200 \
-XX:MetaspaceSize=512m \
-XX:MaxMetaspaceSize=1g \
-XX:MaxDirectMemorySize=2g \
-Djdk.tls.client.protocols=TLSv1,TLSv1.1,TLSv1.2,TLSv1.3
```

---

## 五、验证部署

### 5.1 检查容器状态

```bash
# 查看运行中的容器
docker ps | grep medical-record-backend

# 查看容器资源使用
docker stats medical-record-backend
```

### 5.2 健康检查

```bash
# 测试后端 API 健康检查
curl http://localhost:9201/actuator/health

# 查看应用日志
docker logs medical-record-backend
tail -f logs/medical-record-system.log
```

### 5.3 API 文档

- Swagger UI: http://服务器IP:9201/swagger-ui.html
- OpenAPI JSON: http://服务器IP:9201/v3/api-docs

---

## 六、运维管理

### 6.1 常用命令

```bash
# 查看日志
docker logs -f medical-record-backend
docker logs --tail 100 medical-record-backend

# 停止服务
docker stop medical-record-backend

# 启动服务
docker start medical-record-backend

# 重启服务
docker restart medical-record-backend

# 进入容器
docker exec -it medical-record-backend /bin/bash

# 查看容器详情
docker inspect medical-record-backend
```

### 6.2 日志管理

日志文件位置：
- 应用日志：`./logs/medical-record-system.log`
- 容器日志：`docker logs medical-record-backend`

### 6.3 备份与恢复

```bash
# 备份日志和配置
tar -czvf medical-record-backup-$(date +%Y%m%d).tar.gz logs/ config/

# 恢复
tar -xzvf medical-record-backup-20260325.tar.gz
```

### 6.4 升级部署

```bash
# 1. 停止并删除旧容器
docker stop medical-record-backend
docker rm medical-record-backend

# 2. 删除旧镜像
docker rmi medical-record-backend:1.0.0

# 3. 导入新镜像
docker load -i medical-record-backend_2.0.0.tar

# 4. 启动新容器（同上）
docker run -d ...
```

---

## 七、故障排查

### 7.1 容器无法启动

```bash
# 查看错误日志
docker logs medical-record-backend

# 检查端口占用
netstat -tlnp | grep 9201

# 检查资源限制
docker inspect medical-record-backend | grep -A 10 "Memory"
```

### 7.2 数据库连接失败

- 检查数据库服务器网络连通性
- 验证数据库连接字符串和凭据
- 检查数据库服务器防火墙设置
- 查看应用日志中的详细错误信息

### 7.3 内存不足

```bash
# 调整容器内存限制
docker update --memory=16g medical-record-backend

# 或重新部署时指定更大内存
docker run ... --memory=16g ...
```

---

## 八、安全建议

1. **修改默认端口**：生产环境建议修改默认端口
2. **配置防火墙**：限制对容器端口的访问
3. **使用 HTTPS**：配置 SSL/TLS 加密
4. **定期更新**：及时更新基础镜像和依赖
5. **日志审计**：定期检查日志文件
6. **数据备份**：定期备份重要数据

---

## 九、联系支持

如遇到问题，请收集以下信息：
- 容器日志：`docker logs medical-record-backend`
- 容器状态：`docker ps -a`
- 系统资源：`free -h` 和 `df -h`
- 网络状态：`netstat -tlnp`
