# 部署指南（扩展功能与生产注意）

本文档说明在 **已有 `init_complete.sql` + `new_features.sql` 初始化** 的前提下，如何执行扩展脚本、验证新表与接口，以及部署时的常见问题。首次建库与启动顺序见 **[QUICK_START.md](./QUICK_START.md)**。

## 前置要求

- Java 17+、Maven 3.6+、MySQL 8.0+
- Node.js（前端构建或开发时需要）

## 仅追加扩展表（已有旧库）

若数据库已是较早版本，需要补齐权限、消息、资料、AI 相关表及字段：

### Windows

在资源管理器中双击执行，或在命令行：

```cmd
cd backend\src\main\resources\sql
execute_new_features.bat
```

### Linux / macOS

```bash
cd backend/src/main/resources/sql
chmod +x execute_new_features.sh
./execute_new_features.sh
```

### 手动执行

```bash
mysql -u root -p framework_db < backend/src/main/resources/sql/new_features.sql
```

### 验证

```sql
SHOW TABLES FROM framework_db LIKE '%permission%';
SHOW TABLES FROM framework_db LIKE '%message%';
SHOW TABLES FROM framework_db LIKE '%profile%';
-- 预期包含 user_profile, document_permission, folder_permission, operation_log, message 等
DESCRIBE document;
-- 预期含 has_summary, has_ocr, duplicate_checked（由 new_features 补丁）
```

## 编译与启动后端

```bash
cd backend
mvn clean install -DskipTests
mvn spring-boot:run
```

启动成功后默认 **`http://localhost:8080`**。Swagger UI 路径见 `application.yml` 中 `springdoc.swagger-ui.path`（常见为 `/swagger-ui.html`）。

## 接口抽样验证

在 Swagger 或 HTTP 客户端中按需验证（需登录或 token 的接口以实际安全配置为准）：

- `GET /api/profile/me?userId=1` — 用户资料  
- `GET /api/profile/messages?userId=1&current=1&size=10` — 消息列表  
- `GET /api/profile/messages/unread-count?userId=1` — 未读数  

权限相关：`/api/document/permission/**` 等（以 Controller 映射为准）。

## 常见问题

**脚本执行失败 / Access denied**  
检查 MySQL 服务与账号密码；Windows 可 `net start MySQL80`（名称因安装而异）。

**Maven 依赖解析失败**  
执行 `mvn clean`，必要时配置国内镜像后重试。

**8080 端口占用**  
修改 `application.yml` 的 `server.port`，并同步前端开发代理目标端口。

**Swagger 404**  
确认应用已启动；部分版本 UI 路径为 `/swagger-ui/index.html`。

**异步（`@Async`）不生效**  
确认启动类含 `@EnableAsync`，且异步方法通过 Spring 代理调用（避免同类内直接 `this.` 调用）。

## 性能与索引

批量数据或统计变慢时，执行：

```bash
mysql -u root -p framework_db < backend/src/main/resources/sql/add_indexes.sql
```

说明见 **[PERFORMANCE.md](./PERFORMANCE.md)**。

## 相关文档

| 文档 | 用途 |
|------|------|
| [QUICK_START.md](./QUICK_START.md) | 全新安装、演示账号、前后端启动 |
| [ARCHITECTURE.md](./ARCHITECTURE.md) | 分层说明与分域 ER 图 |
| [PERFORMANCE.md](./PERFORMANCE.md) | 索引与优化要点 |
| [../backend/src/main/resources/sql/README.md](../backend/src/main/resources/sql/README.md) | SQL 脚本索引 |
