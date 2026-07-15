#!/bin/bash
# =============================================================================
# 医疗记录系统 - 全栈Docker镜像构建脚本
# 用于构建包含前端和后端的一体化Docker镜像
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
IMAGE_NAME="medical-record-fullstack"
IMAGE_TAG="1.0.0"
DOCKERFILE="Dockerfile.fullstack"
EXPORT_TAR=false
TAR_FILENAME=""

# 帮助信息
show_help() {
    cat << EOF
医疗记录系统 - 全栈Docker镜像构建脚本

用法: $0 [选项]

选项:
    -n, --name NAME         镜像名称 (默认: medical-record-fullstack)
    -t, --tag TAG           镜像标签 (默认: 1.0.0)
    -e, --export            构建后导出为tar文件
    -f, --filename NAME     导出文件名 (默认: 镜像名_标签.tar)
    -h, --help              显示帮助信息

示例:
    $0                                      # 使用默认配置构建
    $0 -t 2.0.0                             # 指定标签构建
    $0 -e                                   # 构建并导出tar文件
    $0 -n myapp -t v1.0 -e -f myapp.tar    # 自定义名称并导出

EOF
}

# 解析参数
while [[ $# -gt 0 ]]; do
    case $1 in
        -n|--name)
            IMAGE_NAME="$2"
            shift 2
            ;;
        -t|--tag)
            IMAGE_TAG="$2"
            shift 2
            ;;
        -e|--export)
            EXPORT_TAR=true
            shift
            ;;
        -f|--filename)
            TAR_FILENAME="$2"
            shift 2
            ;;
        -h|--help)
            show_help
            exit 0
            ;;
        *)
            log_error "未知参数: $1"
            show_help
            exit 1
            ;;
    esac
done

# 设置默认导出文件名
if [ -z "$TAR_FILENAME" ]; then
    TAR_FILENAME="${IMAGE_NAME}_${IMAGE_TAG}.tar"
fi

# 获取脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

cd "$PROJECT_ROOT"

log_info "=========================================="
log_info "医疗记录系统 - 全栈镜像构建"
log_info "=========================================="
log_info "项目根目录: $PROJECT_ROOT"
log_info "镜像名称: $IMAGE_NAME"
log_info "镜像标签: $IMAGE_TAG"
log_info "Dockerfile: $DOCKERFILE"

# 检查Docker是否安装
log_step "检查Docker环境..."
if ! command -v docker &> /dev/null; then
    log_error "Docker未安装，请先安装Docker"
    exit 1
fi

DOCKER_VERSION=$(docker --version | awk '{print $3}' | sed 's/,//')
log_info "Docker版本: $DOCKER_VERSION"

# 检查Dockerfile是否存在
if [ ! -f "$DOCKERFILE" ]; then
    log_error "Dockerfile不存在: $DOCKERFILE"
    exit 1
fi

# 启用BuildKit以获得更好的构建性能
export DOCKER_BUILDKIT=1

# 构建镜像
log_step "开始构建Docker镜像..."
log_info "这可能需要几分钟时间，请耐心等待..."

docker build \
    --file "$DOCKERFILE" \
    --tag "${IMAGE_NAME}:${IMAGE_TAG}" \
    --tag "${IMAGE_NAME}:latest" \
    --build-arg BUILDKIT_INLINE_CACHE=1 \
    .

if [ $? -eq 0 ]; then
    log_info "=========================================="
    log_info "镜像构建成功!"
    log_info "=========================================="
    log_info "镜像信息:"
    docker images "${IMAGE_NAME}" --format "table {{.Repository}}\t{{.Tag}}\t{{.Size}}\t{{.CreatedAt}}"
else
    log_error "镜像构建失败!"
    exit 1
fi

# 导出tar文件
if [ "$EXPORT_TAR" = true ]; then
    log_step "导出镜像为tar文件..."
    log_info "导出文件: $TAR_FILENAME"
    
    docker save -o "$TAR_FILENAME" "${IMAGE_NAME}:${IMAGE_TAG}"
    
    if [ $? -eq 0 ]; then
        log_info "导出成功!"
        log_info "文件路径: $(pwd)/$TAR_FILENAME"
        log_info "文件大小: $(du -h "$TAR_FILENAME" | cut -f1)"
        
        # 计算MD5校验值
        log_step "计算文件MD5校验值..."
        if command -v md5sum &> /dev/null; then
            md5sum "$TAR_FILENAME" > "${TAR_FILENAME}.md5"
            log_info "MD5校验文件: ${TAR_FILENAME}.md5"
        elif command -v md5 &> /dev/null; then
            md5 "$TAR_FILENAME" > "${TAR_FILENAME}.md5"
            log_info "MD5校验文件: ${TAR_FILENAME}.md5"
        fi
    else
        log_error "导出失败!"
        exit 1
    fi
fi

log_info "=========================================="
log_info "构建流程完成!"
log_info "=========================================="

if [ "$EXPORT_TAR" = true ]; then
    log_info "输出文件:"
    log_info "  - $(pwd)/$TAR_FILENAME"
    log_info "  - $(pwd)/${TAR_FILENAME}.md5 (校验文件)"
fi

log_info ""
log_info "使用以下命令运行容器:"
log_info "  docker run -d -p 80:80 -p 9210:9210 --name medical-record ${IMAGE_NAME}:${IMAGE_TAG}"
log_info ""
log_info "或使用 docker-compose:"
log_info "  docker-compose -f docker-compose.fullstack.yml up -d"
