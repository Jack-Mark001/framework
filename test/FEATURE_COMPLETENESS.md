# 功能完善度矩阵（用户端 / 管理员端）

以下为截至当前代码结构的归纳，用于测试评审与排期；**「完善」**表示主流程已接后端且可闭环，**「部分」**表示有占位或依赖环境，**「未接」**表示无后端或纯前端演示。

## 用户端 `/user/*`

| 模块 | 路由 | 完善度 | 说明 |
|------|------|--------|------|
| 登录/注册 | `/login` | 完善 | JWT、角色分流（admin→管理端，user→用户端）。 |
| 首页 | `/user/dashboard` | 完善 | 统计与最近文档依赖后端；失败时有降级逻辑（见控制台 warn）。 |
| 系统公告 | 首页顶部 | 完善 | 依赖 `system_basic_settings` 表与 `GET /api/system/basic`。 |
| 文档管理 | `/user/documents` | 完善 | 列表、状态、权限相关操作以实际接口为准。 |
| 上传文档 | `/user/upload` | 完善 | 表单上传与审核流配合。 |
| 极速上传 | `/user/upload/quick` | 完善 | 简化上传流程。 |
| 个人空间/文件夹 | `/user/space` | 完善 | 文件夹 CRUD 与树形展示。 |
| 文档搜索 | `/user/search` | 完善 | 依赖搜索接口与权限。 |
| 文档详情/阅读/评论 | `/user/document/:id` 等 | 完善 | 评论依赖讨论区锚点主题；需已通过审核的文档等前置数据。 |
| 在线编辑 | `/user/editor/:id` | 部分 | WebSocket 协同与内容保存需后端与网络正常。 |
| 讨论区 | `/user/discussion` | 完善 | 依赖 `discussion_topic` / `comment` 等表结构版本与 `init`/patch 一致。 |
| 个人中心菜单 | 顶栏下拉 | 未接 | 「个人中心」为占位入口，无独立路由页。 |
| 首页「个人设置」快捷入口 | Dashboard | 未接 | 卡片无路由绑定，点击无跳转。 |

## 管理员端 `/admin/*`

| 模块 | 路由 | 完善度 | 说明 |
|------|------|--------|------|
| 数据分析 | `/admin/dashboard` | 完善 | ECharts + 统计接口；首包较大属正常。 |
| 系统公告 | 管理首页顶部 | 完善 | 与普通用户同源配置。 |
| 用户管理 | `/admin/users` | 完善 | 分页、增删改、启停。 |
| 文档审核 | `/admin/audit` | 完善 | 待审/通过/拒绝与筛选。 |
| 操作日志 | `/admin/operation-logs` | 完善 | 分页筛选；用户 ID 已避免 `NaN` 传参。 |
| 系统配置 | `/admin/settings` | 部分 | **基础配置**（名称、Logo 预览、公告、维护开关）已接 `PUT /api/admin/system/basic`；存储/安全/邮件 Tab 仍为保存提示级占位；邮件测试待实现。 |

## 横切与风险

- **数据库脚本**：表结构必须与实体一致，否则接口 500（参见 `sql/patch_discussion_schema_alignment.sql`、`patch_system_basic_settings.sql` 等）。  
- **AI 能力**：依赖环境变量与 DashScope Key，未配置时相关接口可能失败或降级，测试时单独记录。  
- **CORS**：默认允许 `localhost:3000`；改端口需同步 `SecurityConfig`。
