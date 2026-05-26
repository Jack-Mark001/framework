# 文档管理系统 — 分主题 ER 图说明

本文档按 **业务逻辑层、身份认证与权限、文档上传与文件管理、活动类信息发布与维护、AI 文档分析、系统日志、数据合法性校验** 七个视角分别绘制 **Mermaid `erDiagram`**，便于答辩或架构说明。

**约定**

- **数据库实体**：与 `backend/src/main/resources/sql/init_complete.sql`、`new_features.sql` 及补丁脚本中的表结构一致（以实际已执行的库为准）。
- **非持久化实体**（如 JWT、本地文件目录、校验约束）：在图中以 **虚线含义** 或文字标注说明，**不对应物理表**。
- **「活动信息发布」**：本仓库 **无独立 `activity` / `announcement` 表**。与「信息发布与维护」最接近的落库能力是 **`message`（站内消息/系统通知）** 与 **`discussion_topic`（讨论主题）**，故该节 ER 以二者为主并注明边界。

---

## 1. 业务逻辑层（领域聚合 ↔ 持久化实体）

业务逻辑由 `service` / `service/impl` 编排；下图用 **领域聚合（逻辑块）** 与 **表** 的对应关系表达「业务层关心的数据轮廓」，**不是** Spring Bean 的类图。

```mermaid
erDiagram
  USER_ACCOUNT {
    string note "用户与资料聚合"
  }
  FOLDER_TREE {
    string note "目录与授权"
  }
  DOC_LIFECYCLE {
    string note "上传审核删除"
  }
  DOC_BODY {
    string note "在线正文版本"
  }
  DISCUSS {
    string note "主题与评论"
  }
  PERM {
    string note "文档与文件夹ACL"
  }
  INBOX {
    string note "站内消息"
  }
  AI_EXT {
    string note "摘要指纹OCR标签"
  }
  COLLAB {
    string note "协同会话"
  }
  ACCESS_METRICS {
    string note "访问统计"
  }

  user ||--o| user_profile : "1对0..1"
  user ||--o{ folder : "owner"
  user ||--o{ document : "author"
  folder ||--o{ document : "folder_id"

  document ||--o{ document_content : "正文"
  document ||--o{ audit_record : "审核"
  document ||--o{ discussion_topic : "可选关联"
  document ||--o{ document_access_log : "行为"
  document ||--o{ document_permission : "授权"
  document ||--o{ document_summary : "摘要"
  document ||--o{ document_fingerprint : "指纹"
  document ||--o{ ocr_text : "OCR页"
  document ||--o{ document_tag : "标签"
  document ||--o{ collaboration_session : "协同"

  user ||--o{ discussion_topic : "author"
  discussion_topic ||--o{ comment : "topic"
  user ||--o{ comment : "author"

  user ||--o{ folder_permission : "被授权"
  folder ||--o{ folder_permission : "目录ACL"

  user ||--o{ message : "receiver"
  user ||--o{ message : "sender_nullable"

  USER_ACCOUNT ||--|| user : "聚合根"
  USER_ACCOUNT ||--o| user_profile : "扩展"
  FOLDER_TREE ||--o{ folder : "树"
  FOLDER_TREE ||--o{ folder_permission : "ACL"
  DOC_LIFECYCLE ||--o{ document : "元数据"
  DOC_BODY ||--o{ document_content : "版本"
  DISCUSS ||--o{ discussion_topic : "主题"
  DISCUSS ||--o{ comment : "回复"
  PERM ||--o{ document_permission : "文档级"
  PERM ||--o{ folder_permission : "文件夹级"
  INBOX ||--o{ message : "消息"
  AI_EXT ||--o{ document_summary : "ext"
  AI_EXT ||--o{ document_fingerprint : "ext"
  AI_EXT ||--o{ ocr_text : "ext"
  AI_EXT ||--o{ document_tag : "ext"
  COLLAB ||--o{ collaboration_session : "ext"
  ACCESS_METRICS ||--o{ document_access_log : "ext"
```

**实现落点（便于对照代码）**：`UserService`、`UserProfileService`、`FolderService`、`DocumentService`、`DocumentContentService`、`DiscussionTopicService`、`CommentService`、`DocumentPermissionService`、`MessageService`、`QwenDocumentAnalyzeService` 及各类 `*ServiceImpl`。

---

## 2. 用户身份认证与权限校验

