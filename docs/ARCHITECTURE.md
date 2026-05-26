# 文档管理系统 — 总体架构说明

本文档概括 **前端表现层 → 接口层 → 业务逻辑层 → 数据访问层 → 数据库层** 的职责、技术栈与衔接方式，并给出 **ER 图绘制** 时应依据的脚本与实体关系（可直接对照 SQL 或导入建模工具）。

---

## 1. 分层总览与连接关系

整体为 **前后端分离**：浏览器中的 Vue 应用通过 **HTTP + JSON**（及少量 `multipart/form-data`、文件 Blob）访问 Spring Boot 提供的 **`/api/**` REST 接口；后端经 **MyBatis-Plus** 访问 **MySQL**；文件二进制存放在配置的本地目录（与数据库中的相对路径字段对应）。

```mermaid
flowchart TB
  subgraph PL["前端表现层 Presentation"]
    Vue["Vue 3 + Vue Router + Pinia"]
    EP["Element Plus UI"]
    Axios["Axios request.js baseURL=/api"]
  end

  subgraph IL["接口表现层 API / Web"]
    Ctrl["@RestController\n@RequestMapping /api/..."]
    Sec["Spring Security + JWT Filter"]
    GF["GlobalExceptionHandler"]
  end

  subgraph BL["业务逻辑层 Business"]
    Svc["Service / *ServiceImpl"]
    Util["PermissionValidator\nFileStorageService\nQwenDocumentAnalyzeService 等"]
  end

  subgraph DAL["数据访问层 Persistence"]
    MP["MyBatis-Plus BaseMapper"]
    Ent["Entity ↔ 表名映射"]
  end

  subgraph DB["数据库层 Database"]
    MySQL[("MySQL framework_db")]
    FS["本地文件 uploads/\n与 document.file_path 对应"]
  end

  Vue --> EP
  EP --> Axios
  Axios -->|"Bearer JWT\n代理 :3000→8080"| Sec
  Sec --> Ctrl
  Ctrl --> Svc
  Ctrl --> Util
  Svc --> MP
  MP --> Ent
  Ent --> MySQL
  Util --> FS
  Ctrl --> FS
```

**开发时典型链路**

| 环节 | 说明 |
|------|------|
| 前端 dev server | Vite 默认 `http://localhost:3000`，`vite.config.js` 将 `/api` **代理**到 `http://localhost:8080` |
| 鉴权 | 登录后 `localStorage.token` → Axios 请求头 `Authorization: Bearer <token>` |
| 统一响应 | 后端多为 `Result<T>`（`code` / `message` / `data`），前端 `request.js` 拦截器统一处理 |

---

## 2. 前端表现层（Presentation）

| 项目 | 说明 |
|------|------|
| **路径** | `framework/frontend/` |
| **框架** | Vue 3（Composition API）、**Vue Router**、**Pinia** |
| **UI** | **Element Plus**、**@element-plus/icons-vue** |
| **构建** | **Vite**（`vite.config.js`，别名 `@` → `src`） |
| **HTTP** | **Axios**（`src/utils/request.js`，`baseURL: '/api'`） |
| **页面组织** | `src/views/`：`Login.vue`；`user/` 用户端布局与子页面；`admin/` 管理端 |
| **路由** | `src/router/index.js`（`/user/**`、`/admin/**`，`meta.requiresAuth` / `requiresAdmin`） |
| **接口封装** | `src/api/*.js`（`user.js`、`document.js`、`folder.js`、`discussion.js`、`analytics.js`、`stats.js`、`profile.js`、`collaboration.js`） |

前端 **不直接连接数据库**；所有业务数据与文件上传均经 **`/api`** 走后端。

---

## 3. 接口表现层（API / Controller）

| 项目 | 说明 |
|------|------|
| **路径** | `framework/backend/src/main/java/com/example/framework/controller/` |
| **职责** | 接收 HTTP 请求、参数校验、调用 Service、组装 `Result`、文件下载时返回 `ResponseEntity` |
| **安全** | `SecurityConfig`：除登录/注册等白名单外均需认证；**JWT** 由 `JwtAuthenticationFilter` 解析并写入 `SecurityContext` |
| **主要控制器** | `UserController`、`DocumentController`、`DocumentContentController`、`FolderController`、`SearchController`、`DiscussionController`、`CollaborationController`、`AnalyticsController`、`StatsController`、`ProfileController` |

