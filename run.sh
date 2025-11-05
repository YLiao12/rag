#!/bin/bash

# Spring AI RAG 应用启动脚本

echo "=========================================="
echo "Spring AI RAG 应用启动脚本"
echo "=========================================="

# 检查Java版本
if ! command -v java &> /dev/null; then
    echo "错误: 未找到Java，请先安装JDK 17或更高版本"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | sed '/^1\./s///' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "错误: Java版本过低，需要JDK 17或更高版本"
    exit 1
fi

echo "Java版本: $(java -version 2>&1 | head -n 1)"

# 检查Maven
if ! command -v mvn &> /dev/null; then
    echo "错误: 未找到Maven，请先安装Maven 3.6或更高版本"
    exit 1
fi

echo "Maven版本: $(mvn -version | head -n 1)"
echo ""

# 构建项目
echo "正在构建项目..."
mvn clean install -DskipTests

if [ $? -ne 0 ]; then
    echo "错误: 项目构建失败"
    exit 1
fi

echo ""
echo "项目构建成功！"
echo ""

# 启动应用
echo "正在启动应用..."
echo "应用将在 http://localhost:8080 启动"
echo "按 Ctrl+C 停止应用"
echo ""

mvn spring-boot:run

