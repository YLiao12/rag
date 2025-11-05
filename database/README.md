# pgvector 数据库设计和部署指南

## 数据库架构设计

### 表结构

1. **documents 表**：存储文档基本信息
   - `id`: 文档唯一标识符
   - `content`: 文档内容
   - `metadata`: 文档元数据（JSONB格式）
   - `created_at`: 创建时间
   - `updated_at`: 更新时间

2. **document_vectors 表**：存储文档向量
   - `id`: 向量唯一标识符
   - `document_id`: 关联的文档ID
   - `embedding`: 向量数据（vector类型，维度1536）
   - `created_at`: 创建时间

### 索引设计

- **IVFFlat索引**：用于向量相似度搜索（适合大规模数据）
- **HNSW索引**：高性能向量搜索（可选，查询速度更快但占用更多空间）
- **GIN索引**：用于JSONB元数据查询
- **B-tree索引**：用于文档ID和外键关联

### 函数

- `search_similar_documents()`: 向量相似度搜索函数
- `update_updated_at_column()`: 自动更新时间的触发器函数

## 部署步骤

### 方式1: 使用Docker部署（推荐）

#### 1. 创建Docker Compose文件

```bash
# 创建docker-compose.yml
```

#### 2. 启动数据库

```bash
docker-compose up -d
```

#### 3. 初始化数据库

```bash
# 连接到数据库
docker exec -it rag-postgres psql -U postgres -d rag_db

# 执行schema.sql
\i /path/to/schema.sql
```

### 方式2: 本地安装PostgreSQL + pgvector

#### 1. 安装PostgreSQL

```bash
# Ubuntu/Debian
sudo apt update
sudo apt install postgresql postgresql-contrib

# 启动PostgreSQL服务
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

#### 2. 安装pgvector扩展

```bash
# Ubuntu/Debian
sudo apt install postgresql-15-pgvector  # 根据PostgreSQL版本调整

# 或者从源码编译
git clone --branch v0.5.1 https://github.com/pgvector/pgvector.git
cd pgvector
make
sudo make install
```

#### 3. 创建数据库

```bash
# 切换到postgres用户
sudo -u postgres psql

# 在PostgreSQL命令行中执行
CREATE DATABASE rag_db;
\c rag_db
CREATE EXTENSION IF NOT EXISTS vector;
\q
```

#### 4. 执行初始化脚本

```bash
# 执行schema.sql
psql -U postgres -d rag_db -f database/schema.sql
```

### 方式3: 使用云数据库服务

如果使用云服务（如AWS RDS、Azure Database等），需要：

1. 创建PostgreSQL实例
2. 启用pgvector扩展
3. 执行schema.sql初始化

## 配置说明

### 向量维度

默认向量维度为1536（OpenAI text-embedding-ada-002模型）。
如果使用其他embedding模型，需要调整：

```sql
-- 修改向量维度
ALTER TABLE document_vectors 
ALTER COLUMN embedding TYPE vector(384); -- 例如384维

-- 同时更新函数
ALTER FUNCTION search_similar_documents(vector(384), float, int) 
RETURNS TABLE(...) ...;
```

### 索引优化

#### IVFFlat索引参数

- `lists`: 索引列表数量，建议设置为 `数据量 / 1000`
- 例如：10万条数据，lists = 100

#### HNSW索引参数

- `m`: 每个节点的连接数（默认16，范围2-128）
- `ef_construction`: 构建时的搜索范围（默认64，范围4-1000）

### 性能调优

1. **连接池配置**
   - 建议使用连接池（如HikariCP）
   - 连接数根据应用负载调整

2. **查询优化**
   - 使用预编译语句
   - 合理设置相似度阈值
   - 限制返回结果数量

3. **索引维护**
   - 定期重建索引（大量插入后）
   - 监控索引大小和查询性能

## 验证部署

### 1. 检查pgvector扩展

```sql
SELECT * FROM pg_extension WHERE extname = 'vector';
```

### 2. 检查表结构

```sql
\d documents
\d document_vectors
```

### 3. 测试向量搜索

```sql
-- 插入测试数据
INSERT INTO documents (id, content, metadata) 
VALUES ('test-1', '测试文档内容', '{"title": "测试"}'::jsonb);

INSERT INTO document_vectors (id, document_id, embedding)
VALUES ('vec-1', 'test-1', ARRAY[0.1, 0.2, ...]::vector(1536));

-- 测试搜索
SELECT * FROM search_similar_documents(
    ARRAY[0.1, 0.2, ...]::vector(1536),
    0.7,
    5
);
```

## 备份和恢复

### 备份

```bash
# 备份数据库
pg_dump -U postgres -d rag_db > rag_db_backup.sql

# 备份表结构
pg_dump -U postgres -d rag_db --schema-only > rag_db_schema.sql

# 备份数据
pg_dump -U postgres -d rag_db --data-only > rag_db_data.sql
```

### 恢复

```bash
# 恢复数据库
psql -U postgres -d rag_db < rag_db_backup.sql
```

## 监控和维护

### 监控指标

- 数据库连接数
- 查询响应时间
- 索引使用情况
- 磁盘空间使用

### 维护任务

- 定期VACUUM和ANALYZE
- 监控索引碎片
- 定期备份数据库

## 故障排查

### 常见问题

1. **pgvector扩展未安装**
   ```sql
   CREATE EXTENSION vector;
   ```

2. **向量维度不匹配**
   - 检查embedding模型的输出维度
   - 确保数据库中的向量维度配置一致

3. **索引性能问题**
   - 考虑重建索引
   - 调整索引参数

## 相关资源

- [pgvector官方文档](https://github.com/pgvector/pgvector)
- [PostgreSQL官方文档](https://www.postgresql.org/docs/)
- [Spring AI pgvector集成](https://docs.spring.io/spring-ai/reference/api/vector-store-pgvector.html)

