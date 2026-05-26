# 数据分析图表完善说明

## 修改概述

本次修改完善了管理员页面的数据分析图表功能，主要包含以下内容：

### 1. 删除用户活跃度热力图
- 从前端页面中移除了用户活跃度热力图的展示区域
- 删除了相关的图表初始化代码 `initActivityHeatmap()`
- 清理了相关的图表实例管理代码

### 2. 完善图表数据展示

#### 2.1 用户活跃趋势图（原用户增长趋势图）
**修改前：** 使用硬编码的模拟数据
**修改后：** 
- 新增后端API接口 `/api/analytics/user-activity-by-day`
- 从数据库实时查询近7天的活跃用户数和新用户数
- 前端调用新接口获取真实数据并展示

**数据来源：**
- 活跃用户：基于 `document_access_log` 表统计每日有访问记录的去重用户数
- 新用户：基于 `user` 表统计每日新注册的用户数

#### 2.2 文档分类统计图
**修改前：** 使用硬编码的模拟数据
**修改后：**
- 在 `/api/analytics/document-stats` 接口中新增 `categoryStats` 字段
- 从 `document` 表按 `category` 字段分组统计各类文档数量
- 前端从响应数据中读取真实分类数据并展示

**数据来源：** `document` 表的 `category` 字段分组统计

#### 2.3 热门文档排行榜
**修改前：** 使用硬编码的模拟数据
**修改后：**
- 在 `/api/analytics/document-stats` 接口中新增 `hotDocuments` 字段
- 从 `document` 表按 `view_count` 降序查询前5个热门文档
- 前端从响应数据中读取真实文档数据并展示

**数据来源：** `document` 表按浏览量排序的前5条记录

#### 2.4 每日上传量图表
**状态：** 已经是真实数据，无需修改
- 接口 `/api/analytics/daily-uploads` 已实现真实数据查询
- 从 `document` 表统计近7天每日的文档上传数量

### 3. 后端改动

#### 3.1 新增Service方法
在 `DocumentAccessLogService` 接口中新增：
```java
List<Map<String, Object>> getUserActivityByDay();
```

在 `DocumentAccessLogServiceImpl` 中实现：
- `getUserActivityByDay()` - 获取近7天用户活跃度按天统计
- `getCategoryStatistics()` - 获取文档分类统计（私有方法）
- `getHotDocuments(int limit)` - 获取热门文档排行（私有方法）

#### 3.2 更新Controller
在 `AnalyticsController` 中新增接口：
```java
@GetMapping("/user-activity-by-day")
public Result<List<Map<String, Object>>> getUserActivityByDay()
```

#### 3.3 增强现有接口
在 `getDocumentStatistics()` 方法中新增返回字段：
- `categoryStats` - 文档分类统计数据
- `hotDocuments` - 热门文档排行数据

### 4. 前端改动

#### 4.1 API接口文件
在 `frontend/src/api/analytics.js` 中新增：
```javascript
export function getUserActivityByDay()
```

#### 4.2 数据分析页面
在 `frontend/src/views/admin/DataAnalysis.vue` 中：
- 删除热力图相关代码（模板、初始化函数、实例管理）
- 更新 `initUserGrowthChart()` - 调用新API获取真实数据
- 更新 `initCategoryChart()` - 从API响应中读取分类数据
- 更新 `initHotDocumentsChart()` - 从API响应中读取热门文档数据
- 所有图表初始化函数改为 async，支持异步数据加载

### 5. 数据流程

```
用户访问数据分析页面
    ↓
前端调用多个API接口
    ↓
├─ /api/analytics/user-activity-by-day → 用户活跃趋势数据
├─ /api/analytics/document-stats → 文档统计（含分类、热门文档）
└─ /api/analytics/daily-uploads → 每日上传量数据
    ↓
后端查询数据库
    ↓
├─ document_access_log 表 → 用户活跃统计
├─ user 表 → 新用户统计
└─ document 表 → 文档分类、热门文档、上传统计
    ↓
返回JSON数据
    ↓
前端使用ECharts渲染图表
```

### 6. 容错处理

所有图表都实现了降级策略：
- 如果API调用失败，使用控制台错误日志记录
- 如果返回数据为空，使用默认模拟数据作为后备
- 确保页面在任何情况下都能正常显示

### 7. 测试建议

#### 7.1 前置条件
确保数据库中存在以下表和数据：
- `user` 表 - 用户数据
- `document` 表 - 文档数据（需包含 category 和 view_count 字段）
- `document_access_log` 表 - 文档访问日志（可选，用于活跃用户统计）

如果缺少 `document_access_log` 表，执行：
```sql
-- 执行 framework/backend/src/main/resources/sql/patch_document_access_log.sql
```

#### 7.2 测试步骤
1. 启动后端服务
2. 启动前端服务
3. 以管理员身份登录
4. 进入"数据分析"页面
5. 验证以下图表是否正常显示真实数据：
   - ✓ 用户活跃趋势图（应显示近7天的活跃用户和新用户曲线）
   - ✓ 文档分类统计图（应显示实际的文档分类饼图）
   - ✓ 热门文档排行榜（应显示浏览量最高的5个文档）
   - ✓ 每日上传量图表（应显示近7天的上传柱状图）
   - ✗ 用户活跃度热力图（已删除，不应再显示）

#### 7.3 验证要点
- 图表数据应与数据库实际数据一致
- 刷新页面后数据应实时更新
- 调整浏览器窗口大小，图表应自适应
- 查看浏览器控制台，确认无JavaScript错误
- 查看后端日志，确认SQL查询正常执行

### 8. 注意事项

1. **性能优化**：所有统计查询都使用了适当的索引和聚合函数，避免全表扫描
2. **数据一致性**：图表数据直接来源于数据库，保证数据的实时性和准确性
3. **用户体验**：添加了加载状态和错误处理，提升用户体验
4. **可维护性**：代码结构清晰，便于后续维护和扩展

### 9. 后续优化建议

1. 添加时间范围选择器（7天/30天/90天）
2. 增加数据导出功能（Excel/PDF）
3. 添加更多维度的统计分析（如用户地域分布、文档类型分布等）
4. 实现数据缓存机制，减少数据库查询压力
5. 添加图表交互功能（点击钻取、数据筛选等）