认证以 **JWT + Spring Security** 为主；**JWT 载荷不落库**。权限数据落在 **`user` 角色** 与 **`document_permission` / `folder_permission`**。

```mermaid
erDiagram
  JWT_CONTEXT {
    string subject
    string role
    string exp
    string note "非持久化"
  }

  user {
    bigint id PK
    varchar username UK
    varchar password "存储摘要"
    varchar role "admin/user"
    tinyint status
  }

  user_profile {
    bigint id PK
    bigint user_id FK UK
  }

  document_permission {
    bigint id PK
    bigint document_id FK
    bigint user_id FK
    varchar permission_type "read/write/admin"
    bigint granted_by FK
    datetime expire_time
  }

  folder_permission {
    bigint id PK
    bigint folder_id FK
    bigint user_id FK
    varchar permission_type
    bigint granted_by FK
    tinyint inheritable
    datetime expire_time
  }

  document {
    bigint id PK
    bigint author_id FK
  }

  folder {
    bigint id PK
    bigint owner_id FK
  }

  JWT_CONTEXT }o--|| user : "解析后绑定"

  user ||--o| user_profile : "fk_profile_user"
  user ||--o{ document : "作者默认权"
  user ||--o{ folder : "owner"

  document ||--o{ document_permission : "细粒度"
  user ||--o{ document_permission : "被授权人"
  user ||--o{ document_permission : "授权人SET_NULL"

  folder ||--o{ folder_permission : "目录ACL"
  user ||--o{ folder_permission : "被授权人"
  user ||--o{ folder_permission : "授权人SET_NULL"
```

**代码横切**：`SecurityConfig`、`JwtAuthenticationFilter`、`JwtUtils`、`SecurityUtils`；资源级校验 **`PermissionValidator`**（结合 `document` / `folder` 与 ACL 表）。

---

## 3. 文档上传与文件管理

文件二进制在 **`file.upload.path`（如 `./uploads`）**；库中 **`document.file_path`** 存相对路径，**与磁盘是一对一引用关系（无外键）**。

```mermaid
erDiagram
  LOCAL_UPLOAD_DIR {
    string path "配置项非表"
  }

  document {
    bigint id PK
    varchar title
    varchar file_name
    varchar file_path "相对路径"
    varchar file_type
    bigint file_size
    bigint author_id FK
    bigint folder_id FK
    varchar status
    tinyint deleted
  }

  folder {
    bigint id PK
    bigint owner_id FK
    bigint parent_id "逻辑树"
  }

  document_content {
    bigint id PK
    bigint document_id FK
    longtext content
    int version
  }

  user {
    bigint id PK
  }

  user ||--o{ document : "author"
  folder ||--o{ document : "folder SET_NULL"
  document ||--o{ document_content : "在线正文"
  LOCAL_UPLOAD_DIR }|..|{ document : "file_path指向"
```

**实现落点**：`FileStorageService`、`DocumentController` 上传、`DocumentServiceImpl` 元数据写入。

---

## 4. 活动信息发布与维护（站内消息 + 讨论主题）

> **说明**：无独立「活动/公告」业务表时，**系统向用户推送** 依赖 **`message`**（`message_type` 含 `SYSTEM` 等）；**用户侧话题** 依赖 **`discussion_topic` + `comment`**。若课程要求独立活动模块，需在库中新增表后再单独建 ER。

```mermaid
erDiagram
  user {
    bigint id PK
  }

  message {
    bigint id PK
    bigint sender_id FK "NULL=系统"
    bigint receiver_id FK
    varchar message_type "AUDIT_RESULT/SYSTEM/..."
    varchar title
    text content
    bigint related_id "多义"
    varchar related_type
    tinyint is_read
    tinyint priority
    datetime expire_time
    datetime create_time
  }

  discussion_topic {
    bigint id PK
    bigint document_id FK "可选NULL"
    varchar topic_kind "OPEN/DOCUMENT_ANCHOR"
    varchar title
    text content
    bigint author_id FK
    int reply_count
    int view_count
  }

  comment {
    bigint id PK
    bigint topic_id FK
    bigint document_id "冗余可空"
    text content
    bigint author_id FK
  }

  document {
    bigint id PK
    varchar title
  }

  user ||--o{ message : "receiver CASCADE"
  user ||--o{ message : "sender SET_NULL"
  user ||--o{ discussion_topic : "author"
  discussion_topic ||--o{ comment : "thread"
  user ||--o{ comment : "author"
  document ||--o{ discussion_topic : "可选关联SET_NULL"
```

