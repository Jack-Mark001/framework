# 讨论区数据库表结构修复指南

## 问题描述

访问讨论区功能时报错，典型症状：
- `/api/discussion/topic/page` 返回 500 错误
- `/api/discussion/feed/document-comments` 返回 500 错误
- 后端日志显示：`Unknown column 'author_id'`、`Unknown column 'topic_kind'` 等

## 问题原因

数据库中的 `discussion_topic` 和 `comment` 表结构与当前代码不一致：

### discussion_topic 表问题
| 数据库中（旧） | 代码中（新） | 说明 |
|--------------|------------|------|
| `creator_id` | `author_id` | 作者ID字段名不一致 |
| `creator_name` | `author_name` | 作者名字段名不一致 |
| 缺少 `document_name` | 有 `document_name` | 文档标题缓存字段缺失 |
| 缺少 `topic_kind` | 有 `topic_kind` | 主题类型字段缺失 |
| 缺少 `content` | 有 `content` | 主题内容字段缺失 |
| 缺少 `pinned` | 有 `pinned` | 置顶标记字段缺失 |
| 缺少 `locked` | 有 `locked` | 锁定标记字段缺失 |
| `document_id` NOT NULL | `document_id` DEFAULT NULL | 允许NULL值 |

### comment 表问题
| 数据库中（旧） | 代码中（新） | 说明 |
|--------------|------------|------|
| `user_id` | `author_id` | 作者ID字段名不一致 |
| `user_name` | `author_name` | 作者名字段名不一致 |
| 缺少 `document_id` | 有 `document_id` | 文档ID冗余字段缺失 |
| 缺少 `like_count` | 有 `like_count` | 点赞数字段缺失 |

## 解决方案

### ✅ 方案1：执行自动对齐脚本（推荐）

**步骤1：打开命令行**
```bash
cd F:\aaasomehomework\code\framework\framework\backend\src\main\resources\sql
```

**步骤2：执行修复脚本**
```bash
mysql -u root -p framework_db < patch_discussion_schema_alignment.sql
```

输入数据库密码后等待执行完成。

**步骤3：验证修复**
```sql
-- 检查 discussion_topic 表结构
DESCRIBE discussion_topic;

-- 检查 comment 表结构
DESCRIBE comment;
```

### ✅ 方案2：手动执行SQL

如果方案1失败，可以手动执行以下SQL：

```sql
USE framework_db;

-- ============================================
-- 修复 comment 表
-- ============================================

-- 1. 重命名 user_id -> author_id
ALTER TABLE `comment` 
CHANGE COLUMN `user_id` `author_id` BIGINT NOT NULL COMMENT '作者ID';

-- 2. 重命名 user_name -> author_name
ALTER TABLE `comment` 
CHANGE COLUMN `user_name` `author_name` VARCHAR(50) DEFAULT NULL COMMENT '作者名称';

-- 3. 添加 document_id 字段
ALTER TABLE `comment` 
ADD COLUMN `document_id` BIGINT DEFAULT NULL COMMENT '文档评论时冗余文档ID' 
AFTER `topic_id`;

-- 4. 添加 like_count 字段
ALTER TABLE `comment` 
ADD COLUMN `like_count` INT DEFAULT 0 COMMENT '点赞数' 
AFTER `parent_id`;


-- ============================================
-- 修复 discussion_topic 表
-- ============================================

-- 1. 重命名 creator_id -> author_id
ALTER TABLE `discussion_topic` 
CHANGE COLUMN `creator_id` `author_id` BIGINT NOT NULL COMMENT '作者ID';

-- 2. 重命名 creator_name -> author_name
ALTER TABLE `discussion_topic` 
CHANGE COLUMN `creator_name` `author_name` VARCHAR(50) DEFAULT NULL COMMENT '作者名称';

-- 3. 修改 document_id 允许NULL
ALTER TABLE `discussion_topic` 
MODIFY COLUMN `document_id` BIGINT DEFAULT NULL COMMENT '关联文档ID，NULL=不关联文档';

-- 4. 添加 document_name 字段
ALTER TABLE `discussion_topic` 
ADD COLUMN `document_name` VARCHAR(200) DEFAULT NULL COMMENT '关联文档标题缓存' 
AFTER `document_id`;

-- 5. 添加 topic_kind 字段
ALTER TABLE `discussion_topic` 
ADD COLUMN `topic_kind` VARCHAR(32) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN=自由讨论，DOCUMENT_ANCHOR=文档评论区系统主题' 
AFTER `document_name`;

-- 6. 添加 content 字段
ALTER TABLE `discussion_topic` 
ADD COLUMN `content` TEXT COMMENT '主题内容' 
AFTER `title`;

-- 7. 添加 pinned 字段
ALTER TABLE `discussion_topic` 
ADD COLUMN `pinned` TINYINT DEFAULT 0 COMMENT '是否置顶: 0-否, 1-是' 
AFTER `reply_count`;

-- 8. 添加 locked 字段
ALTER TABLE `discussion_topic` 
ADD COLUMN `locked` TINYINT DEFAULT 0 COMMENT '是否锁定: 0-否, 1-是' 
AFTER `pinned`;
```

