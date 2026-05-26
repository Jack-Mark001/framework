-- 修复 audit_record 表缺少 before_status 和 after_status 字段的问题
-- 执行时间：2026-05-14
-- 问题：提交审核时报错 "Unknown column 'before_status' in 'field list'"

USE framework_db;

-- 检查并添加 before_status 字段
SET @col_exists := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'audit_record'
    AND COLUMN_NAME = 'before_status'
);

SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `audit_record` ADD COLUMN `before_status` VARCHAR(20) DEFAULT NULL COMMENT ''审核前状态'' AFTER `comment`',
  'SELECT ''before_status 字段已存在，跳过添加'' AS patch_note'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 after_status 字段
SET @col_exists := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'audit_record'
    AND COLUMN_NAME = 'after_status'
);

SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `audit_record` ADD COLUMN `after_status` VARCHAR(20) DEFAULT NULL COMMENT ''审核后状态'' AFTER `before_status`',
  'SELECT ''after_status 字段已存在，跳过添加'' AS patch_note'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 验证字段是否添加成功
SELECT 
  COLUMN_NAME,
  COLUMN_TYPE,
  IS_NULLABLE,
  COLUMN_DEFAULT,
  COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'audit_record'
  AND COLUMN_NAME IN ('before_status', 'after_status')
ORDER BY ORDINAL_POSITION;

-- 显示 audit_record 表的完整结构
DESCRIBE audit_record;
