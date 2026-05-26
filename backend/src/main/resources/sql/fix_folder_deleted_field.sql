-- 为 folder 表添加 deleted 字段
ALTER TABLE `folder` ADD COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除' AFTER `sort_order`;

-- 为 deleted 字段添加索引
ALTER TABLE `folder` ADD INDEX `idx_deleted` (`deleted`);

