# 数据库SQL脚本说明

## 脚本分类和用途

### 1. 主初始化脚本（推荐使用）

#### `init_complete.sql` ⭐ **推荐**
- **用途**: 完整的数据库初始化脚本，包含所有表和约束
- **特点**: 
  - 包含外键约束
  - 包含所有最新字段
  - 使用utf8mb4字符集
  - 删除旧表重建，适合全新安装
- **使用场景**: 首次部署或完全重置数据库

**使用方法**:
```bash
mysql -u root -p framework_db < backend/src/main/resources/sql/init_complete.sql
```

---

### 2. 增量更新脚本

#### `patch_discussion_unified.sql`
- **用途**: 已有库升级讨论区模型：`discussion_topic` 文档可选、`topic_kind`、`document_name`；`comment.document_id`；外键改为 `ON DELETE SET NULL`；补齐 `deleted` 等与实体一致的列
- **使用场景**: 在旧版 `init_complete.sql` 已执行的库上运行一次（列或外键已存在时报错可忽略并手动调整）。全新安装直接用当前仓库中的 `init_complete.sql` 即可，无需再执行本补丁

#### `patch_discussion_schema_alignment.sql`
- **用途**: 若早期用过旧版 `create_tables.sql`（`discussion_topic` 为 `creator_id`/`creator_name`、`comment` 为 `user_id`/`user_name`，且缺少 `topic_kind`、`pinned`、`locked` 等），讨论区接口会 500；本脚本将列名与缺列对齐到当前 Java 实体
- **使用场景**: 讨论区列表或 `/feed/document-comments` 报 500 且日志含 `Unknown column` 时执行；与 `patch_discussion_unified.sql` 可先后按需执行（重复列报错则跳过对应语句）

#### `patch_system_basic_settings.sql`
- **用途**: 创建 `system_basic_settings` 表（单行 id=1），存系统名称、Logo、**系统公告**、维护模式；与 `GET/PUT .../system/basic` 接口一致
- **使用场景**: 若未使用含本表的最新 `init_complete.sql`，讨论区外的「系统配置 / 首页公告」会报数据库错误，需执行本补丁

#### `new_features.sql`
- **用途**: 添加新功能模块的表和字段
- **包含内容**:
  - user_profile (用户资料扩展表)
  - document_permission (文档权限表)
  - folder_permission (文件夹权限表)
  - operation_log (操作日志表)
  - message (站内消息表)
  - document_summary (文档摘要表)
  - document_fingerprint (文档指纹表)
  - ocr_text (OCR文本表)
  - document_tag (文档标签表)
  - 为user表添加密码重置字段
  - 为document表添加摘要和标签字段
- **使用场景**: 在已有基础表结构上添加新功能

**使用方法**:
```bash
mysql -u root -p framework_db < backend/src/main/resources/sql/new_features.sql
```

#### `add_indexes.sql`
- **用途**: 优化数据库性能的索引脚本
- **使用场景**: 数据库运行一段时间后，需要优化查询性能

#### `fix_file_type_length.sql`
- **用途**: 修复file_type字段长度问题
- **使用场景**: 如果之前创建的表file_type字段长度为50，执行此脚本扩展到100

---

### 3. 旧版脚本（不推荐使用）

#### `init.sql`
- **状态**: ⚠️ 已过时，仅包含基础表
- **问题**: 
  - 缺少folder表
  - 缺少许多新字段
  - 没有外键约束
- **建议**: 使用`init_complete.sql`替代

#### `create_tables.sql`
- **状态**: ⚠️ 部分过时
- **问题**: 
  - 与init_complete.sql有重复
  - 某些表定义不一致
- **建议**: 仅供参考，不要直接执行

---

### 4. 工具脚本

#### `check_database.sql`
- **用途**: 检查数据库表结构和数据
- **功能**: 
  - 查看所有表
  - 查看表结构
  - 查看数据统计

#### `backup.bat` / `backup.sh`
- **用途**: 数据库备份脚本
- **平台**: Windows (.bat) / Linux/Mac (.sh)

