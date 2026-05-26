# 项目启动脚本说明

## 📁 脚本位置

所有启动脚本都位于项目根目录：`F:\aaasomehomework\code\framework\`

## 🚀 可用脚本

### 1. start-all.bat（推荐）- 一键启动所有服务

**功能**：自动清理端口并启动后端和前端服务

**使用方法**：
```
双击运行 start-all.bat
```

**特点**：
- ✅ 自动检测并关闭占用端口的进程
- ✅ 同时启动后端（8080）和前端（3000）
- ✅ 打开两个独立窗口，方便查看日志
- ✅ 后端先启动，2秒后启动前端

---

### 2. start-backend-clean.bat - 启动后端服务

**功能**：清理8080端口并启动后端

**使用方法**：
```
双击运行 start-backend-clean.bat
```

**或使用命令行**：
```powershell
cd F:\aaasomehomework\code\framework
.\start-backend-clean.bat
```

**特点**：
- ✅ 自动关闭占用8080端口的进程
- ✅ 启动Spring Boot后端服务
- ✅ 显示详细的清理过程

---

### 3. start-frontend-clean.bat - 启动前端服务

**功能**：清理3000端口并启动前端

**使用方法**：
```
双击运行 start-frontend-clean.bat
```

**或使用命令行**：
```powershell
cd F:\aaasomehomework\code\framework
.\start-frontend-clean.bat
```

**特点**：
- ✅ 自动关闭占用3000端口的进程
- ✅ 启动Vite前端开发服务器
- ✅ 解决端口递增问题

---

## ❓ 常见问题

### Q1: 为什么要清理端口？

**A:** 当之前的服务没有正常关闭时，端口会被占用。Vite/Maven会尝试使用下一个可用端口（3001、3002...），导致访问地址不一致。

### Q2: 脚本需要管理员权限吗？

**A:** 大多数情况下不需要。但如果遇到"无法关闭进程"的提示，可以尝试：
- 右键脚本 → "以管理员身份运行"
- 或手动关闭相关进程

### Q3: 如何手动检查端口占用？

**A:** 使用以下命令：
```powershell
# 检查3000端口
netstat -ano | findstr :3000

# 检查8080端口
netstat -ano | findstr :8080
```

### Q4: 如何手动关闭占用端口的进程？

**A:** 
```powershell
# 1. 找到PID（假设是12345）
netstat -ano | findstr :3000

# 2. 关闭进程
taskkill /F /PID 12345
```

### Q5: 脚本执行后窗口闪退怎么办？

**A:** 脚本末尾有 `pause` 命令，应该会暂停。如果仍然闪退：
1. 右键脚本 → "编辑" 查看内容
2. 或通过命令行运行查看详细错误

---

## 🔧 传统启动方式（不使用脚本）

如果你更喜欢手动启动：

### 启动后端
```powershell
cd F:\aaasomehomework\code\framework\framework\backend
mvn spring-boot:run
```

### 启动前端
```powershell
cd F:\aaasomehomework\code\framework\framework\frontend
npm run dev
```

---

## 📊 服务信息

| 服务 | 端口 | 地址 | 说明 |
|------|------|------|------|
| 后端 | 8080 | http://localhost:8080 | Spring Boot API服务 |
| 前端 | 3000 | http://localhost:3000 | Vue.js开发服务器 |
| Swagger | 8080 | http://localhost:8080/swagger-ui.html | API文档 |

---

## 💡 使用建议

1. **日常开发**：使用 `start-all.bat` 一键启动
2. **单独调试后端**：使用 `start-backend-clean.bat`
3. **单独调试前端**：使用 `start-frontend-clean.bat`
4. **关闭服务**：在对应窗口按 `Ctrl+C`

---

## ⚠️ 注意事项

1. **首次启动较慢**：Maven需要下载依赖，请耐心等待
2. **确保环境已安装**：
   - Java JDK 17+
   - Maven 3.6+
   - Node.js 16+
   - npm 或 pnpm
3. **数据库需提前启动**：确保MySQL服务正在运行
4. **环境变量已配置**：DeepSeek API密钥等

---

## 🎯 快速开始

**最简单的使用方式**：

1. 双击 `start-all.bat`
2. 等待两个窗口都显示启动成功
3. 浏览器访问 http://localhost:3000
4. 开始开发！

---

## 📝 脚本原理

### 端口清理流程
```
1. 执行 netstat -ano 查找监听指定端口的进程
2. 提取进程ID (PID)
3. 执行 taskkill /F /PID xxx 强制关闭进程
4. 确认端口已释放
5. 启动新服务
```

### 优势
- ✅ 避免端口递增问题
- ✅ 无需手动查找和关闭进程
- ✅ 自动化程度高，减少出错
- ✅ 适合日常开发使用
