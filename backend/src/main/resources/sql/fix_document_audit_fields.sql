-- =============================================
-- 修复 document 表缺失的审核相关字段
-- =============================================

USE framework_db;

SELECT '=== 开始修复 document 表 ===' AS step;

-- 1. 检查并添加 audit_comment 字段
SET @col_exists = (
    SELECT COUNT(*) 
    FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'framework_db' 
    AND TABLE_NAME = 'document' 
    AND COLUMN_NAME = 'audit_comment'
);

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `document` ADD COLUMN `audit_comment` TEXT COMMENT ''审核意见（拒绝原因等）'' AFTER `download_count`',
    'SELECT ''audit_comment 字段已存在'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 检查并添加 auditor_id 字段
SET @col_exists = (
    SELECT COUNT(*) 
    FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'framework_db' 
    AND TABLE_NAME = 'document' 
    AND COLUMN_NAME = 'auditor_id'
);

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `document` ADD COLUMN `auditor_id` BIGINT COMMENT ''审核人ID'' AFTER `audit_comment`',
    'SELECT ''auditor_id 字段已存在'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 检查并添加 audit_time 字段
SET @col_exists = (
    SELECT COUNT(*) 
    FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'framework_db' 
    AND TABLE_NAME = 'document' 
    AND COLUMN_NAME = 'audit_time'
);

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `document` ADD COLUMN `audit_time` DATETIME COMMENT ''审核时间'' AFTER `auditor_id`',
    'SELECT ''audit_time 字段已存在'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4. 验证修复结果
SELECT '=== 验证 document 表结构 ===' AS step;
DESCRIBE document;

SELECT '=== 检查关键字段 ===' AS step;
SELECT 
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    COLUMN_COMMENT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'framework_db'
AND TABLE_NAME = 'document'
AND COLUMN_NAME IN ('audit_comment', 'auditor_id', 'audit_time')
ORDER BY ORDINAL_POSITION;

SELECT '=== 修复完成 ===' AS step;
SELECT '现在可以重启后端服务' AS next_step;
