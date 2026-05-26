-- =============================================================================
-- 讨论区 500 / Unknown column：将「旧版 create_tables」对齐到当前实体与 init_complete
-- =============================================================================
-- 典型症状：/api/discussion/topic/page、/api/discussion/feed/document-comments 返回 500，
-- 后端日志含 Unknown column 'author_id'、'topic_kind' 等。
--
-- 用法：mysql -u root -p framework_db < backend/src/main/resources/sql/patch_discussion_schema_alignment.sql
-- 若某条已执行过（Duplicate column / 列已改名），跳过该条或整段注释掉后继续执行。
-- 执行完可再按需运行 patch_discussion_unified.sql（外键、document_id 可空等）。
-- =============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ---------- comment：列名与缺失列 ----------
ALTER TABLE `comment` CHANGE COLUMN `user_id` `author_id` BIGINT NOT NULL COMMENT '作者ID';
ALTER TABLE `comment` CHANGE COLUMN `user_name` `author_name` VARCHAR(50) DEFAULT NULL COMMENT '作者名称';

ALTER TABLE `comment` ADD COLUMN `document_id` BIGINT DEFAULT NULL COMMENT '文档评论时冗余文档ID' AFTER `topic_id`;
ALTER TABLE `comment` ADD COLUMN `like_count` INT DEFAULT 0 COMMENT '点赞数' AFTER `parent_id`;

-- ---------- discussion_topic：列名与缺失列 ----------
ALTER TABLE `discussion_topic` CHANGE COLUMN `creator_id` `author_id` BIGINT NOT NULL COMMENT '作者ID';
ALTER TABLE `discussion_topic` CHANGE COLUMN `creator_name` `author_name` VARCHAR(50) DEFAULT NULL COMMENT '作者名称';

ALTER TABLE `discussion_topic` MODIFY COLUMN `document_id` BIGINT DEFAULT NULL COMMENT '关联文档ID，NULL=不关联文档';

ALTER TABLE `discussion_topic` ADD COLUMN `document_name` VARCHAR(200) DEFAULT NULL COMMENT '关联文档标题缓存' AFTER `document_id`;
ALTER TABLE `discussion_topic` ADD COLUMN `topic_kind` VARCHAR(32) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN=自由讨论，DOCUMENT_ANCHOR=文档评论区系统主题' AFTER `document_name`;
ALTER TABLE `discussion_topic` ADD COLUMN `content` TEXT COMMENT '主题内容' AFTER `title`;
ALTER TABLE `discussion_topic` ADD COLUMN `pinned` TINYINT DEFAULT 0 COMMENT '是否置顶: 0-否, 1-是' AFTER `reply_count`;
ALTER TABLE `discussion_topic` ADD COLUMN `locked` TINYINT DEFAULT 0 COMMENT '是否锁定: 0-否, 1-是' AFTER `pinned`;

SET FOREIGN_KEY_CHECKS = 1;