#### `execute_new_features.bat` / `execute_new_features.sh`
- **用途**: 一键执行新功能脚本
- **平台**: Windows (.bat) / Linux/Mac (.sh)

---

## 数据库表结构总览

### 核心表（9个）
1. **user** - 用户表
2. **folder** - 文件夹表
3. **document** - 文档表
4. **document_content** - 文档内容表
5. **audit_record** - 审核记录表
6. **collaboration_session** - 协作文档会话表
7. **discussion_topic** - 讨论主题表
8. **comment** - 评论表
9. **document_access_log** - 文档访问日志表

### 新功能表（9个）
10. **user_profile** - 用户资料扩展表
11. **document_permission** - 文档权限表
12. **folder_permission** - 文件夹权限表
13. **operation_log** - 操作日志表
14. **message** - 站内消息表
15. **document_summary** - 文档摘要表
16. **document_fingerprint** - 文档指纹表
17. **ocr_text** - OCR文本表
18. **document_tag** - 文档标签表

---

## 已修复的问题

### ✅ 问题1: folder表缺少deleted字段
- **位置**: init_complete.sql, create_tables.sql
- **修复**: 添加了`deleted`字段和对应的索引

### ✅ 问题2: document表file_type字段长度不一致
- **位置**: init_complete.sql
- **修复**: 统一将file_type字段长度从VARCHAR(50)改为VARCHAR(100)

### ✅ 问题3: 各SQL脚本表结构不统一
- **修复**: 
  - init_complete.sql作为标准参考
  - create_tables.sql已同步更新
  - new_features.sql保持独立功能

### ✅ 问题4: 密码明文存储
- **位置**: init.sql
- **修复**: 将初始用户密码改为MD5加密后的值

---

## 部署建议

### 全新部署
```bash
# 1. 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS framework_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 2. 执行完整初始化脚本
mysql -u root -p framework_db < backend/src/main/resources/sql/init_complete.sql

# 3. 执行新功能脚本
mysql -u root -p framework_db < backend/src/main/resources/sql/new_features.sql

# 4. 添加性能索引（可选）
mysql -u root -p framework_db < backend/src/main/resources/sql/add_indexes.sql
```

### 升级现有数据库
```bash
# 1. 备份数据库
mysqldump -u root -p framework_db > backup_$(date +%Y%m%d).sql

# 2. 执行新功能脚本
mysql -u root -p framework_db < backend/src/main/resources/sql/new_features.sql

# 3. 修复字段长度问题
mysql -u root -p framework_db < backend/src/main/resources/sql/fix_file_type_length.sql

# 4. 添加性能索引
mysql -u root -p framework_db < backend/src/main/resources/sql/add_indexes.sql
```

---

## 注意事项

1. **字符集**: 所有表都使用utf8mb4字符集，支持emoji等特殊字符
2. **外键约束**: init_complete.sql包含外键约束，确保数据完整性
3. **逻辑删除**: 大多数表都有deleted字段，使用逻辑删除而非物理删除
4. **时间戳**: 所有表都有create_time和update_time字段，自动维护
5. **索引优化**: 关键字段都已添加索引，提升查询性能

---

## 常见问题

### Q1: 执行SQL时报外键约束错误？
**A**: 确保按顺序执行脚本，先执行init_complete.sql，再执行new_features.sql

### Q2: 如何查看当前数据库版本？
**A**: 执行check_database.sql脚本查看所有表和信息

### Q3: 忘记密码怎么办？
**A**: 可以直接在数据库中更新user表的password字段为MD5值：
```sql
UPDATE user SET password = 'e10adc3949ba59abbe56e057f20f883e' WHERE username = 'admin';
-- 这将密码重置为 123456
```

### Q4: 如何迁移旧数据到新结构？
**A**: 
1. 备份旧数据库
2. 执行init_complete.sql创建新表
3. 手动迁移数据（注意字段映射）
4. 执行new_features.sql添加新功能表

---

## 联系与支持

如有问题，请查看项目文档或联系开发团队。

最后更新: 2026-04-27
