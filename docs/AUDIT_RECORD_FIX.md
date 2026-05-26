# 审核提交失败修复指南

## 问题描述

提交文档审核时报错：
```
Error updating database. Cause: java.sql.SQLSyntaxErrorException: Unknown column 'before_status' in 'field list'
```

完整错误信息：
```sql
INSERT INTO audit_record  
(document_id, auditor_id, auditor_name, action, comment, before_status, after_status, create_time)  
VALUES (?, ?, ?, ?, ?, ?, ?, ?)
```

## 问题原因

`audit_record` 表缺少两个字段：
- `before_status` - 审核前状态
- `after_status` - 审核后状态

这两个字段在实体类 `AuditRecord.java` 中已定义，但数据库表结构未同步更新。

## 解决方案

### 方案1：使用自动修复脚本（推荐）

1. **打开命令行**，进入SQL目录：
   ```bash
   cd F:\aaasomehomework\code\framework\framework\backend\src\main\resources\sql
   ```

2. **执行修复脚本**：
   ```bash
   fix_audit_record.bat
   ```

3. **输入数据库密码**（如果有）

4. **等待执行完成**，看到 "✓ 修复成功！" 提示

### 方案2：手动执行SQL

1. **打开MySQL客户端**（如Navicat、MySQL Workbench、命令行等）

2. **连接到 `framework_db` 数据库**

3. **执行以下SQL**：

   ```sql
   USE framework_db;
   
   -- 添加 before_status 字段
   ALTER TABLE `audit_record` 
   ADD COLUMN `before_status` VARCHAR(20) DEFAULT NULL COMMENT '审核前状态' 
   AFTER `comment`;
   
   -- 添加 after_status 字段
   ALTER TABLE `audit_record` 
   ADD COLUMN `after_status` VARCHAR(20) DEFAULT NULL COMMENT '审核后状态' 
   AFTER `before_status`;
   ```

4. **验证字段是否添加成功**：
   ```sql
   DESCRIBE audit_record;
   ```

   应该看到以下字段：
   - `before_status` varchar(20)
   - `after_status` varchar(20)

### 方案3：使用提供的SQL文件

1. **找到SQL文件**：
   ```
   F:\aaasomehomework\code\framework\framework\backend\src\main\resources\sql\patch_audit_record_fields.sql
   ```

2. **在MySQL客户端中打开并执行该文件**

3. **或者使用命令行执行**：
   ```bash
   mysql -u root -p framework_db < "F:\aaasomehomework\code\framework\framework\backend\src\main\resources\sql\patch_audit_record_fields.sql"
   ```

## 验证修复

### 1. 检查表结构

执行SQL查询：
```sql
DESCRIBE audit_record;
```

输出应包含：
```
+---------------+-------------+------+-----+-------------------+
| Field         | Type        | Null | Key | Default           |
+---------------+-------------+------+-----+-------------------+
| id            | bigint      | NO   | PRI | NULL              |
| document_id   | bigint      | NO   | MUL | NULL              |
| auditor_id    | bigint      | YES  | MUL | NULL              |
| auditor_name  | varchar(50) | YES  |     | NULL              |
| action        | varchar(20) | NO   |     | NULL              |
| comment       | text        | YES  |     | NULL              |
| before_status | varchar(20) | YES  |     | NULL              |  ← 新增
| after_status  | varchar(20) | YES  |     | NULL              |  ← 新增
| create_time   | datetime    | YES  |     | CURRENT_TIMESTAMP |
+---------------+-------------+------+-----+-------------------+
```

### 2. 测试审核功能

1. **重启后端服务**（重要！）
   ```bash
   # 停止当前运行的后端
   # 然后重新启动
   cd F:\aaasomehomework\code\framework
   .\start-backend.bat
   ```

2. **登录系统**

3. **尝试提交文档审核**

4. **应该不再报错**

### 3. 查看审核记录

执行SQL查询验证数据是否正确保存：
```sql
SELECT 
    id,
    document_id,
    action,
    before_status,
    after_status,
    comment,
    create_time
FROM audit_record
ORDER BY create_time DESC
LIMIT 10;
```

应该能看到类似这样的记录：
```
+----+-------------+--------+---------------+--------------+----------+---------------------+
| id | document_id | action | before_status | after_status | comment  | create_time         |
+----+-------------+--------+---------------+--------------+----------+---------------------+
|  1 |          10 | submit | DRAFT         | PENDING      | 提交审核 | 2026-05-14 10:30:00 |
+----+-------------+--------+---------------+--------------+----------+---------------------+
```

