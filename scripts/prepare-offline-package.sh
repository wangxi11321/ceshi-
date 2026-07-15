#!/bin/bash
# =============================================================================
# 医疗记录系统 - 离线部署包准备脚本
# 在联网环境执行，准备可在离线服务器部署的完整包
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
OUTPUT_DIR="./offline-package"
PACKAGE_NAME="medical-record-offline"
VERSION="1.0.1"
SKIP_BUILD=false
EXTERNAL_PORT=32001
SERVER_PORT=9210

# 帮助信息
show_help() {
    cat << EOF
医疗记录系统 - 离线部署包准备脚本

用法: $0 [选项]

选项:
    -o, --output DIR        输出目录 (默认: ./offline-package)
    -n, --name NAME         包名称 (默认: medical-record-offline)
    -v, --version VERSION   版本号 (默认: 1.0.0)
    -e, --external-port PORT 外部访问端口 (默认: 32001)
    -s, --server-port PORT  服务器内部端口 (默认: 9210)
    -b, --skip-build        跳过构建，使用已有产物
    -h, --help              显示帮助信息

示例:
    $0                                      # 完整构建并打包
    $0 -s                                   # 使用已有产物打包
    $0 -v 2.0.0 -o /tmp/package             # 指定版本和输出目录

EOF
}

# 解析参数
while [[ $# -gt 0 ]]; do
    case $1 in
        -o|--output)
            OUTPUT_DIR="$2"
            shift 2
            ;;
        -n|--name)
            PACKAGE_NAME="$2"
            shift 2
            ;;
        -v|--version)
            VERSION="$2"
            shift 2
            ;;
        -e|--external-port)
            EXTERNAL_PORT="$2"
            shift 2
            ;;
        -s|--server-port)
            SERVER_PORT="$2"
            shift 2
            ;;
        -b|--skip-build)
            SKIP_BUILD=true
            shift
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

# 获取脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

cd "$PROJECT_ROOT"

log_info "=========================================="
log_info "医疗记录系统 - 离线部署包准备"
log_info "=========================================="
log_info "项目根目录: $PROJECT_ROOT"
log_info "输出目录: $OUTPUT_DIR"
log_info "包名称: $PACKAGE_NAME"
log_info "版本: $VERSION"
log_info "外部访问端口: $EXTERNAL_PORT"
log_info "服务器内部端口: $SERVER_PORT"
log_info "跳过构建: $SKIP_BUILD"

# 检查必要文件
log_step "检查必要文件..."

if [ ! -f "Dockerfile.offline" ]; then
    log_error "Dockerfile.offline 不存在"
    exit 1
fi

if [ ! -d "medical-record-frontend" ]; then
    log_error "medical-record-frontend 目录不存在"
    exit 1
fi

if [ ! -d "docker" ]; then
    log_error "docker 目录不存在"
    exit 1
fi

# 构建前端
if [ "$SKIP_BUILD" = false ]; then
    log_step "构建前端应用..."
    
    cd medical-record-frontend
    
    # 检查pnpm
    if ! command -v pnpm &> /dev/null; then
        log_error "pnpm未安装，请先安装pnpm"
        exit 1
    fi
    
    # 安装依赖
    log_info "安装前端依赖..."
    pnpm install --frozen-lockfile
    
    # 构建（跳过类型检查）
    log_info "构建前端产物..."
    VITE_API_BASE_URL=/api npx vite build --mode production
    
    cd "$PROJECT_ROOT"
    
    # 构建后端
    log_step "构建后端应用..."
    
    if ! command -v mvn &> /dev/null; then
        log_error "Maven未安装，请先安装Maven"
        exit 1
    fi
    
    mvn clean package -DskipTests -q
    
    if [ ! -f "target/medical-record-system.jar" ]; then
        log_error "后端构建失败，JAR文件不存在"
        exit 1
    fi
    
    # JAR文件名（pom.xml中finalName配置为无版本号）
    JAR_FILE="target/medical-record-system.jar"
    log_info "JAR文件: $JAR_FILE"
    
    log_info "前后端构建完成"
else
    log_warn "跳过构建，使用已有产物"
    
    # 检查产物是否存在
    if [ ! -d "medical-record-frontend/dist" ]; then
        log_error "前端产物不存在: medical-record-frontend/dist"
        exit 1
    fi
    
    JAR_FILE=$(ls target/medical-record-system*.jar 2>/dev/null | head -1)
    if [ -z "$JAR_FILE" ]; then
        log_error "后端产物不存在: target/medical-record-system*.jar"
        exit 1
    fi
    log_info "使用JAR文件: $JAR_FILE"
fi

# 创建输出目录
log_step "创建输出目录..."
mkdir -p "$OUTPUT_DIR"
PACKAGE_DIR="$OUTPUT_DIR/${PACKAGE_NAME}-${VERSION}"
mkdir -p "$PACKAGE_DIR"

# 复制必要文件
log_step "复制部署文件..."

# 1. Dockerfile
cp Dockerfile.offline "$PACKAGE_DIR/"

