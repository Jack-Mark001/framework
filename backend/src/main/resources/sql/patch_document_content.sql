-- 已有库补全：文档在线正文表（执行一次即可，与 init.sql 中定义一致）
USE framework_db;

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