Controller **不写复杂业务规则**（复杂校验多在 **PermissionValidator**、Service 中）。

---

## 4. 业务逻辑层（Business / Service）

| 项目 | 说明 |
|------|------|
| **路径** | `framework/backend/src/main/java/com/example/framework/service/` 及 `service/impl/` |
| **职责** | 文档生命周期（上传、审核、删除逻辑删除）、协同、讨论、统计查询等 |
| **典型类** | `DocumentServiceImpl`、`UserService`、`FolderService`、`DiscussionService`、`QwenDocumentAnalyzeService`（调用通义千问）等 |
| **横切组件** | `PermissionValidator`（文档/文件夹权限）、`FileStorageService`（本地文件存删）、`JwtUtils` 等 |

Service 通过 **Mapper** 访问数据库，**不手写 JDBC**（由 MyBatis-Plus 完成 SQL 映射）。

---

## 5. 数据访问层（Persistence / Mapper）

| 项目 | 说明 |
|------|------|
| **路径** | `framework/backend/src/main/java/com/example/framework/mapper/` |
| **技术** | **MyBatis-Plus**：接口继承 `BaseMapper<Entity>`，实体与表映射 |
| **实体** | `framework/backend/src/main/java/com/example/framework/entity/` |
| **配置** | `application.yml` 中 `mybatis-plus.mapper-locations`、`type-aliases`（若配置） |

逻辑删除等全局策略在 `application.yml` 的 `mybatis-plus.global-config.db-config` 中与实体 `@TableLogic` 配合。

---

## 6. 数据库层（Database + 文件存储）

| 项目 | 说明 |
|------|------|
| **RDBMS** | **MySQL**，库名示例：`framework_db`（见 `application.yml`） |
| **脚本来源** | `framework/backend/src/main/resources/sql/`：`init_complete.sql`、`create_tables.sql`、`new_features.sql`、`patch_*.sql` 等 |
| **文件存储** | `file.upload.path`（默认 `./uploads`），与 `document.file_path` 相对路径对应 |

**注意**：实际库表可能随执行的补丁脚本略有差异，画 ER 图时应以 **当前库结构** 或 **已执行的合并脚本** 为准；下面关系以 `init_complete.sql` + `new_features.sql` 为主干。

---

## 7. 画 ER 图：应对齐的「框架」与脚本

### 7.1 建议的信息来源（优先级）

1. **线上/本地真实库**：用 Navicat、DBeaver、MySQL Workbench 等对 `framework_db` **逆向工程**生成 ER 图（最准确）。
2. **仓库 SQL**：以 `sql/init_complete.sql`（核心表 + 外键）为基础，再叠加 `sql/new_features.sql`（权限、消息、摘要等扩展表）。
3. **实体类**：`entity/*.java` 中的 `@TableName` 与字段对应表名、列名（下划线由 MyBatis 驼峰映射）。

### 7.2 全表清单（按业务域拆分）

下列表名与「脚本主干」一致：`init_complete.sql` + `new_features.sql`。旧版 `create_tables.sql` 中个别列名（如讨论主题 `creator_id`）可能与当前实体不一致，**以 init / new_features 及实体为准**。

| 域 | 表名 | 脚本位置 | 说明 |
|----|------|----------|------|
| 用户与资料 | `user` | init_complete | 账号、角色、密码重置令牌等 |
| 用户与资料 | `user_profile` | new_features | 头像、昵称、部门等扩展（`user_id` 唯一） |
| 文件夹 | `folder` | init_complete | 树形目录，`parent_id` 为逻辑父子（**无外键**），`owner_id` → `user` |
| 文件夹权限 | `folder_permission` | new_features | 文件夹级授权，`inheritable` 控制是否向下继承 |
| 文档核心 | `document` | init_complete + new_features | 元数据与状态；`has_summary` / `has_ocr` / `duplicate_checked` 见 new_features |
| 文档正文 | `document_content` | init_complete | 在线正文与版本 |
| 审核 | `audit_record` | init_complete | 审核流水，`action`：approve/reject |
| 协同 | `collaboration_session` | init_complete | 谁在编辑哪篇文档 |
| 讨论 | `discussion_topic` | init_complete | 文档下讨论主题 |
| 讨论 | `comment` | init_complete | 主题下评论，`parent_id` 楼中楼（逻辑，无外键） |
| 访问统计 | `document_access_log` | init_complete | view/download/edit |
| 文档权限 | `document_permission` | new_features | 文档级授权，`granted_by` 可空 |
| 运维审计 | `operation_log` | new_features | 接口级操作日志，`target_id` 多义 |
| 消息 | `message` | new_features | 站内信，`related_id` + `related_type` 多义 |
| AI / 检索扩展 | `document_summary` | new_features | 摘要（每文档一行） |
| AI / 检索扩展 | `document_fingerprint` | new_features | 文件/内容哈希 |
| AI / 检索扩展 | `ocr_text` | new_features | 按页 OCR |
| AI / 检索扩展 | `document_tag` | new_features | 规范化标签行 |