# 2. 前端产物
mkdir -p "$PACKAGE_DIR/medical-record-frontend/dist"
cp -r medical-record-frontend/dist/* "$PACKAGE_DIR/medical-record-frontend/dist/"

# 3. 后端JAR
mkdir -p "$PACKAGE_DIR/target"
JAR_FILE=$(ls target/medical-record-system*.jar | head -1)
cp "$JAR_FILE" "$PACKAGE_DIR/target/"

# 4. Docker配置
cp -r docker "$PACKAGE_DIR/"

# 5. 部署脚本
cp scripts/deploy-offline.sh "$PACKAGE_DIR/"
chmod +x "$PACKAGE_DIR/deploy-offline.sh"

# 6. 部署文档
cp docs/deployment/DEPLOY_OFFLINE.md "$PACKAGE_DIR/"

# 7. Docker Compose配置
cp docker-compose.fullstack.yml "$PACKAGE_DIR/"

log_info "文件复制完成"

# 构建Docker镜像
log_step "构建Docker镜像..."

cd "$PACKAGE_DIR"

docker build -f Dockerfile.offline -t "${PACKAGE_NAME}:${VERSION}" -t "${PACKAGE_NAME}:latest" .

if [ $? -eq 0 ]; then
    log_info "镜像构建成功"
else
    log_error "镜像构建失败"
    exit 1
fi

# 导出镜像
log_step "导出Docker镜像..."

cd "$PROJECT_ROOT"

TAR_FILE="${PACKAGE_DIR}/${PACKAGE_NAME}_${VERSION}.tar"
docker save -o "$TAR_FILE" "${PACKAGE_NAME}:${VERSION}"

if [ $? -eq 0 ]; then
    log_info "镜像导出成功"
    log_info "文件大小: $(du -h "$TAR_FILE" | cut -f1)"
else
    log_error "镜像导出失败"
    exit 1
fi

# 生成MD5校验文件
log_step "生成MD5校验文件..."

if command -v md5sum &> /dev/null; then
    md5sum "$TAR_FILE" > "${TAR_FILE}.md5"
    log_info "MD5校验文件生成成功"
elif command -v md5 &> /dev/null; then
    md5 "$TAR_FILE" > "${TAR_FILE}.md5"
    log_info "MD5校验文件生成成功"
else
    log_warn "未找到md5sum或md5命令，跳过MD5校验文件生成"
fi

# 创建README
log_step "创建部署说明..."

cat > "$PACKAGE_DIR/README.txt" << EOF
================================================================================
医疗记录系统 - 离线部署包
版本: ${VERSION}
生成时间: $(date '+%Y-%m-%d %H:%M:%S')
================================================================================

【目录说明】
- ${PACKAGE_NAME}_${VERSION}.tar      Docker镜像文件
- ${PACKAGE_NAME}_${VERSION}.tar.md5  MD5校验文件
- docker/                             Nginx配置文件
- medical-record-frontend/dist/       前端构建产物
- target/                             后端JAR文件
- deploy-offline.sh                   部署脚本
- docker-compose.fullstack.yml        Docker Compose配置
- DEPLOY_OFFLINE.md                   详细部署文档

【快速部署】

1. 将本目录复制到离线服务器

2. 执行部署脚本:
   ./deploy-offline.sh ${PACKAGE_NAME}_${VERSION}.tar

3. 或使用Docker Compose:
   docker load -i ${PACKAGE_NAME}_${VERSION}.tar
   docker-compose -f docker-compose.fullstack.yml up -d

【访问地址】
- 前端应用: http://服务器IP:${EXTERNAL_PORT}/
- API文档:  http://服务器IP:${EXTERNAL_PORT}/swagger-ui.html
- 健康检查: http://服务器IP:${SERVER_PORT}/actuator/health

【详细说明】
请参考 DEPLOY_OFFLINE.md 文件

================================================================================
EOF

# 打包整个部署包
log_step "打包部署包..."

cd "$OUTPUT_DIR"
FINAL_PACKAGE="${PACKAGE_NAME}-${VERSION}.tar.gz"
tar -czvf "$FINAL_PACKAGE" "${PACKAGE_NAME}-${VERSION}"

if [ $? -eq 0 ]; then
    log_info "部署包打包成功"
    log_info "文件路径: $(pwd)/$FINAL_PACKAGE"
    log_info "文件大小: $(du -h "$FINAL_PACKAGE" | cut -f1)"
else
    log_error "打包失败"
    exit 1
fi

# 生成最终MD5
if command -v md5sum &> /dev/null; then
    md5sum "$FINAL_PACKAGE" > "${FINAL_PACKAGE}.md5"
    log_info "最终MD5校验文件: ${FINAL_PACKAGE}.md5"
fi

log_info ""
log_info "=========================================="
log_info "离线部署包准备完成!"
log_info "=========================================="
log_info ""
log_info "输出文件:"
log_info "  - $(cd "$OUTPUT_DIR" && pwd)/$FINAL_PACKAGE"
log_info "  - $(cd "$OUTPUT_DIR" && pwd)/${FINAL_PACKAGE}.md5"
log_info ""
log_info "部署步骤:"
log_info "  1. 将 $FINAL_PACKAGE 传输到离线服务器"
log_info "  2. 解压: tar -xzvf $FINAL_PACKAGE"
log_info "  3. 进入目录: cd ${PACKAGE_NAME}-${VERSION}"
log_info "  4. 执行部署: ./deploy-offline.sh ${PACKAGE_NAME}_${VERSION}.tar"
log_info ""
