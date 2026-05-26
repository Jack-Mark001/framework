# 数据库表结构修复总览

本文档汇总了项目中所有已知的数据库表结构问题及修复方案。

## 📋 问题清单

| # | 问题描述 | 影响功能 | 修复脚本 | 状态 |
|---|---------|---------|---------|------|
| 1 | `audit_record` 缺少 `before_status`、`after_status` | 审核提交 | `patch_audit_record_fields.sql` | ✅ 已修复 |
| 2 | `discussion_topic` 字段名不一致（creator_id vs author_id） | 讨论区 | `patch_discussion_schema_alignment.sql` | ✅ 待执行 |
| 3 | `comment` 字段名不一致（user_id vs author_id） | 讨论区 | `patch_discussion_schema_alignment.sql` | ✅ 待执行 |
| 4 | `discussion_topic` 缺少多个新字段 | 讨论区 | `patch_discussion_schema_alignment.sql` | ✅ 待执行 |
| 5 | `comment` 缺少 `document_id`、`like_count` | 讨论区 | `patch_discussion_schema_alignment.sql` | ✅ 待执行 |

## 🔧 快速修复指南

### 当前需要执行的修复

根据您遇到的错误 "数据库表结构与程序不一致"，需要执行以下修复：

#### **步骤1：修复讨论区表结构**

```bash
cd F:\aaasomehomework\code\framework\framework\backend\src\main\resources\sql

# 方式A：使用批处理脚本（推荐）
fix_discussion_schema.bat

# 方式B：直接执行SQL
mysql -u root -p framework_db < patch_discussion_schema_alignment.sql
```

#### **步骤2：验证修复**

```sql
-- 检查 discussion_topic 表
DESCRIBE discussion_topic;

-- 检查 comment 表
DESCRIBE comment;
```

应该看到所有必需的字段都存在。

#### **步骤3：重启后端服务**

```bash
cd F:\aaasomehomework\code\framework
.\start-backend.bat
```

#### **步骤4：测试功能**

- ✓ 访问讨论区页面
- ✓ 创建讨论主题
- ✓ 发表评论
- ✓ 查看文档评论

## 📁 所有修复脚本位置

所有SQL补丁文件位于：
```
F:\aaasomehomework\code\framework\framework\backend\src\main\resources\sql\
```

### 已创建的补丁文件

1. **patch_audit_record_fields.sql**
   - 修复审核记录表
   - 添加 before_status 和 after_status 字段
   - 批处理：fix_audit_record.bat

2. **patch_discussion_schema_alignment.sql**
   - 修复讨论区表结构对齐
   - 重命名字段、添加缺失字段
   - 批处理：fix_discussion_schema.bat

3. **patch_discussion_unified.sql**
   - 讨论区外键优化（可选）
   - 使 document_id 可空等

### 其他相关SQL文件

- **create_tables.sql** - 基础建表脚本
- **init_complete.sql** - 完整初始化脚本（包含最新表结构）
- **patch_document_access_log.sql** - 文档访问日志表
- **patch_folder_schema.sql** - 文件夹相关字段

## 🚀 一键修复所有问题

如果需要一次性修复所有已知问题，可以按顺序执行：

```bash
cd F:\aaasomehomework\code\framework\framework\backend\src\main\resources\sql

echo "1. 修复审核记录表..."
mysql -u root -p framework_db < patch_audit_record_fields.sql

echo "2. 修复讨论区表结构..."
mysql -u root -p framework_db < patch_discussion_schema_alignment.sql

echo "3. （可选）优化讨论区外键..."
mysql -u root -p framework_db < patch_discussion_unified.sql

echo "✓ 所有修复完成！"
```

或创建批处理文件 `fix_all_database_issues.bat`：

```batch
@echo off
chcp 65001 >nul
echo ========================================
echo 修复所有数据库表结构问题
echo ========================================
echo.

echo [1/3] 修复审核记录表...
mysql -u root -p framework_db < patch_audit_record_fields.sql
if %errorlevel% neq 0 echo ✗ 审核记录表修复失败 & pause & exit /b 1
echo ✓ 审核记录表修复成功
echo.

echo [2/3] 修复讨论区表结构...
mysql -u root -p framework_db < patch_discussion_schema_alignment.sql
if %errorlevel% neq 0 echo ✗ 讨论区表修复失败 & pause & exit /b 1
echo ✓ 讨论区表修复成功
echo.

echo [3/3] 优化讨论区外键（可选）...
mysql -u root -p framework_db < patch_discussion_unified.sql
if %errorlevel% neq 0 echo ⚠ 外键优化跳过（非关键）
echo.

echo ========================================
echo ✓ 所有修复完成！
echo ========================================
echo.
echo 请重启后端服务使更改生效
pause
```

## 🔍 如何诊断表结构问题

### 方法1：查看后端日志

启动后端服务后，访问相关功能，查看控制台或日志文件中的错误信息：

```
java.sql.SQLSyntaxErrorException: Unknown column 'xxx' in 'field list'
```

这表明表中缺少某个字段。

### 方法2：对比实体类和数据库

1. **找到实体类**（如 `DiscussionTopic.java`）
2. **查看所有字段**及其 `@TableField` 注解
3. **执行 SQL**：`DESCRIBE table_name;`
4. **对比两者**，找出不一致的地方

### 方法3：使用Swagger测试API

1. 访问 `http://localhost:8080/swagger-ui.html`
2. 找到相关的API接口
3. 尝试调用，观察返回的错误信息

## 📊 表结构对照表

### discussion_topic 表

