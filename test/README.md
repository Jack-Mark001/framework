# 测试说明总览

本目录包含**用户端**与**管理员端**的手工测试文档，以及可选的 HTTP 冒烟请求示例。项目为前后端分离：**两个服务端口**指后端 API 与前端页面，并非两套独立前端工程。

## 两个端口分别是什么

| 服务 | 默认端口 | 说明 |
|------|------------|------|
| **后端 API** | `8080` | Spring Boot，见 `backend/src/main/resources/application.yml` 中 `server.port`。 |
| **前端 SPA** | `3000` | Vite 开发服务器，见 `frontend/vite.config.js`；已设 **`strictPort: true`**，3000 被占用时**不会**静默改用 3001，而是报错（需先结束占用端口的旧 Node 进程）。 |

前端通过代理将 **`/api`** 转发到 `http://localhost:8080`，因此日常测试请**始终从 3000 打开页面**，不要直接对 8080 打开前端路由（无静态页）。

若你曾关闭 `strictPort` 或手动指定其它端口，请把下文中的 `3000` 替换为实际端口，并在 `vite.config.js` 与 `backend` 的 CORS（`SecurityConfig`）中保持一致。

## 文档索引

| 文件 | 内容 |
|------|------|
| [USER_CLIENT_TEST.md](./USER_CLIENT_TEST.md) | 普通用户（`/user/*`）功能：如何测、测什么、完善度说明 |
| [ADMIN_CLIENT_TEST.md](./ADMIN_CLIENT_TEST.md) | 管理员（`/admin/*`）功能：如何测、测什么、完善度说明 |
| [FEATURE_COMPLETENESS.md](./FEATURE_COMPLETENESS.md) | 全功能矩阵与已知占位/风险项 |
| [http/api-smoke.http](./http/api-smoke.http) | VS Code / JetBrains REST Client 可选：开放接口冒烟 |

## 测试前准备（必读）

1. MySQL 已建库并执行 **`backend/src/main/resources/sql/init_complete.sql`** 与 **`new_features.sql`**（见 `docs/QUICK_START.md`）。  
2. 若讨论区、系统公告等报缺表/缺列，按 `backend/src/main/resources/sql/README.md` 执行对应 `patch_*.sql`。  
3. 启动后端：`cd framework/backend` → `mvn spring-boot:run`。  
4. 启动前端：`cd framework/frontend` → `npm run dev`。  
5. 建议准备账号：**管理员** `admin`、**普通用户** `user1`（密码演示环境常用 `123456`，以你库中实际哈希为准），或自行注册普通用户。

## 自动化说明

当前仓库**未集成** JUnit / Playwright 等自动化套件；`mvn test` 与 `npm test` 无默认用例。交付物以**可重复执行的手工步骤**与**接口冒烟文件**为主。后续可在本目录下增加 `e2e/` 或 `backend/src/test/java` 再扩展。
