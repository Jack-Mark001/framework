# 测试文件目录

本目录包含项目的所有测试脚本、测试数据和测试文档。

## 📁 目录结构

```
test/
├── http/                    # HTTP API测试
│   └── api-smoke.http      # API冒烟测试
├── README.md               # 测试说明（原有）
├── ADMIN_CLIENT_TEST.md    # 管理员客户端测试
├── USER_CLIENT_TEST.md     # 用户客户端测试
├── FEATURE_COMPLETENESS.md # 功能完整性测试
├── test_ai_api.py          # AI API测试脚本
├── test_api_key.bat        # API密钥测试
├── test_api_key.ps1        # API密钥测试(PowerShell)
├── test_custom_swagger.bat # Swagger自定义测试
├── test_ai_document.txt    # AI测试文档
└── test_document.txt       # 通用测试文档
```

## 🧪 测试分类

### API测试
- **http/api-smoke.http** - REST API冒烟测试
  - 使用VS Code REST Client或Thunder Client运行
  - 测试主要API端点的连通性

### 客户端测试
- **ADMIN_CLIENT_TEST.md** - 管理员功能测试用例
- **USER_CLIENT_TEST.md** - 普通用户功能测试用例

### 功能测试
- **FEATURE_COMPLETENESS.md** - 功能完整性检查清单

### AI功能测试
- **test_ai_api.py** - DeepSeek API集成测试
- **test_ai_document.txt** - AI文档分析测试样本

### 配置测试
- **test_api_key.bat** - API密钥验证（CMD）
- **test_api_key.ps1** - API密钥验证（PowerShell）

### 其他测试
- **test_custom_swagger.bat** - 自定义Swagger页面测试
- **test_document.txt** - 通用文档测试

## 🚀 运行测试

### API冒烟测试

使用VS Code插件：
1. 安装 "REST Client" 扩展
2. 打开 `http/api-smoke.http`
3. 点击请求上方的 "Send Request"

或使用curl：
```bash
curl http://localhost:8080/api/user/login \
  -X POST \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

### AI API测试

```bash
# 确保已设置API密钥
set DEEPSEEK=your_api_key

# 运行Python测试脚本
python test_ai_api.py
```

### API密钥测试

```batch
# Windows CMD
test_api_key.bat

# PowerShell
.\test_api_key.ps1
```

## 📋 测试清单

### 基础功能测试
- [ ] 用户登录/注册
- [ ] 文档上传/下载
- [ ] 文档浏览/搜索
- [ ] 文件夹管理
- [ ] 权限控制

### 管理员功能测试
- [ ] 用户管理
- [ ] 文档审核
- [ ] 系统统计
- [ ] 操作日志

### AI功能测试
- [ ] 文档智能分析
- [ ] 内容摘要生成
- [ ] 关键词提取
- [ ] API密钥验证

### 性能测试
- [ ] 并发登录测试
- [ ] 大文件上传测试
- [ ] 数据库查询性能
- [ ] API响应时间

## 🐛 测试问题记录

### 已知问题
1. **问题描述**: ...
   - **重现步骤**: ...
   - **预期结果**: ...
   - **实际结果**: ...
   - **状态**: 待修复/已修复

### 测试环境
- **后端**: localhost:8080
- **前端**: localhost:3000
- **数据库**: MySQL 8.0 (framework_db)
- **Java版本**: 22
- **Node版本**: 18+

## 📊 测试报告模板

```markdown
## 测试报告 - YYYY-MM-DD

### 测试范围
- 功能模块: ...
- 测试类型: 功能测试/性能测试/集成测试

### 测试结果
- 总测试用例: X个
- 通过: Y个
- 失败: Z个
- 通过率: XX%

### 发现的问题
1. [严重] 问题描述...
2. [一般] 问题描述...
3. [轻微] 问题描述...

### 建议
- ...

### 测试人员
- 姓名: ...
- 日期: ...
```

## 🔗 相关文档

- [快速开始](../docs/QUICK_START.md)
- [API文档](http://localhost:8080/swagger-ui.html)
- [架构设计](../docs/ARCHITECTURE.md)

---

**最后更新**: 2026-05-14  
**测试负责人**: 开发团队
