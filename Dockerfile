# 1. 基础镜像
FROM swr.cn-north-4.myhuaweicloud.com/ddn-k8s/docker.io/openjdk:17-slim

# 2. 设置工作目录
WORKDIR /app

# 3. 复制 JAR 文件
COPY target/medical-record-system.jar app.jar

# -----------------------------------------------------------
# 【修复版】自动修复 TLS 1.0/1.1 禁用问题
# 修正了 sed 语法错误，并适配动态路径
# -----------------------------------------------------------
RUN set -eux; \
    # 1. 动态查找 java.security 路径 (兼容不同 OpenJDK 镜像)
    SEC_FILE=$(find /usr -name "java.security" -path "*/security/*" | head -n1); \
    if [ -z "$SEC_FILE" ]; then echo "ERROR: java.security not found"; exit 1; fi; \
    \
    echo "Found java.security at: $SEC_FILE"; \
    \
    # 2. 备份
    cp "$SEC_FILE" "$SEC_FILE.bak"; \
    \
    # 3. 执行替换 (修复了语法错误：确保格式为 s/原/新/g)
    # 移除 TLSv1, (带逗号)
    sed -i 's/TLSv1,//g' "$SEC_FILE"; \
    # 移除 TLSv1.1, (带逗号)
    sed -i 's/TLSv1.1,//g' "$SEC_FILE"; \
    # 移除 ,TLSv1 (前导逗号)
    sed -i 's/,TLSv1//g' "$SEC_FILE"; \
    # 移除 ,TLSv1.1 (前导逗号)
    sed -i 's/,TLSv1.1//g' "$SEC_FILE"; \
    # 移除 TLSv1<空格> (带空格) -> 注意这里补全了分隔符 s/TLSv1 //g
    sed -i 's/TLSv1 //g' "$SEC_FILE"; \
    # 移除 TLSv1.1<空格> (带空格)
    sed -i 's/TLSv1.1 //g' "$SEC_FILE"; \
    # 移除行首的 TLSv1,
    sed -i 's/^TLSv1,//g' "$SEC_FILE"; \
    # 移除行首的 TLSv1.1,
    sed -i 's/^TLSv1.1,//g' "$SEC_FILE"; \
    \
    # 4. 验证结果
    echo "--- Modified jdk.tls.disabledAlgorithms ---"; \
    grep "jdk.tls.disabledAlgorithms" "$SEC_FILE"; \
    \
    # 5. 最终检查：如果还包含 TLSv1 (但不包含 TLSv1.2 或 TLSv1.3)，则失败
    # 使用 grep -v 排除掉 TLSv1.2 和 TLSv1.3 的匹配干扰
    if grep "TLSv1" "$SEC_FILE" | grep -v "TLSv1\." > /dev/null 2>&1 || \
       grep "TLSv1\.1" "$SEC_FILE" > /dev/null 2>&1; then \
       echo "ERROR: TLSv1 or TLSv1.1 still present in disabledAlgorithms!"; \
       exit 1; \
    fi; \
    echo "SUCCESS: TLSv1 and TLSv1.1 restrictions removed.";
# -----------------------------------------------------------

# 4. 构建参数（可在构建时覆盖）
ARG SERVER_PORT=9201

# 5. 配置默认环境变量（生产环境）
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70.0 -XX:+UseG1GC -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/app/logs/heapdump.hprof"
ENV SPRING_PROFILES_ACTIVE=prod
ENV SERVER_PORT=${SERVER_PORT}

# 6. 暴露端口
EXPOSE ${SERVER_PORT}

# 7. 启动命令
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
