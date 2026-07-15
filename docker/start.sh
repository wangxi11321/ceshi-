#!/bin/bash
# =============================================================================
# 医疗记录系统 - 全栈容器启动脚本
# 同时启动Nginx前端服务和Spring Boot后端服务
# =============================================================================

set -e

echo "=========================================="
echo "医疗记录系统 - 全栈服务启动"
echo "=========================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 设置默认值
export JAVA_OPTS="${JAVA_OPTS:--XX:MaxRAMPercentage=70.0 -XX:+UseG1GC}"
export SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-default}"
export SERVER_PORT="${SERVER_PORT:-9210}"

# 创建必要的目录
log_info "创建必要的目录..."
mkdir -p /app/logs
mkdir -p /var/log/nginx
mkdir -p /var/cache/nginx
mkdir -p /var/run

# 检查JAR文件
if [ ! -f /app/app.jar ]; then
    log_error "JAR文件不存在: /app/app.jar"
    exit 1
fi

# 检查环境变量
log_info "检查环境变量..."
log_info "JAVA_OPTS: ${JAVA_OPTS}"
log_info "SPRING_PROFILES_ACTIVE: ${SPRING_PROFILES_ACTIVE}"
log_info "SERVER_PORT: ${SERVER_PORT}"

# 启动Nginx（后台运行）
log_info "启动 Nginx 服务..."
nginx -t 2>&1 || true

# 启动Nginx
nginx 2>&1 || log_warn "Nginx 启动可能有问题，继续启动Java应用..."

# 简单检查Nginx是否启动（通过检查端口）
sleep 2
if curl -s http://localhost:80 > /dev/null 2>&1 || curl -s http://localhost:32001 > /dev/null 2>&1; then
    log_info "Nginx 启动成功"
else
    log_warn "Nginx 可能未正常启动，但继续启动Java应用..."
fi

# 启动Spring Boot应用
log_info "启动 Spring Boot 后端服务..."
log_info "应用端口: ${SERVER_PORT}"

# 使用exec启动Java应用，使其成为PID 1的进程
exec java \
    ${JAVA_OPTS} \
    -Dserver.port=${SERVER_PORT} \
    -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE} \
    -Djava.security.egd=file:/dev/./urandom \
    -jar /app/app.jar
