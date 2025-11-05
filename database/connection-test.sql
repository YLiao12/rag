-- 数据库连接测试脚本

-- 1. 测试pgvector扩展
SELECT 
    extname as extension_name,
    extversion as version
FROM pg_extension 
WHERE extname = 'vector';

-- 2. 测试表是否存在
SELECT 
    table_name,
    table_type
FROM information_schema.tables 
WHERE table_schema = 'public' 
AND table_name IN ('documents', 'document_vectors');

-- 3. 测试向量类型
SELECT 
    typname as type_name,
    typlen as type_length
FROM pg_type 
WHERE typname = 'vector';

-- 4. 测试函数
SELECT 
    routine_name,
    routine_type
FROM information_schema.routines 
WHERE routine_schema = 'public' 
AND routine_name = 'search_similar_documents';

-- 5. 插入测试数据
INSERT INTO documents (id, content, metadata) 
VALUES (
    'test-' || extract(epoch from now())::text,
    '这是一个测试文档，用于验证数据库功能。',
    '{"title": "测试文档", "source": "测试", "type": "test"}'::jsonb
) ON CONFLICT (id) DO NOTHING;

-- 6. 插入测试向量（1536维零向量）
INSERT INTO document_vectors (id, document_id, embedding)
SELECT 
    'vec-' || extract(epoch from now())::text,
    d.id,
    array_fill(0.0, ARRAY[1536])::vector(1536)
FROM documents d
WHERE d.content LIKE '这是一个测试文档%'
LIMIT 1
ON CONFLICT (id) DO NOTHING;

-- 7. 测试向量相似度搜索
SELECT * FROM search_similar_documents(
    array_fill(0.0, ARRAY[1536])::vector(1536),
    0.0,
    5
);

-- 8. 查看统计信息
SELECT * FROM document_stats;

-- 9. 清理测试数据（可选）
-- DELETE FROM document_vectors WHERE document_id LIKE 'test-%';
-- DELETE FROM documents WHERE id LIKE 'test-%';