### ⚠️ 方案3：重建表（仅当上述方案都失败时）

如果表中已有重要数据，**不建议**使用此方案。

**步骤1：备份数据**
```sql
-- 备份 discussion_topic 表
CREATE TABLE discussion_topic_backup AS SELECT * FROM discussion_topic;

-- 备份 comment 表
CREATE TABLE comment_backup AS SELECT * FROM comment;
```

**步骤2：删除旧表**
```sql
DROP TABLE IF EXISTS comment;
DROP TABLE IF EXISTS discussion_topic;
```

**步骤3：执行完整建表脚本**

找到并执行 `init_complete.sql` 中的讨论区表定义，或执行以下SQL：

```sql
-- 创建 discussion_topic 表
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

-- 创建 comment 表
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
```

## 验证修复

### 1. 检查表结构

```sql
-- 查看 discussion_topic 表结构
DESCRIBE discussion_topic;
```

应该看到以下字段：
```
+---------------+--------------+------+-----+-------------------+
| Field         | Type         | Null | Key | Default           |
+---------------+--------------+------+-----+-------------------+
| id            | bigint       | NO   | PRI | NULL              |
| document_id   | bigint       | YES  | MUL | NULL              |
| document_name | varchar(200) | YES  |     | NULL              |
| topic_kind    | varchar(32)  | NO   | MUL | OPEN              |
| title         | varchar(200) | NO   |     | NULL              |
| content       | text         | YES  |     | NULL              |
| author_id     | bigint       | NO   | MUL | NULL              |
| author_name   | varchar(50)  | YES  |     | NULL              |
| view_count    | int          | YES  |     | 0                 |
| reply_count   | int          | YES  |     | 0                 |
| pinned        | tinyint      | YES  |     | 0                 |
| locked        | tinyint      | YES  |     | 0                 |
| deleted       | tinyint      | YES  | MUL | 0                 |
| create_time   | datetime     | YES  | MUL | CURRENT_TIMESTAMP |
| update_time   | datetime     | YES  |     | CURRENT_TIMESTAMP |
+---------------+--------------+------+-----+-------------------+
```

```sql
-- 查看 comment 表结构
DESCRIBE comment;
```

应该看到以下字段：
```
+-------------+--------------+------+-----+-------------------+
| Field       | Type         | Null | Key | Default           |
+-------------+--------------+------+-----+-------------------+
| id          | bigint       | NO   | PRI | NULL              |
| topic_id    | bigint       | NO   | MUL | NULL              |
| document_id | bigint       | YES  | MUL | NULL              |
| content     | text         | NO   |     | NULL              |
| author_id   | bigint       | NO   | MUL | NULL              |
| author_name | varchar(50)  | YES  |     | NULL              |
| parent_id   | bigint       | YES  | MUL | 0                 |
| like_count  | int          | YES  |     | 0                 |
| deleted     | tinyint      | YES  | MUL | 0                 |
| create_time | datetime     | YES  | MUL | CURRENT_TIMESTAMP |
| update_time | datetime     | YES  |     | CURRENT_TIMESTAMP |
+-------------+--------------+------+-----+-------------------+
```

### 2. 重启后端服务

```bash
# 停止当前后端服务
# 然后重新启动
cd F:\aaasomehomework\code\framework
.\start-backend.bat
```

