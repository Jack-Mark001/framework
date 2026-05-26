-- =============================================================================
-- 检查 discussion_topic 和 comment 表的当前结构
-- =============================================================================

USE framework_db;

-- 查看 comment 表结构
SELECT '===== comment 表结构 =====' AS info;
DESCRIBE comment;

-- 查看 discussion_topic 表结构
SELECT '===== discussion_topic 表结构 =====' AS info;
DESCRIBE discussion_topic;

-- 检查 comment 表是否有 author_id 或 user_id
SELECT 
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'comment'
  AND COLUMN_NAME IN ('user_id', 'author_id')
ORDER BY ORDINAL_POSITION;

-- 检查 discussion_topic 表是否有 creator_id 或 author_id
SELECT 
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'discussion_topic'
  AND COLUMN_NAME IN ('creator_id', 'author_id')
ORDER BY ORDINAL_POSITION;

-- 显示所有列
SELECT '===== comment 表所有列 =====' AS info;
SELECT COLUMN_NAME, COLUMN_TYPE, COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'comment'
ORDER BY ORDINAL_POSITION;

SELECT '===== discussion_topic 表所有列 =====' AS info;
SELECT COLUMN_NAME, COLUMN_TYPE, COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'discussion_topic'
ORDER BY ORDINAL_POSITION;
