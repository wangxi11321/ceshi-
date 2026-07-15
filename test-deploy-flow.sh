#!/bin/bash

# 测试部署脚本执行流程

echo "测试部署脚本执行流程..."
echo "===================================="

# 模拟部署脚本的执行过程
TAR_FILE="medical-record-offline_1.0.1.tar"
IMAGE_NAME="medical-record-offline"
IMAGE_TAG="1.0.1"
CONTAINER_NAME="medical-record-offline"
EXTERNAL_PORT=8080
SERVER_PORT=9090
MEMORY_LIMIT="12g"

# 模拟检查tar文件
echo "1. 检查tar文件..."
if [ ! -f "$TAR_FILE" ]; then
    echo "  错误: 文件不存在: $TAR_FILE"
    echo "  这可能是导致脚本提前退出的原因"
else
    echo "  成功: 文件存在"
fi

# 模拟检查Docker
echo "\n2. 检查Docker环境..."
if ! command -v docker &> /dev/null; then
    echo "  错误: Docker未安装"
else
    echo "  成功: Docker已安装"
fi

# 模拟导入镜像
echo "\n3. 导入Docker镜像..."
docker images | grep "$IMAGE_NAME"
if [ $? -eq 0 ]; then
    echo "  成功: 镜像已存在"
else
    echo "  警告: 镜像不存在，需要导入"
fi

# 模拟检查现有容器
echo "\n4. 检查现有容器..."
docker ps -a --format "{{.Names}}" | grep -q "^${CONTAINER_NAME}$"
if [ $? -eq 0 ]; then
    echo "  警告: 存在同名容器"
else
    echo "  成功: 无同名容器"
fi

# 模拟创建目录
echo "\n5. 创建必要的目录..."
mkdir -p ./logs ./config ./logs/nginx
echo "  成功: 目录创建完成"

# 模拟启动容器
echo "\n6. 启动容器..."
echo "  执行命令: docker run -d --name \"$CONTAINER_NAME\" --restart always -p \"${EXTERNAL_PORT}:80\" -p \"${SERVER_PORT}:9210\" --memory=\"$MEMORY_LIMIT\" -v \"$(pwd)/logs:/app/logs\" -v \"$(pwd)/config:/app/config\" -v \"$(pwd)/logs/nginx:/var/log/nginx\" -e JAVA_OPTS=\"-XX:MaxRAMPercentage=70.0 -XX:+UseG1GC -Dserver.address=0.0.0.0\" -e SPRING_PROFILES_ACTIVE=prod -e EXTERNAL_PORT=\"${EXTERNAL_PORT}\" -e SERVER_PORT=\"${SERVER_PORT}\" \"${IMAGE_NAME}:${IMAGE_TAG}\""

# 检查脚本的镜像名称设置
echo "\n7. 检查脚本配置..."
echo "  脚本中的IMAGE_NAME: medical-record-fullstack"
echo "  实际镜像名称: medical-record-offline"
if [ "medical-record-fullstack" != "medical-record-offline" ]; then
    echo "  错误: 镜像名称不匹配！这可能是导致脚本失败的原因"
fi

echo "\n测试完成！"
