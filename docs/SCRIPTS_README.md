# 启动脚本使用说明

## 📍 当前位置

你应该在：`F:\aaasomehomework\code\framework`

## 🚀 快速启动

### 方式一：一键启动（推荐）

**双击运行**：
```
start-all.bat
```

这会打开两个窗口：
- 窗口1：后端服务（端口8080）
- 窗口2：前端服务（端口3000）

### 方式二：分别启动

**启动后端**：
```
双击 start-backend.bat
```

**启动前端**：
```
双击 start-frontend.bat
```

## ⚠️ 重要提示

1. **确保 conda 环境已创建**
   ```powershell
   conda create -n doc_system python=3.9
   ```

2. **首次启动需要安装依赖**
   - 后端：Maven会自动下载依赖
   - 前端：首次运行 `npm run dev` 时会安装node_modules

3. **保持窗口打开**
   - 关闭窗口会停止服务
   - 按 Ctrl+C 可以优雅地停止服务

## 🔍 如果遇到问题

### 问题1：提示 "conda: command not found"

**解决**：确保已安装Anaconda或Miniconda，并添加到系统PATH

### 问题2：提示 "mvn: command not found"

**解决**：确保已安装Maven并配置环境变量

### 问题3：提示 "npm: command not found"

**解决**：确保已安装Node.js

### 问题4：端口被占用

**解决**：关闭之前的服务窗口，或重启电脑

## 📁 项目结构

```
F:\aaasomehomework\code\framework\     ← 你现在的位置
├── start-all.bat                      ← 一键启动
├── start-backend.bat                  ← 启动后端
├── start-frontend.bat                 ← 启动前端
└── framework/                         ← 实际项目
    ├── backend/                       ← 后端代码
    │   └── pom.xml
    └── frontend/                      ← 前端代码
        └── package.json
```

## 🌐 访问地址

启动成功后：
- 前端：http://localhost:3000
- 后端：http://localhost:8080
- Swagger：http://localhost:8080/swagger-ui.html

---

**祝使用愉快！**
