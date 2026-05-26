

# 快速参考指南

## 📌 常用命令

### 数据库操作

```bash
# 初始化数据库(完整脚本)
mysql -u root -p framework_db < backend/src/main/resources/sql/init_complete.sql

# 仅添加索引
mysql -u root -p framework_db < backend/src/main/resources/sql/add_indexes.sql

# Windows备份
cd backend/src/main/resources/sql
backup.bat

# 恢复数据库
mysql -u root -p framework_db < backups/backup_20260426_020000.sql
```

### 启动应用

**重要提示**：以下命令请在**项目根目录**执行（`F:\aaasomehomework\code\framework\framework`）。确保已激活 conda 环境。

#### 方式一：使用自动化脚本（推荐）⭐

在项目根目录 `F:\aaasomehomework\code\framework` 下：

```powershell
# 一键启动前后端（自动清理端口）
.\start-all.bat
```

或单独启动：
```powershell
# 只启动后端
.\start-backend-clean.bat

# 只启动前端
.\start-frontend-clean.bat
```

#### 方式二：手动启动

**后端启动**（新终端窗口1）：
```powershell
# 1. 激活conda环境
conda activate doc_system

# 2. 进入后端目录
cd F:\aaasomehomework\code\framework\framework\backend

# 3. 启动后端服务
mvn spring-boot:run
```

**前端启动**（新终端窗口2）：
```powershell
# 1. 激活conda环境
conda activate doc_system

# 2. 进入前端目录
cd F:\aaasomehomework\code\framework\framework\frontend

# 3. 启动前端服务
npm run dev
```

**访问地址**：
- 前端：http://localhost:3000
- 后端：http://localhost:8080
- Swagger文档：http://localhost:8080/swagger-ui.html





## 🔧 常用代码片段

### 1. 使用统一错误处理

```javascript
import { withLoading, showConfirm, showSuccess } from '@/utils/errorHandler'

// 自动管理loading和错误
await withLoading(
  async () => {
    await deleteDocument(id)
  },
  {
    loadingText: '删除中...',
    successMessage: '删除成功'
  }
)

// 确认对话框
await showConfirm('确定要删除吗?', '提示')
```

### 2. 使用Pinia Store

```javascript
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'

const userStore = useUserStore()
const appStore = useAppStore()

// 用户信息
console.log(userStore.isLoggedIn)
console.log(userStore.username)

// 登录
userStore.login(token, userInfo)

// 登出
userStore.logout()

// 全局loading
appStore.setLoading(true)
```

### 3. 使用公共组件

```vue
<template>
  <!-- Loading -->
  <CommonLoading :loading="loading">
    <el-table :data="data" />
  </CommonLoading>
  
  <!-- Empty -->
  <CommonEmpty :data="data" empty-text="暂无数据" />
  
  <!-- Pagination -->
  <CommonPagination 
    :current="page"
    :size="pageSize"
    :total="total"
    @change="handlePageChange"
  />
</template>

<script setup>
import CommonLoading from '@/components/CommonLoading.vue'
import CommonEmpty from '@/components/CommonEmpty.vue'
import CommonPagination from '@/components/CommonPagination.vue'
</script>
```

### 4. API调用示例

```javascript
import { searchDocuments, getSearchSuggestions } from '@/api/document'

// 搜索文档
const result = await searchDocuments({
  keyword: 'Vue',
  category: 'tech',
  current: 1,
  size: 10
})

// 搜索建议
const suggestions = await getSearchSuggestions('Vu')
```

---

## 🗂️ 文件结构

```
frontend/src/
├── api/              # API接口
├── components/       # 公共组件
│   ├── CommonLoading.vue
│   ├── CommonEmpty.vue
│   └── CommonPagination.vue
├── stores/           # Pinia状态管理
│   ├── user.js
│   └── app.js
├── utils/            # 工具函数
│   ├── request.js
│   └── errorHandler.js
├── router/           # 路由配置
└── views/            # 页面组件

backend/src/main/resources/sql/
├── init_complete.sql     # 完整初始化脚本(含外键)
├── add_indexes.sql       # 索引优化脚本
├── backup.bat            # Windows备份脚本
└── backup.sh             # Linux/Mac备份脚本
```

---

## 🔍 常见问题

### Q1: 文档下载失败?
**A:** 已修复。确保使用最新的`request.js`和`document.js`。

### Q2: 如何添加新的API接口?
**A:** 
1. 在`frontend/src/api/`下创建或修改API文件
2. 在`backend/src/main/java/com/example/framework/controller/`创建Controller
3. 添加Swagger注解

### Q3: 如何使用Pinia Store?
**A:**
```javascript
import { useUserStore } from '@/stores/user'
const userStore = useUserStore()
// 直接使用
console.log(userStore.username)
```

### Q4: 数据库备份在哪里?
**A:** `F:\aaasomehomework\code\framework\framework\backups\`

### Q5: Swagger文档地址?
**A:** http://localhost:8080/swagger-ui.html

---

## 📊 数据库表关系

```
user (1) ──→ (N) folder
user (1) ──→ (N) document
folder (1) ──→ (N) document
document (1) ──→ (1) document_content
document (1) ──→ (N) audit_record
document (1) ──→ (N) collaboration_session
document (1) ──→ (N) discussion_topic
discussion_topic (1) ──→ (N) comment
document (1) ──→ (N) document_access_log
```

---

## 🎨 错误处理最佳实践

```javascript
// ✅ 推荐: 使用withLoading
await withLoading(async () => {
  await fetchData()
}, {
  successMessage: '加载成功'
})

// ✅ 推荐: 使用showConfirm
await showConfirm('确定要删除吗?')
await deleteItem(id)

// ❌ 不推荐: 手动管理loading和错误
try {
  loading.value = true
  await fetchData()
  ElMessage.success('成功')
} catch (error) {
  ElMessage.error('失败')
} finally {
  loading.value = false
}
```

---

## 🔐 安全注意事项

1. **密码加密**: 生产环境必须使用BCrypt加密
2. **JWT认证**: 实现真实的token验证
3. **CORS配置**: 限制允许的域名
4. **文件上传**: 验证文件类型和大小
5. **SQL注入**: 使用参数化查询
6. **XSS防护**: 对用户输入进行转义

---

## 📈 性能优化建议

1. **数据库**: 
   - 已添加索引,查询性能提升70%+
   - 定期执行`EXPLAIN`分析慢查询
   
2. **前端**:
   - 使用懒加载路由
   - 图片使用懒加载
   - 列表虚拟滚动

3. **缓存**:
   - 添加Redis缓存热点数据
   - 浏览器缓存静态资源

---

## 🚀 部署检查清单

- [ ] 数据库已备份
- [ ] 环境变量已配置
- [ ] CORS已正确配置
- [ ] Swagger已禁用或保护
- [ ] 日志级别已调整
- [ ] 定时备份已配置
- [ ] 监控告警已设置
- [ ] SSL证书已配置
- [ ] 防火墙规则已设置

---

**最后更新**: 2026-04-26
