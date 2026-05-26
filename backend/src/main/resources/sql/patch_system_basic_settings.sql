-- 系统基础设置（公告、名称等）单表；未执行过 init_complete 最新版时可单独跑本脚本
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `system_basic_settings` (
  `id` INT NOT NULL PRIMARY KEY COMMENT '固定为 1',
  `system_name` VARCHAR(200) NOT NULL DEFAULT '文档管理系统' COMMENT '系统名称',
  `logo_url` VARCHAR(512) DEFAULT NULL COMMENT 'Logo URL',
  `notice` TEXT COMMENT '系统公告',
  `maintenance_mode` TINYINT NOT NULL DEFAULT 0 COMMENT '维护模式 0/1',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统基础设置（单行）';

INSERT IGNORE INTO `system_basic_settings` (`id`, `system_name`, `logo_url`, `notice`, `maintenance_mode`)
VALUES (1, '文档管理系统', NULL, '', 0);
