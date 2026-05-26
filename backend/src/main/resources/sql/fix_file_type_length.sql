USE framework_db;

-- 修改 file_type 字段长度从 VARCHAR(50) 改为 VARCHAR(100)
ALTER TABLE `document` MODIFY COLUMN `file_type` VARCHAR(100) COMMENT '文件类型';
