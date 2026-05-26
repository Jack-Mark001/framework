-- 若首页 / Dashboard 请求 /api/document/page、/api/stats/user-stats 返回 500，
-- 多半是数据库缺少 folder 表或 document.folder_id 字段（实体与脚本不一致）。
-- 在 framework_db 上执行本脚本；下方 ALTER 已做成「不存在才执行」，可重复运行。

USE framework_db;

-- 仅当 document.folder_id 尚不存在时添加列（避免 1060 Duplicate column）
SET @col_exists := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'document'
    AND COLUMN_NAME = 'folder_id'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `document` ADD COLUMN `folder_id` BIGINT DEFAULT NULL COMMENT ''所属文件夹ID'' AFTER `category`',
  'SELECT ''folder_id 已存在，跳过 ADD COLUMN'' AS patch_note'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 仅当 idx_folder 尚不存在时添加索引（避免重复索引名报错）
SET @idx_exists := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'document'
    AND INDEX_NAME = 'idx_folder'
);
SET @sql2 := IF(@idx_exists = 0,
  'ALTER TABLE `document` ADD KEY `idx_folder` (`folder_id`)',
  'SELECT ''idx_folder 已存在，跳过 ADD KEY'' AS patch_note'
);
PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

CREATE TABLE IF NOT EXISTS `folder` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '文件夹名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父文件夹ID，0表示根目录',
  `owner_id` BIGINT NOT NULL COMMENT '所有者ID',
  `owner_name` VARCHAR(50) COMMENT '所有者姓名',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `sort_order` INT DEFAULT 0 COMMENT '排序顺序',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_owner` (`owner_id`),
  KEY `idx_parent` (`parent_id`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件夹表';
