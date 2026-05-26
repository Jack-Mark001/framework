# 🚀 快速启动指南

## ⚡ 最快速的启动方式（推荐）

### 一键启动所有服务

在项目根目录 `F:\aaasomehomework\code\framework` 下，**双击运行**：

```
start-all.bat
```

这会自动：
- ✅ 激活 conda 环境 (doc_system)
- ✅ 启动后端服务（8080端口）
- ✅ 启动前端服务（3000端口）
- ✅ 打开两个独立窗口显示日志

---

## 📋 手动启动方式

如果需要分别控制前后端，请打开**两个终端窗口**：

### 终端1 - 启动后端

```powershell
# 1. 激活conda环境
conda activate doc_system

# 2. 进入后端目录
cd F:\aaasomehomework\code\framework\framework\backend

# 3. 启动后端
mvn spring-boot:run
```

### 终端2 - 启动前端

```powershell
# 1. 激活conda环境
conda activate doc_system

# 2. 进入前端目录
cd F:\aaasomehomework\code\framework\framework\frontend

# 3. 启动前端
npm run dev
```

---

## 🌐 访问地址

启动成功后，浏览器访问：

- **前端界面**：http://localhost:3000
- **后端API**：http://localhost:8080
- **Swagger文档**：http://localhost:8080/swagger-ui.html

---

## ⚠️ 常见问题

### Q1: 提示 "找不到 package.json"？

**原因**：你在错误的目录执行了命令

**解决**：确保在正确的目录执行：
- 前端命令必须在 `framework/frontend` 目录
- 后端命令必须在 `framework/backend` 目录

### Q2: 端口被占用怎么办？

**解决**：使用自动化脚本，它会自动清理端口：
```powershell
.\start-all.bat
```

或手动关闭占用端口的进程：
```powershell
# 查找占用3000端口的进程
netstat -ano | findstr :3000

# 关闭进程（替换PID为实际值）
taskkill /F /PID 12345
```

### Q3: conda 环境未激活？

**解决**：每次启动前都要执行：
```powershell
conda activate doc_system
```

如果提示找不到环境，先创建：
```powershell
conda create -n doc_system python=3.9
conda activate doc_system
```

### Q4: Maven 或 npm 命令找不到？

**解决**：
- Maven：确保已安装并配置环境变量
- npm：确保已安装 Node.js

---

## 📁 项目结构

```
framework/                          ← 项目根目录
├── start-all.bat                   ← 一键启动脚本 ⭐
├── start-backend-clean.bat         ← 启动后端脚本
├── start-frontend-clean.bat        ← 启动前端脚本
├── backend/                        ← 后端代码
│   ├── pom.xml
│   └── src/
├── frontend/                       ← 前端代码
│   ├── package.json
│   └── src/
└── docs/                           ← 文档
```

---

## 💡 提示

1. **首次启动较慢**：Maven需要下载依赖，请耐心等待
2. **保持终端窗口打开**：关闭窗口会停止服务
3. **查看日志**：在两个终端窗口中可以看到实时日志
4. **停止服务**：在终端窗口按 `Ctrl+C`

---

## 🔗 相关文档

- [详细启动脚本说明](STARTUP_SCRIPTS_GUIDE.md)
- [DeepSeek API配置](DEEPSEEK_CONFIGURATION.md)
- [完整快速参考](framework/QUICK_REFERENCE.md)

---

**祝你开发愉快！** 🎉
