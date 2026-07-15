#!/bin/bash
# =============================================================================
# 医疗记录系统 - 离线部署脚本
# 用于在离线Linux服务器上导入和运行Docker镜像
# =============================================================================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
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

log_step() {
    echo -e "${BLUE}[STEP]${NC} $1"
}

# 默认配置
TAR_FILE=""
IMAGE_NAME="medical-record-offline"
IMAGE_TAG="1.0.1"
CONTAINER_NAME="medical-record-offline"
HOST_PORT=32001
HOST_DEBUG_PORT=9210
EXTERNAL_PORT=32001
SERVER_PORT=9210
MEMORY_LIMIT="12g"

# 帮助信息
show_help() {
    cat << EOF
医疗记录系统 - 离线部署脚本

用法: $0 [选项] <tar文件路径>

参数:
    tar文件路径              Docker镜像tar文件路径

选项:
    -n, --name NAME         容器名称 (默认: medical-record-fullstack)
    -p, --port PORT         主机端口映射 (默认: 32001)
    -d, --debug-port PORT   调试端口映射 (默认: 9210)
    -e, --external-port PORT 外部访问端口 (默认: 32001)
    -s, --server-port PORT  服务器内部端口 (默认: 9210)
    -m, --memory LIMIT      内存限制 (默认: 12g)
    -h, --help              显示帮助信息

示例:
    $0 medical-record-fullstack_1.0.0.tar
    $0 -n myapp -p 8080 medical-record-fullstack_1.0.0.tar
    $0 -m 16g medical-record-fullstack_1.0.0.tar

EOF
}

# 解析参数
while [[ $# -gt 0 ]]; do
    case $1 in
        -n|--name)
            CONTAINER_NAME="$2"
            shift 2
            ;;
        -p|--port)
            HOST_PORT="$2"
            EXTERNAL_PORT="$2"
            shift 2
            ;;
        -d|--debug-port)
            HOST_DEBUG_PORT="$2"
            SERVER_PORT="$2"
            shift 2
            ;;
        -e|--external-port)
            EXTERNAL_PORT="$2"
            HOST_PORT="$2"
            shift 2
            ;;
        -s|--server-port)
            SERVER_PORT="$2"
            HOST_DEBUG_PORT="$2"
            shift 2
            ;;
        -m|--memory)
            MEMORY_LIMIT="$2"
            shift 2
            ;;
        -h|--help)
            show_help
            exit 0
            ;;
        -*)
            log_error "未知参数: $1"
            show_help
            exit 1
            ;;
        *)
            TAR_FILE="$1"
            shift
            ;;
    esac
done

# 检查tar文件
if [ -z "$TAR_FILE" ]; then
    log_error "请指定tar文件路径"
    show_help
    exit 1
fi

if [ ! -f "$TAR_FILE" ]; then
    log_error "文件不存在: $TAR_FILE"
    exit 1
fi

log_info "=========================================="
log_info "医疗记录系统 - 离线部署"
log_info "=========================================="
log_info "Tar文件: $TAR_FILE"
log_info "容器名称: $CONTAINER_NAME"
log_info "主机端口: $HOST_PORT"
log_info "调试端口: $HOST_DEBUG_PORT"
log_info "外部访问端口: $EXTERNAL_PORT"
log_info "服务器内部端口: $SERVER_PORT"
log_info "内存限制: $MEMORY_LIMIT"

# 检查Docker是否安装
log_step "检查Docker环境..."
if ! command -v docker &> /dev/null; then
    log_error "Docker未安装，请先安装Docker"
    log_info "安装指南: https://docs.docker.com/engine/install/"
    exit 1
fi

DOCKER_VERSION=$(docker --version | awk '{print $3}' | sed 's/,//')
log_info "Docker版本: $DOCKER_VERSION"

# 检查MD5校验文件
MD5_FILE="${TAR_FILE}.md5"
if [ -f "$MD5_FILE" ]; then
    log_step "验证文件完整性..."
    if command -v md5sum &> /dev/null; then
        # 从md5文件中提取校验值和文件名
        EXPECTED_MD5=$(cat "$MD5_FILE" | awk '{print $1}')
        ACTUAL_MD5=$(md5sum "$TAR_FILE" | awk '{print $1}')
        
        if [ "$EXPECTED_MD5" = "$ACTUAL_MD5" ]; then
            log_info "文件校验通过"
            log_info "MD5: $ACTUAL_MD5"
        else
            log_error "文件校验失败，文件可能已损坏"
            log_error "期望: $EXPECTED_MD5"
            log_error "实际: $ACTUAL_MD5"
            exit 1
        fi
    elif command -v md5 &> /dev/null; then
        # macOS的md5命令
        EXPECTED_MD5=$(cat "$MD5_FILE" | awk '{print $1}')
        ACTUAL_MD5=$(md5 -q "$TAR_FILE")
        
        if [ "$EXPECTED_MD5" = "$ACTUAL_MD5" ]; then
            log_info "文件校验通过"
            log_info "MD5: $ACTUAL_MD5"
        else
            log_error "文件校验失败，文件可能已损坏"
            log_error "期望: $EXPECTED_MD5"
            log_error "实际: $ACTUAL_MD5"
            exit 1
        fi
    fi