**非数据库实体**：JWT、会话状态等仅存应用层，不出现在 ER 图中。

### 7.3 分域 ER 图（Mermaid，各自独立）

下列每一段可单独复制到支持 Mermaid 的编辑器或 [mermaid.live](https://mermaid.live) 渲染；关系标签与 `ON DELETE` 行为与 SQL 一致（`CASCADE` / `SET NULL` 等）。

#### 7.3.1 用户与资料扩展

```mermaid
erDiagram
  user {
    bigint id PK
    varchar username UK "唯一"
    varchar password
    varchar email UK "可空唯一"
    varchar phone
    varchar role "admin/user"
    tinyint status "1正常 0禁用"
    varchar password_reset_token
    datetime password_reset_expire
    datetime last_password_change
    datetime create_time
    datetime update_time
  }

  user_profile {
    bigint id PK
    bigint user_id FK UK "一对一"
    varchar avatar
    varchar nickname
    tinyint gender
    date birthday
    varchar department
    varchar position
    text bio
    tinyint phone_verified
    tinyint email_verified
    datetime last_login_time
    varchar last_login_ip
    datetime create_time
    datetime update_time
  }

  user ||--|| user_profile : "fk_profile_user CASCADE"
```

#### 7.3.2 文件夹树与文件夹权限

```mermaid
erDiagram
  user {
    bigint id PK
  }

  folder {
    bigint id PK
    varchar name
    bigint parent_id "0=根，逻辑父子无外键"
    bigint owner_id FK
    varchar owner_name
    varchar description
    int sort_order
    tinyint deleted
    datetime create_time
    datetime update_time
  }

  folder_permission {
    bigint id PK
    bigint folder_id FK
    bigint user_id FK
    varchar permission_type "read/write/admin"
    bigint granted_by FK "SET NULL"
    tinyint inheritable
    datetime expire_time
    datetime create_time
    datetime update_time
  }

  user ||--o{ folder : "fk_folder_owner CASCADE"
  folder ||--o{ folder_permission : "fk_folder_perm_folder CASCADE"
  user ||--o{ folder_permission : "fk_folder_perm_user CASCADE"
  user ||--o{ folder_permission : "fk_folder_perm_granted_by SET NULL"
```

#### 7.3.3 文档核心（文档 ↔ 用户 ↔ 文件夹）

```mermaid
erDiagram
  user {
    bigint id PK
  }

  folder {
    bigint id PK
  }

  document {
    bigint id PK
    varchar title
    text description
    varchar file_name
    varchar file_path
    varchar file_type
    bigint file_size
    varchar category
    varchar tags "逗号分隔"
    bigint author_id FK
    varchar author_name
    bigint folder_id FK "SET NULL"
    varchar status "draft/pending/approved/rejected/archived"
    int view_count
    int download_count
    tinyint deleted
    datetime delete_time
    tinyint has_summary
    tinyint has_ocr
    tinyint duplicate_checked
    datetime create_time
    datetime update_time
  }

  user ||--o{ document : "fk_document_author CASCADE"
  folder ||--o{ document : "fk_document_folder SET NULL"
```

#### 7.3.4 文档正文与版本

```mermaid
erDiagram
  document {
    bigint id PK
  }

  document_content {
    bigint id PK
    bigint document_id FK
    longtext content
    int version
    datetime create_time
    datetime update_time
  }

  document ||--o{ document_content : "fk_content_document CASCADE"
```

#### 7.3.5 审核流程

```mermaid
erDiagram
  document {
    bigint id PK
    varchar status
  }

  user {
    bigint id PK
  }

  audit_record {
    bigint id PK
    bigint document_id FK
    bigint auditor_id FK
    varchar auditor_name
    varchar action "approve/reject"
    text comment
    datetime create_time
  }

  document ||--o{ audit_record : "fk_audit_document CASCADE"
  user ||--o{ audit_record : "fk_audit_auditor CASCADE"
```

#### 7.3.6 协同编辑会话

```mermaid
erDiagram
  document {
    bigint id PK
  }

  user {
    bigint id PK
  }

  collaboration_session {
    bigint id PK
    bigint document_id FK
    bigint user_id FK
    varchar session_id
    int cursor_position
    datetime last_active_time
    datetime create_time
  }

  document ||--o{ collaboration_session : "fk_collab_document CASCADE"
  user ||--o{ collaboration_session : "fk_collab_user CASCADE"
```

#### 7.3.7 讨论区（主题与评论）

```mermaid
erDiagram
  document {
    bigint id PK
  }

  user {
    bigint id PK
  }

  discussion_topic {
    bigint id PK
    bigint document_id FK
    varchar title
    text content
    bigint author_id FK
    varchar author_name
    int reply_count
    int view_count
    tinyint pinned
    tinyint locked
    datetime create_time
    datetime update_time
  }

  comment {
    bigint id PK
    bigint topic_id FK
    text content
    bigint author_id FK
    varchar author_name
    bigint parent_id "0顶层，逻辑引用"
    int like_count
    datetime create_time
    datetime update_time
  }

  document ||--o{ discussion_topic : "fk_topic_document CASCADE"
  user ||--o{ discussion_topic : "fk_topic_author CASCADE"
  discussion_topic ||--o{ comment : "fk_comment_topic CASCADE"
  user ||--o{ comment : "fk_comment_author CASCADE"
```

#### 7.3.8 文档访问日志（行为统计）

```mermaid
erDiagram
  document {
    bigint id PK
  }

  user {
    bigint id PK
  }

  document_access_log {
    bigint id PK
    bigint document_id FK
    bigint user_id FK
    varchar action_type "view/download/edit"
    varchar ip_address
    varchar user_agent
    datetime access_time
  }

  document ||--o{ document_access_log : "fk_log_document CASCADE"
  user ||--o{ document_access_log : "fk_log_user CASCADE"
```

#### 7.3.9 文档级权限

```mermaid
erDiagram
  document {
    bigint id PK
  }

  user {
    bigint id PK
  }

  document_permission {
    bigint id PK
    bigint document_id FK
    bigint user_id FK
    varchar permission_type "read/write/admin"
    bigint granted_by FK "SET NULL"
    datetime expire_time
    datetime create_time
    datetime update_time
  }

  document ||--o{ document_permission : "fk_perm_document CASCADE"
  user ||--o{ document_permission : "fk_perm_user CASCADE"
  user ||--o{ document_permission : "fk_perm_granted_by SET NULL"
```

#### 7.3.10 操作日志（运维审计）

```mermaid
erDiagram
  user {
    bigint id PK
  }

  operation_log {
    bigint id PK
    bigint user_id FK
    varchar user_name
    varchar operation_type
    varchar module
    bigint target_id "多义"
    varchar target_name
    text description
    varchar request_method
    varchar request_url
    varchar ip_address
    varchar user_agent
    int execution_time
    tinyint status
    text error_message
    json extra_data
    datetime create_time
  }

  user ||--o{ operation_log : "fk_op_log_user CASCADE"
```

#### 7.3.11 站内消息

```mermaid
erDiagram
  user {
    bigint id PK
  }

  message {
    bigint id PK
    bigint sender_id FK "SET NULL 系统消息"
    varchar sender_name
    bigint receiver_id FK
    varchar message_type
    varchar title
    text content
    bigint related_id "多义"
    varchar related_type
    tinyint is_read
    datetime read_time
    tinyint priority
    datetime expire_time
    datetime create_time
  }

  user ||--o{ message : "fk_msg_sender SET NULL"
  user ||--o{ message : "fk_msg_receiver CASCADE"
```

#### 7.3.12 AI 与检索扩展（摘要 / 指纹 / OCR / 标签）

```mermaid
erDiagram
  document {
    bigint id PK
  }

  document_summary {
    bigint id PK
    bigint document_id FK UK
    text summary_text
    varchar keywords
    varchar algorithm_version
    decimal confidence_score
    varchar generated_by
    datetime create_time
    datetime update_time
  }

  document_fingerprint {
    bigint id PK
    bigint document_id FK UK
    varchar file_hash
    varchar content_hash
    bigint file_size
    decimal similarity_threshold
    datetime create_time
  }

  ocr_text {
    bigint id PK
    bigint document_id FK
    int page_number
    longtext extracted_text
    decimal confidence_score
    varchar language
    varchar processing_status
    text error_message
    int processing_time
    datetime create_time
    datetime update_time
  }

  document_tag {
    bigint id PK
    bigint document_id FK
    varchar tag_name
    varchar tag_type
    decimal confidence_score
    datetime create_time
  }

  document ||--o| document_summary : "fk_summary_document CASCADE"
  document ||--o| document_fingerprint : "fk_fingerprint_document CASCADE"
  document ||--o{ ocr_text : "fk_ocr_document CASCADE"
  document ||--o{ document_tag : "fk_tag_document CASCADE"
```

### 7.4 全局关系鸟瞰（可选，仅连线）

若需要一页总览各域之间的外键衔接（不含字段细节），可使用下图；**详细字段仍以 7.3 各小节为准**。

```mermaid
erDiagram
  user ||--o{ folder : owner
  user ||--o{ document : author
  folder ||--o{ document : contains

  document ||--o{ document_content : body
  document ||--o{ audit_record : audits
  document ||--o{ collaboration_session : collab
  document ||--o{ discussion_topic : topics
  document ||--o{ document_access_log : access
  document ||--o{ document_permission : doc_perm
  document ||--o{ document_summary : summary
  document ||--o{ document_fingerprint : fingerprint
  document ||--o{ ocr_text : ocr
  document ||--o{ document_tag : tags

  user ||--o{ audit_record : auditor
  user ||--o{ collaboration_session : participant
  user ||--o{ discussion_topic : topic_author
  user ||--o{ comment : comment_author
  user ||--o{ document_access_log : accessor
  user ||--o{ document_permission : grantee
  user ||--o{ folder_permission : folder_grantee
  user ||--|| user_profile : profile
  user ||--o{ operation_log : operator
  user ||--o{ message : sender
  user ||--o{ message : receiver

  folder ||--o{ folder_permission : folder_acl

  discussion_topic ||--o{ comment : replies
```

---

## 8. 附录：前后端模块对照（便于查接口）

| 前端 `src/api` | 后端 Controller（示例前缀） | 说明 |
|----------------|-----------------------------|------|
| `user.js` | `/api/user/**` | 登录、注册 |
| `document.js` | `/api/document/**` | 文档 CRUD、上传、下载、审核流、AI 分析 |
| `folder.js` | `/api/folder/**` 或同类 | 文件夹 |
| `discussion.js` | `/api/discussion/**` 或同类 | 讨论与评论 |
| `analytics.js` / `stats.js` | `AnalyticsController`、`StatsController` | 统计分析 |
| `profile.js` | `ProfileController` | 用户资料等 |
| `collaboration.js` | `CollaborationController` | 协同编辑会话 |

具体路径以各 `*Controller` 上 `@RequestMapping` 与方法映射为准。

---

## 9. 小结

| 层级 | 技术角色 |
|------|-----------|
| **前端表现层** | Vue3 + Element Plus + Axios，页面与路由在 `frontend/src` |
| **接口表现层** | Spring MVC Controller + JWT 安全 + 统一异常 |
| **业务逻辑层** | Service、权限与文件、外部 AI 调用 |
| **数据访问层** | MyBatis-Plus Mapper + Entity |
| **数据库层** | MySQL + 本地 `uploads` 文件；ER 以 **`sql/init_complete.sql`**、**`sql/new_features.sql`** 及实际库为准 |

按第 7 节表清单与 **分域 Mermaid ER 图（7.3）** 可逐项对照脚本完成建模；需要一页总览时再使用 7.4。
