# 医疗记录系统 - 离线部署指南

## 概述

本文档详细说明如何将医疗记录系统（前端React + 后端Spring Boot）打包为单一Docker镜像，并在离线Linux服务器上部署运行。

## 架构说明

```
┌─────────────────────────────────────────────────────────────┐
│                    Docker Container                        │
│  ┌─────────────────┐         ┌─────────────────────────┐   │
│  │   Nginx (80)    │◄────────┤  前端静态资源 (React)    │   │
│  │                 │         │  - HTML/CSS/JS          │   │
│  └────────┬────────┘         └─────────────────────────┘   │
│           │                                                │
│           │  /api/* 代理                                   │
│           ▼                                                │
│  ┌─────────────────┐         ┌─────────────────────────┐   │
│  │  Spring Boot    │◄────────┤  后端服务 (Java)        │   │
│  │  (9210)         │         │  - REST API             │   │
│  └─────────────────┘         │  - 数据库连接            │   │
│                              └─────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

## 文件说明

| 文件 | 说明 |
|------|------|
| `Dockerfile.fullstack` | 多阶段构建Dockerfile，包含前后端 |
| `docker-compose.fullstack.yml` | Docker Compose部署配置 |
| `docker/nginx.conf` | Nginx主配置文件 |
| `docker/default.conf` | Nginx站点配置（含反向代理） |
| `docker/start.sh` | 容器启动脚本 |
| `scripts/build-fullstack.sh` | 镜像构建脚本 |
| `scripts/deploy-offline.sh` | 离线部署脚本 |

## 一、联网环境构建镜像

### 1.1 前置要求

- Docker 20.10+ 已安装
- 至少 8GB 可用内存
- 至少 20GB 可用磁盘空间

### 1.2 构建步骤

#### 方式1：使用构建脚本（推荐）

```bash
# 赋予执行权限
chmod +x scripts/build-fullstack.sh

# 构建镜像
./scripts/build-fullstack.sh

# 构建并导出tar文件（用于离线部署）
./scripts/build-fullstack.sh -e

# 自定义标签
./scripts/build-fullstack.sh -t 2.0.0 -e
```

#### 方式2：手动构建

```bash
# 启用BuildKit
export DOCKER_BUILDKIT=1

# 构建镜像
docker build -f Dockerfile.fullstack -t medical-record-fullstack:1.0.0 .

# 导出为tar文件（用于离线传输）
docker save -o medical-record-fullstack_1.0.0.tar medical-record-fullstack:1.0.0

# 生成MD5校验文件
md5sum medical-record-fullstack_1.0.0.tar > medical-record-fullstack_1.0.0.tar.md5
```

### 1.3 构建输出

构建完成后，将生成以下文件：
- `medical-record-fullstack_1.0.0.tar` - Docker镜像文件（约1-2GB）
- `medical-record-fullstack_1.0.0.tar.md5` - MD5校验文件

## 二、传输到离线服务器

### 2.1 传输方式

根据实际环境选择合适的传输方式：

#### 方式1：USB/移动硬盘
```bash
# 复制到移动设备
cp medical-record-fullstack_1.0.0.tar* /mnt/usb/
```

#### 方式2：SCP/SFTP（如果内网可访问）
```bash
# 使用scp传输
scp medical-record-fullstack_1.0.0.tar* user@offline-server:/opt/medical-record/
```

#### 方式3：光盘/刻录介质
```bash
# 使用 Brasero 或命令行刻录
mkisofs -o medical-record.iso medical-record-fullstack_1.0.0.tar*
```

### 2.2 文件清单

传输到离线服务器的文件应包括：

```
medical-record-fullstack_1.0.0.tar      # Docker镜像
medical-record-fullstack_1.0.0.tar.md5  # 校验文件
scripts/deploy-offline.sh               # 部署脚本
docker-compose.fullstack.yml            # Compose配置（可选）
```

## 三、离线服务器部署

### 3.1 前置要求

- Linux操作系统（CentOS 7+/Ubuntu 18.04+/Debian 10+）
- Docker 20.10+ 已安装
- 至少 8GB 内存（推荐 16GB）
- 至少 20GB 可用磁盘空间

### 3.2 安装Docker（如未安装）

#### CentOS/RHEL
```bash
# 使用本地yum源或预下载的rpm包安装
sudo yum install -y docker-ce docker-ce-cli containerd.io
sudo systemctl start docker
sudo systemctl enable docker
```

#### Ubuntu/Debian
```bash
# 使用本地apt源或预下载的deb包安装
sudo apt-get update
sudo apt-get install -y docker.io
sudo systemctl start docker
sudo systemctl enable docker
```

### 3.3 部署步骤

#### 方式1：使用部署脚本（推荐）

```bash
# 1. 进入项目目录
cd /opt/medical-record

# 2. 赋予执行权限
chmod +x scripts/deploy-offline.sh

# 3. 执行部署
./scripts/deploy-offline.sh medical-record-fullstack_1.0.0.tar

# 4. 自定义端口部署
./scripts/deploy-offline.sh -p 8080 -d 9210 medical-record-fullstack_1.0.0.tar

# 5. 调整内存限制（根据服务器配置）
./scripts/deploy-offline.sh -m 16g medical-record-fullstack_1.0.0.tar
```

#### 方式2：手动部署

```bash
# 1. 导入镜像
docker load -i medical-record-fullstack_1.0.0.tar

# 2. 验证镜像
docker images | grep medical-record-fullstack

# 3. 创建目录
mkdir -p logs config logs/nginx

