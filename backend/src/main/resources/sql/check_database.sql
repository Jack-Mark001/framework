-- =============================================
-- 数据库健康检查脚本
-- =============================================

USE framework_db;

-- 1. 检查所有表是否存在
SELECT '=== 表存在性检查 ===' AS check_item;
SELECT 
    table_name,
    table_rows,
    data_length,
    index_length,
    create_time,
    update_time
FROM information_schema.tables 
WHERE table_schema = 'framework_db'
ORDER BY table_name;

-- 2. 检查各表数据量
SELECT '=== 各表数据量统计 ===' AS check_item;

SELECT 'user' AS table_name, COUNT(*) AS record_count FROM user
UNION ALL
SELECT 'document', COUNT(*) FROM document
UNION ALL
SELECT 'folder', COUNT(*) FROM folder
UNION ALL
SELECT 'document_content', COUNT(*) FROM document_content
UNION ALL
SELECT 'audit_record', COUNT(*) FROM audit_record
UNION ALL
SELECT 'collaboration_session', COUNT(*) FROM collaboration_session
UNION ALL
SELECT 'discussion_topic', COUNT(*) FROM discussion_topic
UNION ALL
SELECT 'comment', COUNT(*) FROM comment
UNION ALL
SELECT 'document_access_log', COUNT(*) FROM document_access_log;

-- 3. 检查文档表的状态分布
SELECT '=== 文档状态分布 ===' AS check_item;
SELECT 
    status,
    COUNT(*) AS count
FROM document
WHERE deleted = 0
GROUP BY status;

-- 4. 检查用户的文档数量
SELECT '=== 用户文档统计 ===' AS check_item;
SELECT 
    author_id,
    author_name,
    COUNT(*) AS document_count,
    SUM(view_count) AS total_views,
    SUM(download_count) AS total_downloads
FROM document
WHERE deleted = 0
GROUP BY author_id, author_name
ORDER BY document_count DESC;

-- 5. 检查外键约束
SELECT '=== 外键约束检查 ===' AS check_item;
SELECT 
    TABLE_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'framework_db'
AND REFERENCED_TABLE_NAME IS NOT NULL;

-- 6. 检查索引
SELECT '=== 索引检查 ===' AS check_item;
SELECT 
    TABLE_NAME,
    INDEX_NAME,
    COLUMN_NAME,
    SEQ_IN_INDEX
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'framework_db'
ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;

-- 7. 检查最近创建的文档
SELECT '=== 最近5个文档 ===' AS check_item;
SELECT 
    id,
    title,
    author_name,
    status,
    view_count,
    download_count,
    create_time
FROM document
WHERE deleted = 0
ORDER BY create_time DESC
LIMIT 5;

SELECT '=== 检查完成 ===' AS check_item;
