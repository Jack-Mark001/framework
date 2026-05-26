# 环境依赖说明

## ❌ 不需要 Conda 虚拟环境

**重要提示**：本项目**完全不需要** Conda 或 Python 环境！

---

## 📋 项目技术栈

### 后端（Backend）
- **语言**: Java 22
- **框架**: Spring Boot 3.2.0
- **构建工具**: Maven 3.9.14
- **数据库**: MySQL 8.0

**需要的环境**：
- ✅ Java 22 JDK（已安装在 E:\New Folder）
- ✅ Apache Maven（已安装在 F:\tools\apache-maven-3.9.14）
- ✅ MySQL 数据库

**不需要的**：
- ❌ Python
- ❌ Conda
- ❌ Pip

---

### 前端（Frontend）
- **语言**: JavaScript
- **框架**: Vue.js 3.4
- **构建工具**: Vite 5.0
- **包管理器**: npm

**需要的环境**：
- ✅ Node.js（包含npm）
- ✅ 已安装的 node_modules

**不需要的**：
- ❌ Python
- ❌ Conda
- ❌ Pip
- ❌ 任何Python相关工具

---

## 🚀 正确的启动方式

### 启动后端

```batch
# 方式1：使用启动脚本（推荐）
cd F:\aaasomehomework\code\framework
start-backend.bat

# 方式2：手动启动
cd F:\aaasomehomework\code\framework\framework\backend
mvn spring-boot:run
```

**脚本会自动**：
- 设置 Java 22 环境（JAVA_HOME=E:\New Folder）
- 显示Java版本信息
- 启动Spring Boot应用

---

### 启动前端

```batch
# 方式1：使用启动脚本（推荐）
cd F:\aaasomehomework\code\framework
start-frontend.bat

# 方式2：手动启动
cd F:\aaasomehomework\code\framework\framework\frontend
npm run dev
```

**脚本会自动**：
- 检查Node.js和npm版本
- 启动Vite开发服务器
- 显示访问地址

---

## 🔍 验证环境

### 检查后端环境

```batch
# 检查Java版本
java -version
# 应该显示: java version "22"

# 检查Maven版本
mvn -version
# 应该显示: Apache Maven 3.9.14
#           Java version: 22
```

### 检查前端环境

```batch
# 检查Node.js版本
node -v
# 应该显示: v18.x.x 或更高

# 检查npm版本
npm -v
# 应该显示: 9.x.x 或更高
```

---

## ⚠️ 之前的错误配置

**旧版脚本**（已修复）：
```batch
call conda activate doc_system  # ❌ 这行是不必要的
```

**新版脚本**（当前使用）：
```batch
# 后端：直接设置Java环境
set JAVA_HOME=E:\New Folder
set PATH=%JAVA_HOME%\bin;%PATH%

# 前端：直接使用npm，无需Conda
npm run dev
```

---

## 💡 为什么会有这个误解？

可能的原因：

1. **历史遗留**：项目早期可能有Python相关功能
2. **模板复制**：从其他需要Python的项目复制了启动脚本
3. **混淆概念**：将Node.js环境与Python环境混淆

**实际情况**：
- 前端是纯Vue.js项目，只需要Node.js
- 后端是纯Java项目，只需要JDK
- 整个项目没有任何Python代码或依赖

---

## 📊 完整的环境要求

| 组件 | 版本 | 必需 | 安装位置 |
|------|------|------|----------|
| Java JDK | 22 | ✅ | E:\New Folder |
| Maven | 3.9.14 | ✅ | F:\tools\apache-maven-3.9.14 |
| Node.js | 18+ | ✅ | 系统PATH中 |
| npm | 9+ | ✅ | 随Node.js安装 |
| MySQL | 8.0 | ✅ | 系统服务 |
| Python | 任意 | ❌ | 不需要 |
| Conda | 任意 | ❌ | 不需要 |

---

## 🎯 快速检查清单

启动前确认：

- [x] Java 22 已安装
- [x] Maven 已安装并配置
- [x] Node.js 已安装
- [x] MySQL 服务正在运行
- [x] 前端依赖已安装（node_modules存在）
- [ ] ~~Conda环境已激活~~ （不需要！）
- [ ] ~~Python已安装~~ （不需要！）

---

## 🔧 如果遇到问题

### 问题1：提示 "node不是内部或外部命令"

**解决**：
```batch
# 检查Node.js是否安装
where node

# 如果未找到，需要安装Node.js
# 下载地址: https://nodejs.org/
```

### 问题2：提示 "mvn不是内部或外部命令"

**解决**：
```batch
# 检查Maven是否在PATH中
echo %PATH%

# 或者使用完整路径
F:\tools\apache-maven-3.9.14\bin\mvn spring-boot:run
```

### 问题3：前端依赖未安装

**解决**：
```batch
cd F:\aaasomehomework\code\framework\framework\frontend
npm install
```

---

## ✨ 总结

**记住这三点**：

1. ✅ **后端** = Java + Maven（不需要Python/Conda）
2. ✅ **前端** = Node.js + npm（不需要Python/Conda）
3. ❌ **整个项目都不需要Conda或Python！**

启动脚本已经更新，移除了不必要的 `conda activate` 命令。

---

**更新日期**: 2026-05-14  
**状态**: ✅ 已修复启动脚本
