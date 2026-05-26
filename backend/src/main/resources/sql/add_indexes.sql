-- =============================================
-- 索引优化脚本
-- =============================================

-- 文档表索引优化
ALTER TABLE `document` ADD INDEX `idx_title` (`title`(100));
ALTER TABLE `document` ADD INDEX `idx_author_status` (`author_id`, `status`);
ALTER TABLE `document` ADD INDEX `idx_category` (`category`(50));
ALTER TABLE `document` ADD INDEX `idx_create_time` (`create_time`);
ALTER TABLE `document` ADD INDEX `idx_update_time` (`update_time`);
ALTER TABLE `document` ADD INDEX `idx_folder` (`folder_id`);
ALTER TABLE `document` ADD INDEX `idx_deleted` (`deleted`);

-- 用户表索引优化
ALTER TABLE `user` ADD UNIQUE INDEX `uk_username` (`username`);
ALTER TABLE `user` ADD UNIQUE INDEX `uk_email` (`email`);
ALTER TABLE `user` ADD INDEX `idx_role` (`role`);

-- 文件夹表索引优化
ALTER TABLE `folder` ADD INDEX `idx_owner_parent` (`owner_id`, `parent_id`);
ALTER TABLE `folder` ADD INDEX `idx_name` (`name`(100));

-- 审核记录表索引优化
ALTER TABLE `audit_record` ADD INDEX `idx_document` (`document_id`);
ALTER TABLE `audit_record` ADD INDEX `idx_auditor` (`auditor_id`);
ALTER TABLE `audit_record` ADD INDEX `idx_create_time` (`create_time`);

-- 协作文档表索引优化
ALTER TABLE `collaboration_session` ADD INDEX `idx_document` (`document_id`);
ALTER TABLE `collaboration_session` ADD INDEX `idx_user` (`user_id`);

-- 讨论主题表索引优化
ALTER TABLE `discussion_topic` ADD INDEX `idx_document` (`document_id`);
ALTER TABLE `discussion_topic` ADD INDEX `idx_author` (`author_id`);
ALTER TABLE `discussion_topic` ADD INDEX `idx_create_time` (`create_time`);

-- 评论表索引优化
ALTER TABLE `comment` ADD INDEX `idx_topic` (`topic_id`);
ALTER TABLE `comment` ADD INDEX `idx_author` (`author_id`);
ALTER TABLE `comment` ADD INDEX `idx_create_time` (`create_time`);

-- 文档访问日志表索引优化
ALTER TABLE `document_access_log` ADD INDEX `idx_document` (`document_id`);
ALTER TABLE `document_access_log` ADD INDEX `idx_user` (`user_id`);
ALTER TABLE `document_access_log` ADD INDEX `idx_access_time` (`access_time`);
ALTER TABLE `document_access_log` ADD INDEX `idx_action_type` (`action_type`(20));

-- 文档内容表索引优化
ALTER TABLE `document_content` ADD INDEX `idx_document` (`document_id`);
ALTER TABLE `document_content` ADD INDEX `idx_version` (`version`);

-- 消息表索引优化
ALTER TABLE `message` ADD INDEX `idx_receiver_read` (`receiver_id`, `is_read`);
ALTER TABLE `message` ADD INDEX `idx_receiver_priority` (`receiver_id`, `priority`, `create_time`);
ALTER TABLE `message` ADD INDEX `idx_expire_time` (`expire_time`);

-- 操作日志表索引优化
ALTER TABLE `operation_log` ADD INDEX `idx_user_time` (`user_id`, `create_time`);
ALTER TABLE `operation_log` ADD INDEX `idx_action_type` (`action_type`(50));
