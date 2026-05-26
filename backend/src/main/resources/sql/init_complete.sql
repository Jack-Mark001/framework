-- =============================================
-- 完整的数据库初始化脚本（包含外键约束）
-- =============================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 用户表
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `role` VARCHAR(20) DEFAULT 'user' COMMENT '角色: admin/user',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 1-正常, 0-禁用',
  `password_reset_token` VARCHAR(100) DEFAULT NULL COMMENT '密码重置令牌',
  `password_reset_expire` DATETIME DEFAULT NULL COMMENT '密码重置令牌过期时间',
  `last_password_change` DATETIME DEFAULT NULL COMMENT '最后密码修改时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------
-- 2. 文件夹表
-- ----------------------------
DROP TABLE IF EXISTS `folder`;
CREATE TABLE `folder` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL COMMENT '文件夹名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父文件夹ID, 0表示根目录',
  `owner_id` BIGINT NOT NULL COMMENT '所有者ID',
  `owner_name` VARCHAR(50) DEFAULT NULL COMMENT '所有者名称',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `sort_order` INT DEFAULT 0 COMMENT '排序顺序',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_owner_parent` (`owner_id`, `parent_id`),
  KEY `idx_name` (`name`(100)),
  KEY `idx_deleted` (`deleted`),
  CONSTRAINT `fk_folder_owner` FOREIGN KEY (`owner_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件夹表';

-- ----------------------------
-- 3. 文档表
-- ----------------------------
DROP TABLE IF EXISTS `document`;
CREATE TABLE `document` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(200) NOT NULL COMMENT '文档标题',
  `description` TEXT COMMENT '文档描述',
  `file_name` VARCHAR(255) NOT NULL COMMENT '文件名',
  `file_path` VARCHAR(500) NOT NULL COMMENT '文件路径',
  `file_type` VARCHAR(100) DEFAULT NULL COMMENT '文件类型(MIME)',
  `file_size` BIGINT DEFAULT 0 COMMENT '文件大小(字节)',
  `category` VARCHAR(50) DEFAULT NULL COMMENT '分类',
  `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签, 逗号分隔',
  `author_id` BIGINT NOT NULL COMMENT '作者ID',
  `author_name` VARCHAR(50) DEFAULT NULL COMMENT '作者名称',
  `folder_id` BIGINT DEFAULT NULL COMMENT '所属文件夹ID',
  `status` VARCHAR(20) DEFAULT 'draft' COMMENT '状态: draft/pending/approved/rejected/archived',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `download_count` INT DEFAULT 0 COMMENT '下载量',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
  `delete_time` DATETIME DEFAULT NULL COMMENT '删除时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_author` (`author_id`),
  KEY `idx_status` (`status`),
  KEY `idx_title` (`title`(100)),
  KEY `idx_author_status` (`author_id`, `status`),
  KEY `idx_category` (`category`(50)),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_update_time` (`update_time`),
  KEY `idx_folder` (`folder_id`),
  KEY `idx_deleted` (`deleted`),
  CONSTRAINT `fk_document_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_document_folder` FOREIGN KEY (`folder_id`) REFERENCES `folder` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档表';

-- ----------------------------
-- 4. 文档内容表
-- ----------------------------
DROP TABLE IF EXISTS `document_content`;
CREATE TABLE `document_content` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `content` LONGTEXT COMMENT '文档内容',
  `version` INT DEFAULT 1 COMMENT '版本号',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_document` (`document_id`),
  KEY `idx_version` (`version`),
  CONSTRAINT `fk_content_document` FOREIGN KEY (`document_id`) REFERENCES `document` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档内容表';

-- ----------------------------
-- 5. 审核记录表
-- ----------------------------
DROP TABLE IF EXISTS `audit_record`;
CREATE TABLE `audit_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `auditor_id` BIGINT NOT NULL COMMENT '审核人ID',
  `auditor_name` VARCHAR(50) DEFAULT NULL COMMENT '审核人名称',
  `action` VARCHAR(20) NOT NULL COMMENT '操作: approve/reject',
  `comment` TEXT COMMENT '审核意见',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '审核时间',
  PRIMARY KEY (`id`),
  KEY `idx_document` (`document_id`),
  KEY `idx_auditor` (`auditor_id`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_audit_document` FOREIGN KEY (`document_id`) REFERENCES `document` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_audit_auditor` FOREIGN KEY (`auditor_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审核记录表';

-- ----------------------------
-- 6. 协作文档会话表
-- ----------------------------
DROP TABLE IF EXISTS `collaboration_session`;
CREATE TABLE `collaboration_session` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `session_id` VARCHAR(100) NOT NULL COMMENT '会话ID',
  `cursor_position` INT DEFAULT 0 COMMENT '光标位置',
  `last_active_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后活跃时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_document` (`document_id`),
  KEY `idx_user` (`user_id`),
  CONSTRAINT `fk_collab_document` FOREIGN KEY (`document_id`) REFERENCES `document` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_collab_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='协作文档会话表';

-- ----------------------------
-- 7. 讨论主题表
-- ----------------------------
DROP TABLE IF EXISTS `discussion_topic`;
CREATE TABLE `discussion_topic` (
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
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_topic_document` FOREIGN KEY (`document_id`) REFERENCES `document` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_topic_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='讨论主题表';

-- ----------------------------
-- 8. 评论表
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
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
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_comment_topic` FOREIGN KEY (`topic_id`) REFERENCES `discussion_topic` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_comment_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- ----------------------------
-- 9. 文档访问日志表
-- ----------------------------
DROP TABLE IF EXISTS `document_access_log`;
CREATE TABLE `document_access_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `action_type` VARCHAR(20) NOT NULL COMMENT '操作类型: view/download/edit',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '用户代理',
  `access_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '访问时间',
  PRIMARY KEY (`id`),
  KEY `idx_document` (`document_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_access_time` (`access_time`),
  KEY `idx_action_type` (`action_type`(20)),
  CONSTRAINT `fk_log_document` FOREIGN KEY (`document_id`) REFERENCES `document` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_log_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档访问日志表';

-- ----------------------------
-- 10. 系统基础设置（单例行 id=1）
-- ----------------------------
DROP TABLE IF EXISTS `system_basic_settings`;
CREATE TABLE `system_basic_settings` (
  `id` INT NOT NULL PRIMARY KEY COMMENT '固定为 1',
  `system_name` VARCHAR(200) NOT NULL DEFAULT '文档管理系统' COMMENT '系统名称',
  `logo_url` VARCHAR(512) DEFAULT NULL COMMENT 'Logo URL',
  `notice` TEXT COMMENT '系统公告',
  `maintenance_mode` TINYINT NOT NULL DEFAULT 0 COMMENT '维护模式 0/1',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  CONSTRAINT `chk_system_basic_singleton` CHECK (`id` = 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统基础设置（单行）';

INSERT INTO `system_basic_settings` (`id`, `system_name`, `logo_url`, `notice`, `maintenance_mode`)
VALUES (1, '文档管理系统', NULL, '', 0);

SET FOREIGN_KEY_CHECKS = 1;

