#!/bin/bash

# pgvector数据库部署脚本

set -e

echo "=========================================="
echo "pgvector数据库部署脚本"
echo "=========================================="

# 颜色定义
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo -e "${RED}错误: 未找到Docker，请先安装Docker${NC}"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo -e "${RED}错误: 未找到docker-compose，请先安装docker-compose${NC}"
    exit 1
fi

echo -e "${GREEN}Docker环境检查通过${NC}"

# 检查是否在项目根目录
if [ ! -f "docker-compose.yml" ]; then
    echo -e "${RED}错误: 请在项目根目录执行此脚本${NC}"
    exit 1
fi

# 读取配置
read -p "数据库密码 [postgres]: " DB_PASSWORD
DB_PASSWORD=${DB_PASSWORD:-postgres}

read -p "数据库端口 [5432]: " DB_PORT
DB_PORT=${DB_PORT:-5432}

read -p "是否启动pgAdmin管理界面? [y/N]: " START_PGADMIN
START_PGADMIN=${START_PGADMIN:-N}

# 更新docker-compose.yml中的密码
if [ "$DB_PASSWORD" != "postgres" ]; then
    echo "更新docker-compose.yml中的数据库密码..."
    sed -i "s/POSTGRES_PASSWORD: postgres/POSTGRES_PASSWORD: $DB_PASSWORD/" docker-compose.yml
fi

# 如果不启动pgAdmin，注释掉相关配置
if [ "$START_PGADMIN" != "y" ] && [ "$START_PGADMIN" != "Y" ]; then
    echo "禁用pgAdmin服务..."
    sed -i '/pgadmin:/,$d' docker-compose.yml
fi

# 启动数据库
echo ""
echo -e "${YELLOW}正在启动PostgreSQL数据库...${NC}"
docker-compose up -d postgres

# 等待数据库就绪
echo "等待数据库就绪..."
timeout=30
counter=0
while ! docker exec rag-postgres pg_isready -U postgres > /dev/null 2>&1; do
    sleep 1
    counter=$((counter + 1))
    if [ $counter -ge $timeout ]; then
        echo -e "${RED}错误: 数据库启动超时${NC}"
        exit 1
    fi
done

echo -e "${GREEN}数据库启动成功！${NC}"

# 检查pgvector扩展
echo ""
echo "检查pgvector扩展..."
if docker exec rag-postgres psql -U postgres -d rag_db -c "SELECT * FROM pg_extension WHERE extname = 'vector';" | grep -q vector; then
    echo -e "${GREEN}pgvector扩展已安装${NC}"
else
    echo -e "${YELLOW}安装pgvector扩展...${NC}"
    docker exec rag-postgres psql -U postgres -d rag_db -c "CREATE EXTENSION IF NOT EXISTS vector;"
fi

# 执行初始化脚本
echo ""
echo "执行数据库初始化脚本..."
if docker exec -i rag-postgres psql -U postgres -d rag_db < database/schema.sql; then
    echo -e "${GREEN}数据库初始化完成！${NC}"
else
    echo -e "${YELLOW}警告: 初始化脚本可能已执行过${NC}"
fi

# 显示连接信息
echo ""
echo "=========================================="
echo -e "${GREEN}部署完成！${NC}"
echo "=========================================="
echo "数据库连接信息："
echo "  主机: localhost"
echo "  端口: $DB_PORT"
echo "  数据库: rag_db"
echo "  用户名: postgres"
echo "  密码: $DB_PASSWORD"
echo ""
echo "连接命令："
echo "  psql -h localhost -p $DB_PORT -U postgres -d rag_db"
echo ""
echo "Docker命令："
echo "  查看日志: docker-compose logs -f postgres"
echo "  停止服务: docker-compose down"
echo "  重启服务: docker-compose restart postgres"
echo ""

if [ "$START_PGADMIN" = "y" ] || [ "$START_PGADMIN" = "Y" ]; then
    echo "pgAdmin管理界面："
    echo "  URL: http://localhost:5050"
    echo "  邮箱: admin@example.com"
    echo "  密码: admin"
    echo ""
fi