---

## 5. AI 文档分析处理

分析结果写入扩展表；**DashScope API Key** 为环境变量 / 配置，**非表字段**。

```mermaid
erDiagram
  document {
    bigint id PK
    tinyint has_summary
    tinyint has_ocr
    tinyint duplicate_checked
  }

  document_summary {
    bigint id PK
    bigint document_id FK UK
    text summary_text
    varchar keywords
    varchar generated_by "manual/ai-auto/..."
    decimal confidence_score
  }

  document_fingerprint {
    bigint id PK
    bigint document_id FK UK
    varchar file_hash
    varchar content_hash
    bigint file_size
  }

  ocr_text {
    bigint id PK
    bigint document_id FK
    int page_number
    longtext extracted_text
    varchar processing_status
  }

  document_tag {
    bigint id PK
    bigint document_id FK
    varchar tag_name
    varchar tag_type "manual/ai-auto"
  }

  DASHSCOPE_CONFIG {
    string api_key_env "DEEPSEEK等非表"
  }

  document ||--o| document_summary : "1对0..1"
  document ||--o| document_fingerprint : "1对0..1"
  document ||--o{ ocr_text : "按页"
  document ||--o{ document_tag : "多标签"
  DASHSCOPE_CONFIG }o..o{ document_summary : "调用生成"
```

**实现落点**：`QwenDocumentAnalyzeService`、`DocumentSummaryService`、`OcrTextService`、`DocumentFingerprintService` 等。

---

## 6. 系统日志记录

区分 **运维审计 `operation_log`** 与 **文档行为 `document_access_log`**；二者均常关联 **`user`**。

```mermaid
erDiagram
  user {
    bigint id PK
  }

  operation_log {
    bigint id PK
    bigint user_id FK
    varchar operation_type "LOGIN/UPLOAD/..."
    varchar module "DOCUMENT/USER/..."
    bigint target_id "多义"
    varchar request_url
    varchar ip_address
    tinyint status
    datetime create_time
  }

  document_access_log {
    bigint id PK
    bigint document_id FK
    bigint user_id FK
    varchar action_type "view/download/edit"
    varchar ip_address
    datetime access_time
  }

  document {
    bigint id PK
  }

  user ||--o{ operation_log : "fk_op_log_user"
  user ||--o{ document_access_log : "accessor"
  document ||--o{ document_access_log : "被访问文档"
```

**实现落点**：`OperationLogService`、`DocumentAccessLogService` 及切面或 Controller 中的记录调用（以实际代码为准）。

---

## 7. 数据合法性校验

校验分三层：**Bean Validation（请求 DTO）**、**业务规则（Service + BusinessException）**、**数据库约束（非空/唯一/外键）**。下图用 **概念实体** 表达校验链路（**非物理表**）。

```mermaid
erDiagram
  HTTP_REQUEST {
    string body "JSON/multipart"
  }

  DTO_WITH_VALIDATION {
    string jakarta_validation "@Valid @NotNull等"
  }

  SERVICE_RULE {
    string domain_checks "状态流转权限"
  }

  DB_CONSTRAINT {
    string uk_fk_nn "唯一外键非空"
  }

  RESULT_ENVELOPE {
    int code
    string message
    object data
  }

  HTTP_REQUEST ||--|| DTO_WITH_VALIDATION : "反序列化"
  DTO_WITH_VALIDATION ||--o{ SERVICE_RULE : "通过后进入业务"
  SERVICE_RULE ||--o{ DB_CONSTRAINT : "持久化时约束"
  SERVICE_RULE ||--o| RESULT_ENVELOPE : "BusinessException"
  DB_CONSTRAINT ||--o| RESULT_ENVELOPE : "违反约束映射错误"
```

**实现落点**：Controller 方法参数校验、`GlobalExceptionHandler`、`BusinessException`、`PermissionValidator`、各 Service 中的显式判断。

---

## 渲染与维护

- 将各段 ` ```mermaid ` 复制到 [mermaid.live](https://mermaid.live) 可单独导出图片。
- 表结构变更后，请同步更新本文件与 `docs/ARCHITECTURE.md` 中的分域 ER。

---

**文档路径**：`framework/doc/业务域与横切能力_ER图.md`
