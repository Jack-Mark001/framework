-- 讨论区与文档评论统一：文档可选关联、文档锚点主题、评论冗余 document_id
-- 在已执行 init_complete.sql 的库上运行一次（列或外键已存在时报错可忽略并手动调整）

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 讨论主题：文档可选；缓存文档标题；区分自由讨论与文档评论区锚点主题
ALTER TABLE `discussion_topic`
  DROP FOREIGN KEY `fk_topic_document`;

ALTER TABLE `discussion_topic`
  MODIFY COLUMN `document_id` BIGINT DEFAULT NULL COMMENT '关联文档ID，NULL=不关联文档';

ALTER TABLE `discussion_topic`
  ADD COLUMN `document_name` VARCHAR(200) DEFAULT NULL COMMENT '关联文档标题缓存' AFTER `document_id`;

ALTER TABLE `discussion_topic`
  ADD COLUMN `topic_kind` VARCHAR(32) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN=自由讨论，DOCUMENT_ANCHOR=文档评论区系统主题' AFTER `document_name`;

ALTER TABLE `discussion_topic`
  ADD CONSTRAINT `fk_topic_document` FOREIGN KEY (`document_id`) REFERENCES `document` (`id`) ON DELETE SET NULL;

-- 评论：冗余 document_id，便于按文档查询列表
ALTER TABLE `comment`
  ADD COLUMN `document_id` BIGINT DEFAULT NULL COMMENT '文档评论时冗余文档ID' AFTER `topic_id`;

ALTER TABLE `comment`
  ADD KEY `idx_comment_document` (`document_id`);

-- 与实体 @TableLogic 对齐（列已存在时报错可忽略）
ALTER TABLE `discussion_topic`
  ADD COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-否, 1-是' AFTER `locked`;

ALTER TABLE `comment`
  ADD COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-否, 1-是' AFTER `like_count`;

SET FOREIGN_KEY_CHECKS = 1;
