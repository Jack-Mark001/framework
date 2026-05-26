# 性能优化说明（精简）

本节汇总数据库索引与常见优化手段；详细改动背景可从 Git 历史中查阅已删除的长篇报告。

## 数据库索引

仓库提供 **`backend/src/main/resources/sql/add_indexes.sql`**，用于在消息、操作日志等表上补充复合索引，减轻列表与统计查询压力。

在已有库上执行：

```bash
mysql -u root -p framework_db < backend/src/main/resources/sql/add_indexes.sql
```

若提示索引已存在，可忽略或先 `SHOW INDEX FROM 表名` 核对。

## 应用侧要点（已实现方向）

- 文档浏览/下载计数等可采用异步或单条 `UPDATE` 减少读写往返。
- 消息未读数、批量已读等避免逐条更新，优先批量 SQL。
- 统计类接口避免循环多次查询，可合并为单次查询或视图。
- 前端列表搜索使用防抖，减少无效请求。

## 验证

启动前后端后，在浏览器开发者工具 Network 中观察 Dashboard、文档详情、消息列表等接口耗时；大数据量下对比执行 `add_indexes.sql` 前后的响应时间。
