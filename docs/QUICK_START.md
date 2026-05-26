# 快速启动指南

下文路径均以 **`framework/`** 为项目根目录（与 `backend`、`frontend`、`docs` 同级）。

## 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Node.js 18+（或 16+，建议使用 LTS）

## 第一步：创建数据库并导入脚本

在 MySQL 中创建库（若不存在）：

```sql
CREATE DATABASE IF NOT EXISTS framework_db
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

在项目根目录外的终端执行（按你的安装调整 `mysql` 路径与账号）：

```bash
mysql -u root -p framework_db < backend/src/main/resources/sql/init_complete.sql
mysql -u root -p framework_db < backend/src/main/resources/sql/new_features.sql
```

`init_complete.sql` 建核心表与外键；`new_features.sql` 增加权限、消息、资料扩展、AI 相关表及对 `document` 等表的字段补丁。

### 可选：演示账号（密码均为 `123456`，存储为 MD5）

若需要与课堂演示一致的账号，在导入上述脚本后执行：

```sql
USE framework_db;

INSERT INTO `user` (`username`, `password`, `email`, `role`, `status`) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', 'admin@example.com', 'admin', 1),
('user1', 'e10adc3949ba59abbe56e057f20f883e', 'user1@example.com', 'user', 1);

INSERT INTO `user_profile` (`user_id`, `nickname`, `gender`)
SELECT id, username, 0 FROM `user`
WHERE id NOT IN (SELECT user_id FROM `user_profile`);
```

也可跳过此步，直接使用前端「注册」创建用户。

### 可选：性能相关索引

若数据量较大，可按需执行：

```bash
mysql -u root -p framework_db < backend/src/main/resources/sql/add_indexes.sql
```

详见 [PERFORMANCE.md](./PERFORMANCE.md)。

## 第二步：配置后端

编辑 `backend/src/main/resources/application.yml`，确认数据源账号密码与本地 MySQL 一致：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/framework_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 你的密码
```

AI 能力需要时可配置环境变量（名称兼容见该文件中 `dashscope` 段注释）。

## 第三步：启动后端

```bash
conda activate doc_system
```



```bash
cd F:\aaasomehomework\code\framework\framework\backend; mvn spring-boot:run
```

看到 Spring Boot 启动完成日志后，后端监听 **`http://localhost:8080`**。

## 第四步：启动前端

新开终端：

```bash
# 切换到 frontend 目录
cd F:\aaasomehomework\code\framework\framework\frontend

# 启动前端
npm run dev
```

开发服务器默认为 **`http://localhost:3000`**，`vite.config.js` 已将 **`/api`** 代理到 `http://localhost:8080`。

## 第五步：访问系统

浏览器打开 **`http://localhost:3000`**，使用演示账号或自行注册账号登录。

## 验证后端是否正常

例如（未登录接口若受保护可能返回 401，属预期）：

```text
http://localhost:8080/v3/api-docs
```

具体开放路径以 `SecurityConfig` 为准。

## 常见问题

| 现象 | 处理方向 |
|------|----------|
| 无法连接数据库 | 检查 MySQL 服务、`application.yml` 密码、库名是否为 `framework_db` |
| 8080 被占用 | 修改 `application.yml` 的 `server.port`，并同步前端代理目标端口 |
| 前端接口 404 | 确认通过 Vite 访问（3000 端口）或使用正确 `/api` 前缀；勿混用旧文档中的 5173 端口说明 |
| 前端端口变成 3001、3002 | 多为上次 `npm run dev` 的 Node 未退出仍占用 3000。请在运行前端的终端按 **Ctrl+C** 结束，或在任务管理器结束对应 **Node.js** 进程；当前 `vite.config.js` 已设 **`strictPort: true`**，占用时会报错而不是静默换端口 |
| 缺表或列报错 | 确认已执行 `init_complete.sql` 与 `new_features.sql`；扩展部署见 [DEPLOYMENT.md](./DEPLOYMENT.md) |

更完整的项目说明见仓库根目录 **[README.md](../README.md)**；架构与 ER 图见 **[ARCHITECTURE.md](./ARCHITECTURE.md)**。