else
    log_warn "未找到MD5校验文件，跳过校验"
fi

# 导入镜像
log_step "导入Docker镜像..."
docker load -i "$TAR_FILE"

if [ $? -eq 0 ]; then
    log_info "镜像导入成功"
    log_info "镜像列表:"
    docker images | grep "$IMAGE_NAME"
else
    log_error "镜像导入失败"
    exit 1
fi

# 检查是否存在同名容器
log_step "检查现有容器..."
if docker ps -a --format "{{.Names}}" | grep -q "^${CONTAINER_NAME}$"; then
    log_warn "存在同名容器: $CONTAINER_NAME"
    read -p "是否停止并删除现有容器? [y/N]: " confirm
    if [[ $confirm =~ ^[Yy]$ ]]; then
        log_info "停止并删除现有容器..."
        docker stop "$CONTAINER_NAME" 2>/dev/null || true
        docker rm "$CONTAINER_NAME" 2>/dev/null || true
    else
        log_error "部署取消"
        exit 1
    fi
fi

# 创建必要的目录
log_step "创建必要的目录..."
mkdir -p ./logs
mkdir -p ./config
mkdir -p ./logs/nginx

# 启动容器
log_step "启动容器..."
log_info "正在启动 $CONTAINER_NAME ..."

docker run -d \
    --name "$CONTAINER_NAME" \
    --restart always \
    -p "${EXTERNAL_PORT}:80" \
    -p "${SERVER_PORT}:9210" \
    --memory="$MEMORY_LIMIT" \
    -v "$(pwd)/logs:/app/logs" \
    -v "$(pwd)/config:/app/config" \
    -v "$(pwd)/logs/nginx:/var/log/nginx" \
    -e JAVA_OPTS="-XX:MaxRAMPercentage=70.0 -XX:+UseG1GC -Dserver.address=0.0.0.0" \
    -e SPRING_PROFILES_ACTIVE=prod \
    -e EXTERNAL_PORT="${EXTERNAL_PORT}" \
    -e SERVER_PORT="${SERVER_PORT}" \
    "${IMAGE_NAME}:${IMAGE_TAG}"

if [ $? -eq 0 ]; then
    log_info "容器启动成功"
else
    log_error "容器启动失败"
    exit 1
fi

# 等待服务启动
log_step "等待服务启动..."
log_info "预计需要30-60秒..."

for i in {1..30}; do
    sleep 2
    if curl -sf "http://localhost:${SERVER_PORT}/actuator/health" > /dev/null 2>&1; then
        log_info "后端服务已就绪"
        break
    fi
    echo -n "."
done
echo ""

# 检查服务状态
log_step "检查服务状态..."

# 检查后端
if curl -sf "http://localhost:${SERVER_PORT}/actuator/health" > /dev/null 2>&1; then
    log_info "后端服务 (端口 $SERVER_PORT): 运行正常"
else
    log_warn "后端服务 (端口 $SERVER_PORT): 可能仍在启动中"
fi

# 检查前端
if curl -sf "http://localhost:${EXTERNAL_PORT}" > /dev/null 2>&1; then
    log_info "前端服务 (端口 $EXTERNAL_PORT): 运行正常"
else
    log_warn "前端服务 (端口 $EXTERNAL_PORT): 可能仍在启动中"
fi

# 显示容器状态
log_info ""
log_info "容器状态:"
docker ps --filter "name=$CONTAINER_NAME" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

log_info ""
log_info "=========================================="
log_info "部署完成!"
log_info "=========================================="
log_info ""
log_info "访问地址:"
log_info "  前端应用: http://服务器IP:${EXTERNAL_PORT}"
log_info "  后端API:  http://服务器IP:${SERVER_PORT}"
log_info "  健康检查: http://服务器IP:${SERVER_PORT}/actuator/health"
log_info "  API文档:  http://服务器IP:${EXTERNAL_PORT}/swagger-ui.html"
log_info ""
log_info "常用命令:"
log_info "  查看日志:   docker logs -f $CONTAINER_NAME"
log_info "  停止服务:   docker stop $CONTAINER_NAME"
log_info "  启动服务:   docker start $CONTAINER_NAME"
log_info "  重启服务:   docker restart $CONTAINER_NAME"
log_info "  进入容器:   docker exec -it $CONTAINER_NAME /bin/bash"
log_info ""
