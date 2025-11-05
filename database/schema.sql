-- pgvector数据库架构设计
-- 用于Spring AI RAG应用的向量存储

-- 创建扩展
CREATE EXTENSION IF NOT EXISTS vector;

-- 文档表：存储文档的基本信息和元数据
CREATE TABLE IF NOT EXISTS documents (
    id VARCHAR(255) PRIMARY KEY,
    content TEXT NOT NULL,
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 文档向量表：存储文档的嵌入向量
-- 使用pgvector的vector类型存储向量
CREATE TABLE IF NOT EXISTS document_vectors (
    id VARCHAR(255) PRIMARY KEY,
    document_id VARCHAR(255) NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
    embedding vector(1536), -- 根据实际embedding模型的维度调整（如1536, 384, 768等）
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_document_vector FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE
);

-- 创建索引以加速向量相似度搜索
-- 使用IVFFlat索引（适合大规模数据）
CREATE INDEX IF NOT EXISTS document_vectors_embedding_idx 
ON document_vectors 
USING ivfflat (embedding vector_cosine_ops)
WITH (lists = 100); -- lists参数根据数据量调整：数据量 / 1000

-- 或者使用HNSW索引（适合高维向量，查询速度更快）
-- CREATE INDEX IF NOT EXISTS document_vectors_embedding_hnsw_idx 
-- ON document_vectors 
-- USING hnsw (embedding vector_cosine_ops)
-- WITH (m = 16, ef_construction = 64);

-- 创建文档ID索引
CREATE INDEX IF NOT EXISTS idx_document_vectors_document_id 
ON document_vectors(document_id);

-- 创建文档元数据索引（GIN索引用于JSONB查询）
CREATE INDEX IF NOT EXISTS idx_documents_metadata 
ON documents USING GIN (metadata);

-- 创建更新时间索引
CREATE INDEX IF NOT EXISTS idx_documents_updated_at 
ON documents(updated_at);

-- 创建更新时间触发器函数
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 创建触发器
CREATE TRIGGER update_documents_updated_at
    BEFORE UPDATE ON documents
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 向量相似度搜索函数
-- 使用余弦相似度搜索最相似的文档
CREATE OR REPLACE FUNCTION search_similar_documents(
    query_embedding vector(1536),
    similarity_threshold float DEFAULT 0.7,
    top_k int DEFAULT 5
)
RETURNS TABLE (
    document_id VARCHAR(255),
    content TEXT,
    metadata JSONB,
    similarity float
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        d.id,
        d.content,
        d.metadata,
        1 - (dv.embedding <=> query_embedding) as similarity
    FROM document_vectors dv
    JOIN documents d ON dv.document_id = d.id
    WHERE 1 - (dv.embedding <=> query_embedding) >= similarity_threshold
    ORDER BY dv.embedding <=> query_embedding
    LIMIT top_k;
END;
$$ LANGUAGE plpgsql;

-- 统计信息视图
CREATE OR REPLACE VIEW document_stats AS
SELECT 
    COUNT(DISTINCT d.id) as total_documents,
    COUNT(dv.id) as total_vectors,
    AVG(LENGTH(d.content)) as avg_content_length,
    MAX(d.updated_at) as last_updated
FROM documents d
LEFT JOIN document_vectors dv ON d.id = dv.document_id;

-- 初始化完成提示
DO $$
BEGIN
    RAISE NOTICE 'pgvector数据库架构初始化完成！';
    RAISE NOTICE '表结构：';
    RAISE NOTICE '  - documents: 存储文档内容';
    RAISE NOTICE '  - document_vectors: 存储文档向量';
    RAISE NOTICE '索引：';
    RAISE NOTICE '  - document_vectors_embedding_idx: 向量相似度搜索索引';
    RAISE NOTICE '函数：';
    RAISE NOTICE '  - search_similar_documents: 向量相似度搜索';
END $$;

