#!/bin/bash

echo "=== 医疗记录系统部署脚本 ==="

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo "错误: Docker未安装，请先安装Docker"
    exit 1
 fi

# 检查docker-compose是否安装
if ! command -v docker-compose &> /dev/null; then
    echo "错误: docker-compose未安装，请先安装docker-compose"
    exit 1
fi

echo "1. 构建Docker镜像..."
docker-compose build

if [ $? -ne 0 ]; then
    echo "错误: 镜像构建失败"
    exit 1
fi

echo "2. 启动容器..."
docker-compose up -d

if [ $? -ne 0 ]; then
    echo "错误: 容器启动失败"
    exit 1
fi

echo "3. 检查服务状态..."
sleep 10

docker ps | grep medical-record-system

if [ $? -ne 0 ]; then
    echo "错误: 服务未正常启动"
    exit 1
fi

echo "4. 查看服务日志..."
docker logs medical-record-system --tail 50

echo "=== 部署完成 ==="
echo "服务已启动，访问地址: http://localhost:9201"
echo "健康检查地址: http://localhost:9201/actuator/health"
