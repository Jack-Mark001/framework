-- =============================================
-- 新功能模块数据库脚本
-- 包含：权限管理、操作日志、消息系统、用户资料扩展、AI功能相关表
-- =============================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

USE framework_db;

-- ----------------------------
-- 1. 用户资料扩展表
-- ----------------------------
DROP TABLE IF EXISTS `user_profile`;
CREATE TABLE `user_profile` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `gender` TINYINT DEFAULT 0 COMMENT '性别: 0-未知, 1-男, 2-女',
  `birthday` DATE DEFAULT NULL COMMENT '生日',
  `department` VARCHAR(100) DEFAULT NULL COMMENT '部门',
  `position` VARCHAR(100) DEFAULT NULL COMMENT '职位',
  `bio` TEXT COMMENT '个人简介',
  `phone_verified` TINYINT DEFAULT 0 COMMENT '手机是否验证: 0-否, 1-是',
  `email_verified` TINYINT DEFAULT 0 COMMENT '邮箱是否验证: 0-否, 1-是',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user` (`user_id`),
  CONSTRAINT `fk_profile_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户资料扩展表';

-- ----------------------------
-- 2. 文档权限表（文档级权限）
-- ----------------------------
DROP TABLE IF EXISTS `document_permission`;
CREATE TABLE `document_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `permission_type` VARCHAR(20) NOT NULL COMMENT '权限类型: read-只读, write-读写, admin-管理员',
  `granted_by` BIGINT COMMENT '授权人ID',
  `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间，NULL表示永久',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_document_user` (`document_id`, `user_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_expire` (`expire_time`),
  CONSTRAINT `fk_perm_document` FOREIGN KEY (`document_id`) REFERENCES `document` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_perm_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_perm_granted_by` FOREIGN KEY (`granted_by`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档权限表';

-- ----------------------------
-- 3. 文件夹权限表（文件夹级权限）
-- ----------------------------
DROP TABLE IF EXISTS `folder_permission`;
CREATE TABLE `folder_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `folder_id` BIGINT NOT NULL COMMENT '文件夹ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `permission_type` VARCHAR(20) NOT NULL COMMENT '权限类型: read-只读, write-读写, admin-管理员',
  `granted_by` BIGINT COMMENT '授权人ID',
  `inheritable` TINYINT DEFAULT 1 COMMENT '是否可继承: 0-否, 1-是（子文件夹和文档继承此权限）',
  `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间，NULL表示永久',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_folder_user` (`folder_id`, `user_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_expire` (`expire_time`),
  CONSTRAINT `fk_folder_perm_folder` FOREIGN KEY (`folder_id`) REFERENCES `folder` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_folder_perm_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_folder_perm_granted_by` FOREIGN KEY (`granted_by`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件夹权限表';

-- ----------------------------
-- 4. 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '操作用户ID',
  `user_name` VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
  `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型: LOGIN/LOGOUT/UPLOAD/DELETE/UPDATE/SHARE/PERMISSION_CHANGE等',
  `module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块: DOCUMENT/FOLDER/USER/SYSTEM等',
  `target_id` BIGINT DEFAULT NULL COMMENT '目标对象ID（文档ID、用户ID等）',
  `target_name` VARCHAR(200) DEFAULT NULL COMMENT '目标对象名称',
  `description` TEXT COMMENT '操作描述',
  `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方法: GET/POST/PUT/DELETE',
  `request_url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '用户代理',
  `execution_time` INT DEFAULT NULL COMMENT '执行时间（毫秒）',
  `status` TINYINT DEFAULT 1 COMMENT '操作状态: 1-成功, 0-失败',
  `error_message` TEXT COMMENT '错误信息（失败时）',
  `extra_data` JSON DEFAULT NULL COMMENT '额外数据（JSON格式）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_type` (`operation_type`(50)),
  KEY `idx_module` (`module`(50)),
  KEY `idx_target` (`target_id`),
  KEY `idx_time` (`create_time`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_op_log_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ----------------------------
-- 5. 站内消息表
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `sender_id` BIGINT DEFAULT NULL COMMENT '发送者ID，NULL表示系统消息',
  `sender_name` VARCHAR(50) DEFAULT NULL COMMENT '发送者名称',
  `receiver_id` BIGINT NOT NULL COMMENT '接收者ID',
  `message_type` VARCHAR(50) NOT NULL COMMENT '消息类型: AUDIT_RESULT-审核结果, COLLAB_INVITE-协作邀请, COMMENT_NOTIFY-评论提醒, SYSTEM-系统通知',
  `title` VARCHAR(200) NOT NULL COMMENT '消息标题',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `related_id` BIGINT DEFAULT NULL COMMENT '关联对象ID（文档ID、评论ID等）',
  `related_type` VARCHAR(50) DEFAULT NULL COMMENT '关联对象类型: DOCUMENT/COMMENT/COLLAB等',
  `is_read` TINYINT DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
  `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
  `priority` TINYINT DEFAULT 0 COMMENT '优先级: 0-普通, 1-重要, 2-紧急',
  `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间，NULL表示不过期',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_receiver` (`receiver_id`),
  KEY `idx_sender` (`sender_id`),
  KEY `idx_type` (`message_type`(50)),
  KEY `idx_read` (`is_read`),
  KEY `idx_time` (`create_time`),
  KEY `idx_receiver_read` (`receiver_id`, `is_read`),
  CONSTRAINT `fk_msg_receiver` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_msg_sender` FOREIGN KEY (`sender_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='站内消息表';

-- ----------------------------
-- 6. 文档摘要表（AI生成）
-- ----------------------------
DROP TABLE IF EXISTS `document_summary`;
CREATE TABLE `document_summary` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `summary_text` TEXT COMMENT '摘要内容',
  `keywords` VARCHAR(500) DEFAULT NULL COMMENT '关键词，逗号分隔',
  `algorithm_version` VARCHAR(50) DEFAULT NULL COMMENT '算法版本',
  `confidence_score` DECIMAL(5,4) DEFAULT NULL COMMENT '置信度分数 0-1',
  `generated_by` VARCHAR(50) DEFAULT 'manual' COMMENT '生成方式: manual-手动, ai-auto-自动AI, ai-manual-手动触发AI',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_document` (`document_id`),
  KEY `idx_keywords` (`keywords`(100)),
  CONSTRAINT `fk_summary_document` FOREIGN KEY (`document_id`) REFERENCES `document` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档摘要表';

-- ----------------------------
-- 7. 文档指纹表（用于重复检测）
-- ----------------------------
DROP TABLE IF EXISTS `document_fingerprint`;
CREATE TABLE `document_fingerprint` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `file_hash` VARCHAR(128) NOT NULL COMMENT '文件哈希值（MD5/SHA256）',
  `content_hash` VARCHAR(128) DEFAULT NULL COMMENT '内容哈希值（文本提取后）',
  `file_size` BIGINT NOT NULL COMMENT '文件大小',
  `similarity_threshold` DECIMAL(5,4) DEFAULT 0.85 COMMENT '相似度阈值',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_document` (`document_id`),
  KEY `idx_file_hash` (`file_hash`),
  KEY `idx_content_hash` (`content_hash`),
  KEY `idx_size` (`file_size`),
  CONSTRAINT `fk_fingerprint_document` FOREIGN KEY (`document_id`) REFERENCES `document` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档指纹表';

-- ----------------------------
-- 8. OCR文本表（图片/PDF文字识别）
-- ----------------------------
DROP TABLE IF EXISTS `ocr_text`;
CREATE TABLE `ocr_text` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `page_number` INT DEFAULT 1 COMMENT '页码',
  `extracted_text` LONGTEXT COMMENT '提取的文本内容',
  `confidence_score` DECIMAL(5,4) DEFAULT NULL COMMENT '识别置信度',
  `language` VARCHAR(20) DEFAULT 'zh-CN' COMMENT '语言',
  `processing_status` VARCHAR(20) DEFAULT 'pending' COMMENT '处理状态: pending-待处理, processing-处理中, completed-已完成, failed-失败',
  `error_message` TEXT COMMENT '错误信息',
  `processing_time` INT DEFAULT NULL COMMENT '处理耗时（毫秒）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_document_page` (`document_id`, `page_number`),
  KEY `idx_status` (`processing_status`(20)),
  FULLTEXT KEY `ft_text` (`extracted_text`),
  CONSTRAINT `fk_ocr_document` FOREIGN KEY (`document_id`) REFERENCES `document` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OCR文本表';

-- ----------------------------
-- 9. 文档标签表
-- ----------------------------
DROP TABLE IF EXISTS `document_tag`;
CREATE TABLE `document_tag` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `tag_name` VARCHAR(50) NOT NULL COMMENT '标签名称',
  `tag_type` VARCHAR(20) DEFAULT 'manual' COMMENT '标签类型: manual-手动, ai-auto-AI自动推荐',
  `confidence_score` DECIMAL(5,4) DEFAULT NULL COMMENT 'AI推荐置信度',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_document_tag` (`document_id`, `tag_name`),
  KEY `idx_tag_name` (`tag_name`(50)),
  KEY `idx_tag_type` (`tag_type`(20)),
  CONSTRAINT `fk_tag_document` FOREIGN KEY (`document_id`) REFERENCES `document` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档标签表';

-- ----------------------------
-- 10. 为现有表添加新字段
-- ----------------------------

-- 为用户表添加密码重置相关字段
ALTER TABLE `user` 
ADD COLUMN `password_reset_token` VARCHAR(100) DEFAULT NULL COMMENT '密码重置令牌',
ADD COLUMN `password_reset_expire` DATETIME DEFAULT NULL COMMENT '密码重置令牌过期时间',
ADD COLUMN `last_password_change` DATETIME DEFAULT NULL COMMENT '最后密码修改时间';

-- 为文档表添加摘要和标签字段
ALTER TABLE `document`
ADD COLUMN `has_summary` TINYINT DEFAULT 0 COMMENT '是否有摘要: 0-否, 1-是',
ADD COLUMN `has_ocr` TINYINT DEFAULT 0 COMMENT '是否有OCR文本: 0-否, 1-是',
ADD COLUMN `duplicate_checked` TINYINT DEFAULT 0 COMMENT '是否已检查重复: 0-否, 1-是';

SET FOREIGN_KEY_CHECKS = 1;

-- =============================================
-- 初始化数据
-- =============================================

-- 为现有用户创建默认资料
INSERT INTO `user_profile` (`user_id`, `nickname`, `gender`)
SELECT id, username, 0 FROM `user`
WHERE id NOT IN (SELECT user_id FROM `user_profile`)
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname);
