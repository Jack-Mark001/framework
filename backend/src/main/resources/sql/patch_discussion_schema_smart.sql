-- =============================================================================
-- 讨论区表结构智能修复脚本（安全版）
-- =============================================================================
-- 此脚本会先检查字段是否存在，再决定是否执行修改
-- 可以安全地重复执行，不会产生错误
-- =============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

USE framework_db;

-- ============================================
-- 修复 comment 表
-- ============================================

SELECT '===== 开始修复 comment 表 =====' AS step;

-- 1. 检查并重命名 user_id -> author_id
SET @col_exists := (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'comment'
      AND COLUMN_NAME = 'user_id'
);

SET @sql := IF(@col_exists > 0,
    'ALTER TABLE `comment` CHANGE COLUMN `user_id` `author_id` BIGINT NOT NULL COMMENT ''作者ID''',
    'SELECT ''✓ comment.user_id 不存在（可能已重命名为 author_id）'' AS note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 检查并重命名 user_name -> author_name
SET @col_exists := (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'comment'
      AND COLUMN_NAME = 'user_name'
);

SET @sql := IF(@col_exists > 0,
    'ALTER TABLE `comment` CHANGE COLUMN `user_name` `author_name` VARCHAR(50) DEFAULT NULL COMMENT ''作者名称''',
    'SELECT ''✓ comment.user_name 不存在（可能已重命名为 author_name）'' AS note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 添加 document_id 字段（如果不存在）
SET @col_exists := (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'comment'
      AND COLUMN_NAME = 'document_id'
);

SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `comment` ADD COLUMN `document_id` BIGINT DEFAULT NULL COMMENT ''文档评论时冗余文档ID'' AFTER `topic_id`',
    'SELECT ''✓ comment.document_id 已存在'' AS note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4. 添加 like_count 字段（如果不存在）
SET @col_exists := (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'comment'
      AND COLUMN_NAME = 'like_count'
);

SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `comment` ADD COLUMN `like_count` INT DEFAULT 0 COMMENT ''点赞数'' AFTER `parent_id`',
    'SELECT ''✓ comment.like_count 已存在'' AS note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;


-- ============================================
-- 修复 discussion_topic 表
-- ============================================

SELECT '===== 开始修复 discussion_topic 表 =====' AS step;

-- 1. 检查并重命名 creator_id -> author_id
SET @col_exists := (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'discussion_topic'
      AND COLUMN_NAME = 'creator_id'
);

SET @sql := IF(@col_exists > 0,
    'ALTER TABLE `discussion_topic` CHANGE COLUMN `creator_id` `author_id` BIGINT NOT NULL COMMENT ''作者ID''',
    'SELECT ''✓ discussion_topic.creator_id 不存在（可能已重命名为 author_id）'' AS note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 检查并重命名 creator_name -> author_name
SET @col_exists := (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'discussion_topic'
      AND COLUMN_NAME = 'creator_name'
);

SET @sql := IF(@col_exists > 0,
    'ALTER TABLE `discussion_topic` CHANGE COLUMN `creator_name` `author_name` VARCHAR(50) DEFAULT NULL COMMENT ''作者名称''',
    'SELECT ''✓ discussion_topic.creator_name 不存在（可能已重命名为 author_name）'' AS note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 修改 document_id 允许NULL
SET @col_nullable := (
    SELECT IS_NULLABLE FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'discussion_topic'
      AND COLUMN_NAME = 'document_id'
);

SET @sql := IF(@col_nullable = 'NO',
    'ALTER TABLE `discussion_topic` MODIFY COLUMN `document_id` BIGINT DEFAULT NULL COMMENT ''关联文档ID，NULL=不关联文档''',
    'SELECT ''✓ discussion_topic.document_id 已允许NULL'' AS note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4. 添加 document_name 字段（如果不存在）
SET @col_exists := (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'discussion_topic'
      AND COLUMN_NAME = 'document_name'
);

SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `discussion_topic` ADD COLUMN `document_name` VARCHAR(200) DEFAULT NULL COMMENT ''关联文档标题缓存'' AFTER `document_id`',
    'SELECT ''✓ discussion_topic.document_name 已存在'' AS note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 5. 添加 topic_kind 字段（如果不存在）
SET @col_exists := (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'discussion_topic'
      AND COLUMN_NAME = 'topic_kind'
);

SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `discussion_topic` ADD COLUMN `topic_kind` VARCHAR(32) NOT NULL DEFAULT ''OPEN'' COMMENT ''OPEN=自由讨论，DOCUMENT_ANCHOR=文档评论区系统主题'' AFTER `document_name`',
    'SELECT ''✓ discussion_topic.topic_kind 已存在'' AS note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 6. 添加 content 字段（如果不存在）
SET @col_exists := (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'discussion_topic'
      AND COLUMN_NAME = 'content'
);

SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `discussion_topic` ADD COLUMN `content` TEXT COMMENT ''主题内容'' AFTER `title`',
    'SELECT ''✓ discussion_topic.content 已存在'' AS note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 7. 添加 pinned 字段（如果不存在）
SET @col_exists := (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'discussion_topic'
      AND COLUMN_NAME = 'pinned'
);

SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `discussion_topic` ADD COLUMN `pinned` TINYINT DEFAULT 0 COMMENT ''是否置顶: 0-否, 1-是'' AFTER `reply_count`',
    'SELECT ''✓ discussion_topic.pinned 已存在'' AS note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 8. 添加 locked 字段（如果不存在）
SET @col_exists := (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'discussion_topic'
      AND COLUMN_NAME = 'locked'
);

SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `discussion_topic` ADD COLUMN `locked` TINYINT DEFAULT 0 COMMENT ''是否锁定: 0-否, 1-是'' AFTER `pinned`',
    'SELECT ''✓ discussion_topic.locked 已存在'' AS note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;


-- ============================================
-- 验证修复结果
-- ============================================

SELECT '===== 验证修复结果 =====' AS step;

SELECT '----- comment 表结构 -----' AS info;
DESCRIBE comment;

SELECT '----- discussion_topic 表结构 -----' AS info;
DESCRIBE discussion_topic;

SELECT '===== 修复完成！=====' AS result;
SELECT '请重启后端服务使更改生效' AS reminder;

SET FOREIGN_KEY_CHECKS = 1;
