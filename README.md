# 文档管理系统

前后端分离的企业文档管理：上传与下载、文件夹、审核流、讨论区、协同会话、统计与权限扩展（文档/文件夹 ACL）、站内消息与 AI 摘要等扩展能力。

## 技术栈

| 端 | 技术 |
|----|------|
| 后端 | Spring Boot 3、MyBatis-Plus、Spring Security + JWT、MySQL 8 |
| 前端 | Vue 3、Vite、Vue Router、Pinia、Element Plus、Axios |

## 仓库结构

```
framework/
├── backend/                 # Spring Boot，默认端口 8080
├── frontend/                # Vite 开发服务器默认端口 3000，/api 代理到 8080
├── test/                    # 用户端/管理端测试说明与可选 HTTP 冒烟（见 test/README.md）
├── docs/
│   ├── QUICK_START.md       # 环境与启动（必读）
│   ├── ARCHITECTURE.md      # 分层架构与分域 ER 图
│   ├── DEPLOYMENT.md        # 部署、新功能脚本与生产注意点
│   └── PERFORMANCE.md       # 性能优化与索引（可选）
└── README.md                # 本文件
```

## 快速开始

详见 **[docs/QUICK_START.md](docs/QUICK_START.md)**（数据库初始化、修改 `application.yml`、启动后端与前端、演示账号）。

## 其它文档

- **手工测试（用户端 / 管理端）**：[test/README.md](test/README.md)
- **架构与数据库关系**：[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)（含 Mermaid ER 图；表结构以 `backend/src/main/resources/sql/init_complete.sql` + `new_features.sql` 为准）。
- **部署与扩展表**：[docs/DEPLOYMENT.md](docs/DEPLOYMENT.md)。
- **SQL 脚本说明**：[backend/src/main/resources/sql/README.md](backend/src/main/resources/sql/README.md)。

## 配置提示

- **数据库**：`backend/src/main/resources/application.yml` 中 `spring.datasource`。
- **上传目录**：`file.upload.path`（默认 `./uploads`，相对后端进程工作目录）。
- **JWT**：生产环境务必修改 `jwt.secret`。
- **DashScope / AI**：环境变量 `DEEPSEEK`、`deepseek` 或 `DASHSCOPE_API_KEY`（见 `application.yml` 注释）。

## API 探索

后端启用 SpringDoc 时，可在服务启动后访问 Swagger UI（路径见 `application.yml` 中 `springdoc.swagger-ui.path`，默认 `/swagger-ui.html`）。

---

文档索引已收敛到 `docs/` 目录；历史过程类 Markdown 已从项目根目录移除以减少重复。
