-- 创建数据库
CREATE DATABASE IF NOT EXISTS framework_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE framework_db;

-- 创建用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `role` VARCHAR(20) DEFAULT 'user' COMMENT '角色：admin-管理员，user-普通用户',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `password_reset_token` VARCHAR(100) DEFAULT NULL COMMENT '密码重置令牌',
  `password_reset_expire` DATETIME DEFAULT NULL COMMENT '密码重置令牌过期时间',
  `last_password_change` DATETIME DEFAULT NULL COMMENT '最后密码修改时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

INSERT INTO `user` (`username`, `password`, `email`, `phone`, `role`, `status`) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', 'admin@example.com', '13800138000', 'admin', 1),
('user1', 'e10adc3949ba59abbe56e057f20f883e', 'user1@example.com', '13800138001', 'user', 1),
('user2', 'e10adc3949ba59abbe56e057f20f883e', 'user2@example.com', '13800138002', 'user', 0);

-- 创建文档表
CREATE TABLE IF NOT EXISTS `document` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(200) NOT NULL COMMENT '文档标题',
  `description` TEXT COMMENT '文档描述',
  `file_name` VARCHAR(200) NOT NULL COMMENT '文件原始名称',
  `file_path` VARCHAR(500) NOT NULL COMMENT '文件存储路径',
  `file_size` BIGINT DEFAULT 0 COMMENT '文件大小（字节）',
  `file_type` VARCHAR(100) COMMENT '文件类型',
  `category` VARCHAR(50) DEFAULT 'other' COMMENT '文档分类：tech-技术文档，product-产品文档，meeting-会议记录，other-其他',
  `folder_id` BIGINT DEFAULT NULL COMMENT '所属文件夹ID',
  `status` VARCHAR(20) DEFAULT 'draft' COMMENT '文档状态：draft-草稿，pending-待审核，approved-已通过，rejected-已拒绝，archived-已归档',
  `author_id` BIGINT COMMENT '作者ID',
  `author_name` VARCHAR(50) COMMENT '作者姓名',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `download_count` INT DEFAULT 0 COMMENT '下载量',
  `audit_comment` TEXT COMMENT '审核意见',
  `auditor_id` BIGINT COMMENT '审核人ID',
  `audit_time` DATETIME COMMENT '审核时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_author` (`author_id`),
  KEY `idx_category` (`category`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_folder` (`folder_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档表';

-- 文档在线正文（GET/POST /api/document/content 依赖；缺少此表会导致在线阅读接口 500）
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

-- 文件夹表（统计接口 /api/stats/user-stats 等依赖）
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

-- 创建审核记录表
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

-- 文档访问记录（数据分析 /api/analytics/* 依赖）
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