### 3. 测试讨论区功能

1. **登录系统**
2. **进入讨论区页面**
3. **尝试以下操作**：
   - ✓ 创建新的讨论主题
   - ✓ 查看主题列表
   - ✓ 发表评论
   - ✓ 查看评论列表
   - ✓ 文档评论区功能

4. **应该不再报500错误** ✅

## 常见问题

### Q1: 执行SQL时报错 "Duplicate column name"

**原因**: 字段已经存在

**解决**: 跳过该条SQL，继续执行其他SQL。补丁脚本已经做了条件判断，但手动执行时需要注意。

### Q2: 执行SQL时报错 "Can't DROP COLUMN"

**原因**: 尝试删除不存在的列

**解决**: 确认当前表结构，只执行需要的ALTER语句。

### Q3: 修复后仍然报错？

**可能原因**:
1. 后端服务未重启
2. 浏览器缓存了旧数据
3. 连接了错误的数据库

**解决步骤**:
1. 确认表结构正确：`DESCRIBE discussion_topic;` 和 `DESCRIBE comment;`
2. 重启后端服务
3. 清除浏览器缓存（Ctrl + Shift + Delete）
4. 重新登录并测试

### Q4: 如何避免类似问题？

**建议**:
1. 修改实体类后，立即同步更新数据库表结构
2. 使用数据库迁移工具（如Flyway、Liquibase）
3. 在开发环境充分测试后再部署
4. 保持SQL脚本与实体类的一致性
5. 定期检查数据库表结构与代码的对齐情况

## 技术说明

### 字段用途

#### discussion_topic 表

- **author_id / author_name**: 主题作者信息（原 creator_id/creator_name）
- **document_id**: 关联的文档ID，NULL表示自由讨论主题
- **document_name**: 文档标题缓存，避免频繁JOIN查询
- **topic_kind**: 主题类型
  - `OPEN`: 自由讨论主题
  - `DOCUMENT_ANCHOR`: 文档评论区的系统主题（每篇已通过文档自动生成一条）
- **content**: 主题内容
- **pinned**: 是否置顶（1=置顶，0=普通）
- **locked**: 是否锁定（1=锁定不可回复，0=正常）

#### comment 表

- **author_id / author_name**: 评论作者信息（原 user_id/user_name）
- **topic_id**: 所属主题ID
- **document_id**: 冗余的文档ID，便于按文档快速查询评论
- **parent_id**: 父评论ID，0表示顶级评论，用于实现回复功能
- **like_count**: 点赞数

### 数据流转

```
用户创建讨论主题
    ↓
插入 discussion_topic 表
    ↓
如果是文档相关主题，设置 document_id 和 topic_kind='DOCUMENT_ANCHOR'
    ↓
用户发表评论
    ↓
插入 comment 表，设置 topic_id 和 document_id
    ↓
更新 discussion_topic 的 reply_count
```

## 相关文件

- **实体类**: 
  - `backend/src/main/java/com/example/framework/entity/DiscussionTopic.java`
  - `backend/src/main/java/com/example/framework/entity/Comment.java`
  
- **SQL补丁**: 
  - `backend/src/main/resources/sql/patch_discussion_schema_alignment.sql` （本次执行）
  - `backend/src/main/resources/sql/patch_discussion_unified.sql` （可选的外键优化）
  
- **完整建表**: 
  - `backend/src/main/resources/sql/init_complete.sql`
  - `backend/src/main/resources/sql/create_tables.sql`

- **Mapper接口**:
  - `backend/src/main/java/com/example/framework/mapper/DiscussionTopicMapper.java`
  - `backend/src/main/java/com/example/framework/mapper/CommentMapper.java`

- **Service实现**:
  - `backend/src/main/java/com/example/framework/service/impl/DiscussionServiceImpl.java`

## 总结

✅ **问题**: 讨论区表结构与代码不一致，导致500错误  
✅ **原因**: 数据库使用了旧的字段名（creator_id/user_id），缺少新字段（topic_kind等）  
✅ **解决**: 执行 `patch_discussion_schema_alignment.sql` 对齐表结构  
✅ **验证**: 重启后端，测试讨论区功能  

执行完修复脚本后，讨论区功能应该可以正常工作！🎉