## 技术说明

### 字段用途

- **before_status**: 记录审核操作前的文档状态
  - 例如：提交审核时，从 `DRAFT`（草稿）变为 `PENDING`（待审核）
  
- **after_status**: 记录审核操作后的文档状态
  - 例如：审核通过后，从 `PENDING` 变为 `APPROVED`（已通过）

### 状态流转

```
DRAFT (草稿)
  ↓ submit
PENDING (待审核)
  ↓ approve → APPROVED (已通过)
  ↓ reject → REJECTED (已拒绝)
```

### 代码实现

在 `DocumentServiceImpl.java` 中：

```java
// 提交审核
private void submitForAudit(Long documentId, Long userId, String userName) {
    String oldStatus = getDocumentStatus(documentId);
    // ... 更新文档状态为 PENDING ...
    saveAuditRecord(documentId, userId, userName, "submit", "提交审核", 
                    oldStatus, DocumentStatus.PENDING.getCode());
}

// 审核通过
private void approveDocument(Long documentId, Long auditorId, String auditorName) {
    String oldStatus = getDocumentStatus(documentId);
    // ... 更新文档状态为 APPROVED ...
    saveAuditRecord(documentId, auditorId, auditorName, "approve", "审核通过", 
                    oldStatus, DocumentStatus.APPROVED.getCode());
}

// 审核拒绝
private void rejectDocument(Long documentId, Long auditorId, String auditorName, String comment) {
    String oldStatus = getDocumentStatus(documentId);
    // ... 更新文档状态为 REJECTED ...
    saveAuditRecord(documentId, auditorId, auditorName, "reject", comment, 
                    oldStatus, DocumentStatus.REJECTED.getCode());
}
```

## 常见问题

### Q1: 执行SQL时报错 "Table doesn't exist"

**原因**: `audit_record` 表不存在

**解决**: 先创建表，再添加字段
```sql
CREATE TABLE IF NOT EXISTS `audit_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `document_id` BIGINT NOT NULL COMMENT '文档ID',
  `auditor_id` BIGINT COMMENT '审核人ID',
  `auditor_name` VARCHAR(50) COMMENT '审核人姓名',
  `action` VARCHAR(20) NOT NULL COMMENT '审核动作',
  `comment` TEXT COMMENT '审核意见',
  `before_status` VARCHAR(20) COMMENT '审核前状态',
  `after_status` VARCHAR(20) COMMENT '审核后状态',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_document` (`document_id`),
  KEY `idx_auditor` (`auditor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核记录表';
```

### Q2: 字段已存在，是否需要再次添加？

**不需要**。提供的SQL脚本使用了条件判断，如果字段已存在会自动跳过：
```sql
SET @col_exists := (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS ...);
SET @sql := IF(@col_exists = 0, 'ALTER TABLE...', 'SELECT ''字段已存在''');
```

### Q3: 修复后仍然报错？

**可能原因**:
1. 后端服务未重启 - 必须重启才能加载新的数据库结构
2. 连接了错误的数据库 - 确认是 `framework_db`
3. SQL执行失败但未注意到 - 检查是否有错误提示

**解决步骤**:
1. 确认字段已添加：`DESCRIBE audit_record;`
2. 重启后端服务
3. 清除浏览器缓存
4. 重新登录并测试

### Q4: 如何避免类似问题？

**建议**:
1. 修改实体类后，同步更新数据库表结构
2. 使用数据库迁移工具（如Flyway、Liquibase）
3. 在开发环境充分测试后再部署
4. 保持SQL脚本与实体类的一致性

## 相关文件

- **实体类**: `backend/src/main/java/com/example/framework/entity/AuditRecord.java`
- **Service实现**: `backend/src/main/java/com/example/framework/service/impl/DocumentServiceImpl.java`
- **Mapper接口**: `backend/src/main/java/com/example/framework/mapper/AuditRecordMapper.java`
- **SQL补丁**: `backend/src/main/resources/sql/patch_audit_record_fields.sql`
- **建表脚本**: `backend/src/main/resources/sql/create_tables.sql`

## 总结

✅ **问题**: `audit_record` 表缺少 `before_status` 和 `after_status` 字段  
✅ **原因**: 数据库表结构未及时同步实体类的变更  
✅ **解决**: 执行SQL补丁添加缺失的字段  
✅ **验证**: 重启后端服务，测试审核功能  

修复完成后，审核提交功能应该可以正常工作！
