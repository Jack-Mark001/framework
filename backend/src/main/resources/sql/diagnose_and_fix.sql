-- =============================================
-- 数据库完整诊断与修复脚本
-- 执行此脚本可以自动检测并修复常见问题
-- =============================================

USE framework_db;

-- =============================================
-- 第一步：检查并修复 user 表
-- =============================================

-- 检查 user 表是否有 deleted 字段
SELECT '=== 检查 user 表结构 ===' AS step;

-- 如果 deleted 字段不存在，则添加
SET @col_exists = (
    SELECT COUNT(*) 
    FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'framework_db' 
    AND TABLE_NAME = 'user' 
    AND COLUMN_NAME = 'deleted'
);

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `user` ADD COLUMN `deleted` TINYINT DEFAULT 0 COMMENT ''逻辑删除: 0-未删除, 1-已删除'' AFTER `last_password_change`',
    'SELECT ''deleted 字段已存在'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 deleted 索引
SET @idx_exists = (
    SELECT COUNT(*) 
    FROM information_schema.STATISTICS 
    WHERE TABLE_SCHEMA = 'framework_db' 
    AND TABLE_NAME = 'user' 
    AND INDEX_NAME = 'idx_deleted'
);

SET @sql = IF(@idx_exists = 0,
    'ALTER TABLE `user` ADD INDEX `idx_deleted` (`deleted`)',
    'SELECT ''deleted 索引已存在'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- =============================================
-- 第二步：检查并修复 document 表
-- =============================================

SELECT '=== 检查 document 表结构 ===' AS step;

-- 检查 folder_id 字段
SET @col_exists = (
    SELECT COUNT(*) 
    FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'framework_db' 
    AND TABLE_NAME = 'document' 
    AND COLUMN_NAME = 'folder_id'
);

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `document` ADD COLUMN `folder_id` BIGINT DEFAULT NULL COMMENT ''所属文件夹ID'' AFTER `category`',
    'SELECT ''folder_id 字段已存在'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 folder_id 索引
SET @idx_exists = (
    SELECT COUNT(*) 
    FROM information_schema.STATISTICS 
    WHERE TABLE_SCHEMA = 'framework_db' 
    AND TABLE_NAME = 'document' 
    AND INDEX_NAME = 'idx_folder'
);

SET @sql = IF(@idx_exists = 0,
    'ALTER TABLE `document` ADD INDEX `idx_folder` (`folder_id`)',
    'SELECT ''folder_id 索引已存在'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- =============================================
-- 第三步：检查并创建所有必需的表
-- =============================================

SELECT '=== 检查必需的表 ===' AS step;

-- 创建 document_content 表（如果不存在）
CREATE TABLE IF NOT EXISTS `document_content` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `content` LONGTEXT COMMENT '文档内容（HTML格式）',
  `version` INT DEFAULT 1 COMMENT '版本号',
  `last_editor_id` BIGINT COMMENT '最后编辑者ID',
  `last_editor_name` VARCHAR(50) COMMENT '最后编辑者姓名',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_document` (`document_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档内容表';

-- 创建 document_access_log 表（如果不存在）
CREATE TABLE IF NOT EXISTS `document_access_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `user_id` BIGINT COMMENT '用户ID',
  `user_name` VARCHAR(50) COMMENT '用户姓名',
  `action` VARCHAR(20) NOT NULL COMMENT '操作类型：view-查看，download-下载，edit-编辑',
  `ip_address` VARCHAR(50) COMMENT 'IP地址',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_document` (`document_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档访问记录表';

-- 创建 folder 表（如果不存在）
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

-- 创建 audit_record 表（如果不存在）
CREATE TABLE IF NOT EXISTS `audit_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `auditor_id` BIGINT COMMENT '审核人ID',
  `auditor_name` VARCHAR(50) COMMENT '审核人姓名',
  `action` VARCHAR(20) NOT NULL COMMENT '审核动作：submit-提交，approve-通过，reject-拒绝',
  `comment` TEXT COMMENT '审核意见',
  `before_status` VARCHAR(20) COMMENT '审核前状态',
  `after_status` VARCHAR(20) COMMENT '审核后状态',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_document` (`document_id`),
  KEY `idx_auditor` (`auditor_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核记录表';

-- 创建 collaboration_session 表（如果不存在）
CREATE TABLE IF NOT EXISTS `collaboration_session` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `session_id` VARCHAR(100) NOT NULL COMMENT '会话ID',
  `cursor_position` INT DEFAULT 0 COMMENT '光标位置',
  `last_active_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后活跃时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_document` (`document_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='协作文档会话表';

-- 创建 discussion_topic 表（如果不存在）
CREATE TABLE IF NOT EXISTS `discussion_topic` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `document_id` BIGINT DEFAULT NULL COMMENT '关联文档ID，NULL=不关联文档（自由讨论）',
  `document_name` VARCHAR(200) DEFAULT NULL COMMENT '关联文档标题缓存',
  `topic_kind` VARCHAR(32) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN=自由讨论，DOCUMENT_ANCHOR=文档评论区系统主题',
  `title` VARCHAR(200) NOT NULL COMMENT '主题标题',
  `content` TEXT COMMENT '主题内容',
  `author_id` BIGINT NOT NULL COMMENT '作者ID',
  `author_name` VARCHAR(50) DEFAULT NULL COMMENT '作者名称',
  `reply_count` INT DEFAULT 0 COMMENT '回复数',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `pinned` TINYINT DEFAULT 0 COMMENT '是否置顶: 0-否, 1-是',
  `locked` TINYINT DEFAULT 0 COMMENT '是否锁定: 0-否, 1-是',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-否, 1-是',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_document` (`document_id`),
  KEY `idx_topic_kind` (`topic_kind`),
  KEY `idx_author` (`author_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='讨论主题表';

-- 创建 comment 表（如果不存在）
CREATE TABLE IF NOT EXISTS `comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `topic_id` BIGINT NOT NULL COMMENT '主题ID',
  `document_id` BIGINT DEFAULT NULL COMMENT '文档评论时冗余文档ID，便于按文档筛选',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `author_id` BIGINT NOT NULL COMMENT '作者ID',
  `author_name` VARCHAR(50) DEFAULT NULL COMMENT '作者名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID, 0表示顶级评论',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-否, 1-是',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_topic` (`topic_id`),
  KEY `idx_comment_document` (`document_id`),
  KEY `idx_author` (`author_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- 创建 operation_log 表（如果不存在）
CREATE TABLE IF NOT EXISTS `operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT COMMENT '用户ID',
  `user_name` VARCHAR(50) COMMENT '用户姓名',
  `operation_type` VARCHAR(50) COMMENT '操作类型',
  `module` VARCHAR(50) COMMENT '模块',
  `target_id` BIGINT COMMENT '目标ID',
  `target_name` VARCHAR(200) COMMENT '目标名称',
  `description` VARCHAR(500) COMMENT '操作描述',
  `request_method` VARCHAR(10) COMMENT '请求方法',
  `request_url` VARCHAR(500) COMMENT '请求URL',
  `ip_address` VARCHAR(50) COMMENT 'IP地址',
  `user_agent` VARCHAR(500) COMMENT '用户代理',
  `execution_time` BIGINT COMMENT '执行时间(ms)',
  `status` TINYINT COMMENT '状态：0-失败，1-成功',
  `error_message` TEXT COMMENT '错误信息',
  `extra_data` TEXT COMMENT '额外数据（JSON格式）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_operation_type` (`operation_type`),
  KEY `idx_module` (`module`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 创建 system_basic_settings 表（如果不存在）
CREATE TABLE IF NOT EXISTS `system_basic_settings` (
  `id` INT NOT NULL PRIMARY KEY COMMENT '固定为 1',
  `system_name` VARCHAR(200) NOT NULL DEFAULT '文档管理系统' COMMENT '系统名称',
  `logo_url` VARCHAR(512) DEFAULT NULL COMMENT 'Logo URL',
  `notice` TEXT COMMENT '系统公告',
  `maintenance_mode` TINYINT NOT NULL DEFAULT 0 COMMENT '维护模式 0/1',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  CONSTRAINT `chk_system_basic_singleton` CHECK (`id` = 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统基础设置（单行）';

-- 插入默认系统设置（如果不存在）
INSERT IGNORE INTO `system_basic_settings` (`id`, `system_name`, `logo_url`, `notice`, `maintenance_mode`)
VALUES (1, '文档管理系统', NULL, '', 0);

-- =============================================
-- 第四步：检查并插入测试数据
-- =============================================

SELECT '=== 检查测试数据 ===' AS step;

-- 检查是否有管理员账号
SET @admin_exists = (
    SELECT COUNT(*) 
    FROM `user` 
    WHERE username = 'admin' AND deleted = 0
);

SET @sql = IF(@admin_exists = 0,
    'INSERT INTO `user` (`username`, `password`, `email`, `phone`, `role`, `status`, `deleted`) VALUES (''admin'', ''e10adc3949ba59abbe56e057f20f883e'', ''admin@example.com'', ''13800138000'', ''admin'', 1, 0)',
    'SELECT ''管理员账号已存在'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查是否有普通用户账号
SET @user_exists = (
    SELECT COUNT(*) 
    FROM `user` 
    WHERE username = 'user1' AND deleted = 0
);

SET @sql = IF(@user_exists = 0,
    'INSERT INTO `user` (`username`, `password`, `email`, `phone`, `role`, `status`, `deleted`) VALUES (''user1'', ''e10adc3949ba59abbe56e057f20f883e'', ''user1@example.com'', ''13800138001'', ''user'', 1, 0)',
    'SELECT ''普通用户账号已存在'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- =============================================
-- 第五步：最终验证
-- =============================================

SELECT '=== 最终验证 ===' AS step;

-- 显示所有表
SELECT '所有表列表:' AS info;
SHOW TABLES;

-- 显示 user 表结构
SELECT 'user 表结构:' AS info;
DESCRIBE `user`;

-- 显示 document 表结构
SELECT 'document 表结构:' AS info;
DESCRIBE `document`;

-- 显示用户数据
SELECT '用户数据:' AS info;
SELECT id, username, role, status, deleted FROM `user` WHERE deleted = 0;

-- 显示文档数量
SELECT '文档统计:' AS info;
SELECT COUNT(*) AS total_documents FROM `document` WHERE deleted = 0;

SELECT '=== 数据库修复完成 ===' AS step;
SELECT '现在可以重启后端服务并尝试登录' AS next_step;