# 4. 启动容器
docker run -d \
    --name medical-record-fullstack \
    --restart always \
    -p 80:80 \
    -p 9210:9210 \
    --memory=12g \
    -v $(pwd)/logs:/app/logs \
    -v $(pwd)/config:/app/config \
    -v $(pwd)/logs/nginx:/var/log/nginx \
    -e JAVA_OPTS="-XX:MaxRAMPercentage=70.0 -XX:+UseG1GC -XX:MaxGCPauseMillis=200" \
    -e SPRING_PROFILES_ACTIVE=default \
    medical-record-fullstack:1.0.0

# 5. 查看日志
docker logs -f medical-record-fullstack
```

#### 方式3：使用Docker Compose

```bash
# 1. 导入镜像
docker load -i medical-record-fullstack_1.0.0.tar

# 2. 使用Docker Compose启动
docker-compose -f docker-compose.fullstack.yml up -d

# 3. 查看状态
docker-compose -f docker-compose.fullstack.yml ps

# 4. 查看日志
docker-compose -f docker-compose.fullstack.yml logs -f
```

## 四、配置说明

### 4.1 环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `JAVA_OPTS` | JVM参数 | `-XX:MaxRAMPercentage=70.0 ...` |
| `SPRING_PROFILES_ACTIVE` | Spring环境 | `default` |
| `SERVER_PORT` | 后端端口 | `9210` |
| `NGINX_PORT` | Nginx端口 | `80` |

### 4.2 数据库配置

通过环境变量配置数据库连接：

```bash
# 主数据库
SPRING_DATASOURCE_DYNAMIC_DATASOURCE_MAINDB_URL=jdbc:sqlserver://host:port;databaseName=DB;encrypt=false;
SPRING_DATASOURCE_DYNAMIC_DATASOURCE_MAINDB_USERNAME=username
SPRING_DATASOURCE_DYNAMIC_DATASOURCE_MAINDB_PASSWORD=password

# 其他数据源（AIDB、BADB、ICDDB、ORDERDB、REPORTDB、EXAMDB）
# 类似配置...
```

### 4.3 端口映射

| 容器端口 | 说明 | 建议映射 |
|----------|------|----------|
| 80 | Nginx前端服务 | 80 或 8080 |
| 9210 | Spring Boot后端 | 9210 |

## 五、验证部署

### 5.1 检查容器状态

```bash
# 查看运行中的容器
docker ps | grep medical-record-fullstack

# 查看容器资源使用
docker stats medical-record-fullstack
```

### 5.2 访问测试

```bash
# 测试前端访问
curl http://localhost/

# 测试后端API健康检查
curl http://localhost:9210/actuator/health

# 测试API代理
curl http://localhost/api/health
```

### 5.3 浏览器访问

- 前端应用：http://服务器IP/
- API文档：http://服务器IP/swagger-ui.html
- 健康检查：http://服务器IP:9210/actuator/health

## 六、运维管理

### 6.1 常用命令

```bash
# 查看日志
docker logs -f medical-record-fullstack

# 查看最后100行日志
docker logs --tail 100 medical-record-fullstack

# 停止服务
docker stop medical-record-fullstack

# 启动服务
docker start medical-record-fullstack

# 重启服务
docker restart medical-record-fullstack

# 进入容器
docker exec -it medical-record-fullstack /bin/bash

# 查看容器详情
docker inspect medical-record-fullstack
```

### 6.2 日志管理

日志文件位置：
- 应用日志：`./logs/medical-record-system.log`
- Nginx访问日志：`./logs/nginx/access.log`
- Nginx错误日志：`./logs/nginx/error.log`

### 6.3 备份与恢复

#### 备份数据
```bash
# 备份日志和配置
tar -czvf medical-record-backup-$(date +%Y%m%d).tar.gz logs/ config/
```

#### 恢复数据
```bash
# 恢复日志和配置
tar -xzvf medical-record-backup-20260324.tar.gz
```

### 6.4 升级部署

```bash
# 1. 停止并删除旧容器
docker stop medical-record-fullstack
docker rm medical-record-fullstack

# 2. 删除旧镜像
docker rmi medical-record-fullstack:1.0.0

# 3. 导入新镜像
docker load -i medical-record-fullstack_2.0.0.tar

# 4. 启动新容器
docker run -d ...（同上）
```

## 七、故障排查

### 7.1 容器无法启动

```bash
# 查看错误日志
docker logs medical-record-fullstack

# 检查端口占用
netstat -tlnp | grep -E '80|9210'

# 检查资源限制
docker inspect medical-record-fullstack | grep -A 10 "Memory"
```

### 7.2 前端无法访问

```bash
# 检查Nginx状态
docker exec medical-record-fullstack nginx -t
docker exec medical-record-fullstack ps aux | grep nginx

# 检查前端文件
docker exec medical-record-fullstack ls -la /usr/share/nginx/html/
```

### 7.3 后端API无法访问

```bash
# 检查Java进程
docker exec medical-record-fullstack ps aux | grep java

# 检查端口监听
docker exec medical-record-fullstack netstat -tlnp | grep 9210

# 查看应用日志
docker exec medical-record-fullstack tail -f /app/logs/medical-record-system.log
```

### 7.4 数据库连接失败

检查数据库配置环境变量是否正确设置，确保离线服务器可以访问数据库服务器。

## 八、安全建议

1. **修改默认端口**：生产环境建议修改默认端口映射
2. **配置防火墙**：限制对容器端口的访问
3. **定期更新**：及时更新基础镜像和依赖
4. **日志审计**：定期检查日志文件
5. **数据备份**：定期备份重要数据和配置

## 九、联系支持

如遇到问题，请收集以下信息：
- 容器日志：`docker logs medical-record-fullstack`
- 容器状态：`docker ps -a`
- 系统资源：`free -h` 和 `df -h`
- 网络状态：`netstat -tlnp`
