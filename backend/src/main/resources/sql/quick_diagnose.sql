-- 快速诊断 document 表结构问题
USE framework_db;

-- 1. 检查 document 表完整结构
SELECT '=== document 表结构 ===' AS info;
DESCRIBE document;

-- 2. 检查是否有数据
SELECT '=== 文档数据统计 ===' AS info;
SELECT 
    COUNT(*) AS total_count,
    SUM(CASE WHEN deleted = 0 THEN 1 ELSE 0 END) AS active_count,
    SUM(CASE WHEN deleted = 1 THEN 1 ELSE 0 END) AS deleted_count
FROM document;

-- 3. 检查 status 字段的值分布
SELECT '=== 文档状态分布 ===' AS info;
SELECT status, COUNT(*) as count FROM document WHERE deleted = 0 GROUP BY status;

-- 4. 检查 author_id 是否有 NULL 值
SELECT '=== author_id 为 NULL 的文档 ===' AS info;
SELECT id, title, author_id, author_name, status FROM document WHERE author_id IS NULL AND deleted = 0;

-- 5. 模拟后端查询（Dashboard 的请求）
SELECT '=== 模拟 Dashboard 查询 ===' AS info;
SELECT * FROM document 
WHERE deleted = 0
AND (status = 'approved' OR author_id = 1)  -- 假设当前用户ID为1
ORDER BY create_time DESC 
LIMIT 5;

-- 6. 检查所有必需的字段是否存在
SELECT '=== 检查必需字段 ===' AS info;
SELECT 
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'framework_db'
AND TABLE_NAME = 'document'
AND COLUMN_NAME IN ('id', 'title', 'status', 'author_id', 'deleted', 'create_time')
ORDER BY ORDINAL_POSITION;
