USE framework_db;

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
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档表';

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

-- 创建文件夹表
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

-- 修改文档表，添加文件夹关联
ALTER TABLE `document` ADD COLUMN `folder_id` BIGINT DEFAULT NULL COMMENT '所属文件夹ID' AFTER `category`;
ALTER TABLE `document` ADD KEY `idx_folder` (`folder_id`);

-- 创建文档内容表（用于在线编辑）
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

-- 创建协同编辑会话表
CREATE TABLE IF NOT EXISTS `collaboration_session` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `user_name` VARCHAR(50) COMMENT '用户姓名',
  `session_id` VARCHAR(100) NOT NULL COMMENT '会话ID',
  `join_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  `last_active_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后活跃时间',
  PRIMARY KEY (`id`),
  KEY `idx_document` (`document_id`),
  KEY `idx_session` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协同编辑会话表';

-- 创建讨论主题表（列名与实体、init_complete.sql 一致：author_id / topic_kind / pinned / locked 等）
CREATE TABLE IF NOT EXISTS `discussion_topic` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `document_id` BIGINT DEFAULT NULL COMMENT '关联文档ID，NULL=不关联文档（自由讨论）',
  `document_name` VARCHAR(200) DEFAULT NULL COMMENT '关联文档标题缓存',
  `topic_kind` VARCHAR(32) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN=自由讨论，DOCUMENT_ANCHOR=文档评论区系统主题',
  `title` VARCHAR(200) NOT NULL COMMENT '主题标题',
  `content` TEXT COMMENT '主题内容',
  `author_id` BIGINT NOT NULL COMMENT '作者ID',
  `author_name` VARCHAR(50) DEFAULT NULL COMMENT '作者名称',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `reply_count` INT DEFAULT 0 COMMENT '回复数',
  `pinned` TINYINT DEFAULT 0 COMMENT '是否置顶: 0-否, 1-是',
  `locked` TINYINT DEFAULT 0 COMMENT '是否锁定: 0-否, 1-是',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_document` (`document_id`),
  KEY `idx_topic_kind` (`topic_kind`),
  KEY `idx_author` (`author_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论主题表';

-- 创建评论表（与实体、init_complete.sql 一致：author_id / document_id / like_count）
CREATE TABLE IF NOT EXISTS `comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `topic_id` BIGINT NOT NULL COMMENT '讨论主题ID',
  `document_id` BIGINT DEFAULT NULL COMMENT '文档评论时冗余文档ID，便于按文档筛选',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `author_id` BIGINT NOT NULL COMMENT '作者ID',
  `author_name` VARCHAR(50) DEFAULT NULL COMMENT '作者名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID，0表示顶级评论',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_topic` (`topic_id`),
  KEY `idx_comment_document` (`document_id`),
  KEY `idx_author` (`author_id`),
  KEY `idx_parent` (`parent_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 创建文档访问记录表（用于数据分析）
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