| 字段 | 类型 | 说明 | 必需 |
|-----|------|------|------|
| id | BIGINT | 主键 | ✅ |
| document_id | BIGINT | 关联文档ID（可NULL） | ✅ |
| document_name | VARCHAR(200) | 文档标题缓存 | ✅ |
| topic_kind | VARCHAR(32) | 主题类型（OPEN/DOCUMENT_ANCHOR） | ✅ |
| title | VARCHAR(200) | 主题标题 | ✅ |
| content | TEXT | 主题内容 | ✅ |
| author_id | BIGINT | 作者ID | ✅ |
| author_name | VARCHAR(50) | 作者名称 | ✅ |
| view_count | INT | 浏览量 | ✅ |
| reply_count | INT | 回复数 | ✅ |
| pinned | TINYINT | 是否置顶 | ✅ |
| locked | TINYINT | 是否锁定 | ✅ |
| deleted | TINYINT | 逻辑删除 | ✅ |
| create_time | DATETIME | 创建时间 | ✅ |
| update_time | DATETIME | 更新时间 | ✅ |

### comment 表

| 字段 | 类型 | 说明 | 必需 |
|-----|------|------|------|
| id | BIGINT | 主键 | ✅ |
| topic_id | BIGINT | 主题ID | ✅ |
| document_id | BIGINT | 文档ID（冗余） | ✅ |
| content | TEXT | 评论内容 | ✅ |
| author_id | BIGINT | 作者ID | ✅ |
| author_name | VARCHAR(50) | 作者名称 | ✅ |
| parent_id | BIGINT | 父评论ID | ✅ |
| like_count | INT | 点赞数 | ✅ |
| deleted | TINYINT | 逻辑删除 | ✅ |
| create_time | DATETIME | 创建时间 | ✅ |
| update_time | DATETIME | 更新时间 | ✅ |

### audit_record 表

| 字段 | 类型 | 说明 | 必需 |
|-----|------|------|------|
| id | BIGINT | 主键 | ✅ |
| document_id | BIGINT | 文档ID | ✅ |
| auditor_id | BIGINT | 审核人ID | ✅ |
| auditor_name | VARCHAR(50) | 审核人姓名 | ✅ |
| action | VARCHAR(20) | 审核动作 | ✅ |
| comment | TEXT | 审核意见 | ✅ |
| before_status | VARCHAR(20) | 审核前状态 | ✅ |
| after_status | VARCHAR(20) | 审核后状态 | ✅ |
| create_time | DATETIME | 创建时间 | ✅ |

## ⚠️ 注意事项

### 执行前

1. **备份数据**（如果表中有重要数据）
   ```sql
   CREATE TABLE discussion_topic_backup AS SELECT * FROM discussion_topic;
   CREATE TABLE comment_backup AS SELECT * FROM comment;
   CREATE TABLE audit_record_backup AS SELECT * FROM audit_record;
   ```

2. **确认MySQL服务运行**
   ```bash
   net start MySQL
   ```

3. **知道数据库密码**

### 执行中

1. **仔细阅读错误信息**
   - `Duplicate column name` - 字段已存在，可以跳过
   - `Unknown column` - 字段不存在，需要添加
   - `Can't DROP` - 尝试删除不存在的对象

2. **部分失败不影响其他SQL**
   - 可以注释掉失败的语句，继续执行其他语句

### 执行后

1. **验证表结构**
   ```sql
   DESCRIBE table_name;
   ```

2. **重启后端服务**（必须！）

3. **清除浏览器缓存**
   ```
   Ctrl + Shift + Delete
   ```

4. **测试相关功能**

## 🛠️ 常见问题解答

### Q1: 执行SQL时报错但可以继续？

**答**: 是的。如果是 "Duplicate column name" 错误，说明字段已存在，可以跳过该条SQL继续执行其他的。

### Q2: 如何确认修复成功？

**答**: 
1. 执行 `DESCRIBE table_name;` 查看所有字段都存在
2. 重启后端服务
3. 访问相关功能，不再报500错误

### Q3: 修复后仍然报错？

**答**: 
1. 确认表结构正确
2. 确认后端已重启
3. 清除浏览器缓存
4. 检查后端日志，看是否有其他错误

### Q4: 能否重建表而不是修改？

**答**: 可以，但会丢失数据。仅建议在开发环境或无重要数据时使用。

### Q5: 如何避免类似问题？

**答**: 
1. 修改实体类后立即更新数据库
2. 使用数据库迁移工具（Flyway/Liquibase）
3. 在开发环境充分测试
4. 保持SQL脚本与代码同步

## 📚 相关文档

- [审核记录表修复](AUDIT_RECORD_FIX.md)
- [讨论区表结构修复](DISCUSSION_SCHEMA_FIX.md)
- [数据分析图表完善](DATA_ANALYSIS_CHARTS_UPDATE.md)
- [数据分析图表错误修复](DATA_ANALYSIS_FIX.md)

## 🎯 总结

### 当前操作

**立即执行**：
```bash
cd F:\aaasomehomework\code\framework\framework\backend\src\main\resources\sql
fix_discussion_schema.bat
```

然后重启后端服务，测试讨论区功能。

### 已完成修复

- ✅ 审核记录表（audit_record）
- ⏳ 讨论区表（discussion_topic, comment）- 待执行

### 后续建议

1. 定期检查表结构与代码的一致性
2. 建立数据库变更管理流程
3. 考虑引入数据库迁移工具
4. 在CI/CD中加入表结构验证

---

**祝修复顺利！** 🎉
