# 项目文档中心

本文档中心包含项目的所有技术文档、配置指南和故障排查资料。

## 📖 文档分类

### 🚀 入门指南
- [QUICK_START.md](QUICK_START.md) - 快速开始指南
- [ARCHITECTURE.md](ARCHITECTURE.md) - 系统架构设计
- [DEPLOYMENT.md](DEPLOYMENT.md) - 部署指南
- [PERFORMANCE.md](PERFORMANCE.md) - 性能优化

### ⚙️ 环境配置
- [JAVA22_UPGRADE_COMPLETE.md](JAVA22_UPGRADE_COMPLETE.md) - Java 22升级完整指南
- [JAVA22_QUICK_START.md](JAVA22_QUICK_START.md) - Java 22快速配置
- [JAVA22_SETUP_GUIDE.md](JAVA22_SETUP_GUIDE.md) - Java 22详细设置
- [ENVIRONMENT_REQUIREMENTS.md](ENVIRONMENT_REQUIREMENTS.md) - 环境要求说明
- [DEEPSEEK_CONFIGURATION.md](DEEPSEEK_CONFIGURATION.md) - DeepSeek AI配置

### 🔧 启动与脚本
- [README_STARTUP.md](README_STARTUP.md) - 启动说明
- [STARTUP_SCRIPTS_GUIDE.md](STARTUP_SCRIPTS_GUIDE.md) - 启动脚本指南
- [SCRIPTS_README.md](SCRIPTS_README.md) - 脚本使用说明

### 🐛 故障排查
- [PROJECT_FIX_SUMMARY.md](PROJECT_FIX_SUMMARY.md) - 项目修复总结
- [AI_PROBLEM_DIAGNOSIS.md](AI_PROBLEM_DIAGNOSIS.md) - AI功能问题诊断
- [AI_DOCUMENT_TROUBLESHOOTING.md](AI_DOCUMENT_TROUBLESHOOTING.md) - AI文档处理问题

### 🛠️ 工具脚本

位于 `tools/` 目录：

**健康检查**：
- `health_check.ps1` - 系统健康检查脚本

**Java配置**：
- `verify_java22_upgrade.bat` - Java 22升级验证
- `verify_java22.bat` - Java版本检查
- `set_java22.bat` - 临时设置Java 22
- `set_java22_permanent.ps1` - 永久设置Java 22（需管理员）

## 📝 推荐阅读顺序

### 新用户
1. [快速开始](QUICK_START.md)
2. [环境要求](ENVIRONMENT_REQUIREMENTS.md)
3. [Java 22快速配置](JAVA22_QUICK_START.md)

### 开发者
1. [架构设计](ARCHITECTURE.md)
2. [Java 22完整指南](JAVA22_UPGRADE_COMPLETE.md)
3. [DeepSeek配置](DEEPSEEK_CONFIGURATION.md)

### 运维人员
1. [部署指南](DEPLOYMENT.md)
2. [性能优化](PERFORMANCE.md)
3. [故障排查文档](AI_PROBLEM_DIAGNOSIS.md)

## 🔍 快速查找

**需要启动项目？**
→ 查看 [README_STARTUP.md](README_STARTUP.md)

**Java版本问题？**
→ 查看 [JAVA22_QUICK_START.md](JAVA22_QUICK_START.md)

**AI功能异常？**
→ 查看 [AI_PROBLEM_DIAGNOSIS.md](AI_PROBLEM_DIAGNOSIS.md)

**数据库连接失败？**
→ 查看 [PROJECT_FIX_SUMMARY.md](PROJECT_FIX_SUMMARY.md)

**需要验证环境？**
→ 运行 `tools\health_check.ps1`

## 📊 文档统计

- **核心文档**: 4个
- **配置文档**: 5个
- **启动文档**: 3个
- **故障排查**: 3个
- **工具脚本**: 5个

**总计**: 20个文档文件

---

**最后更新**: 2026-05-14  
**维护者**: 开发团队
