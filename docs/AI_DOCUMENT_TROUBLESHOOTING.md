# AI文档处理功能排查指南

## 问题现象
- 用户在环境变量中设置了`deepseek`变量
- 可以通过`echo`命令成功输出密钥
- 但上传页面的AI分析功能无法使用

## 可能的原因及解决方案

### 1. 环境变量作用域问题

#### 检查步骤：
1. 确认环境变量已正确设置：
   ```powershell
   echo %deepseek%
   # 或
   echo %DEEPSEEK%
   ```

2. 确认后端进程能读取到环境变量：
   - 如果使用IDE运行，需要在运行配置中设置环境变量
   - 如果使用命令行运行，确保在同一会话中设置变量

#### 解决方案：
**方法一：在IDE中设置环境变量**
- IntelliJ IDEA: Run → Edit Configurations → Environment Variables
- VS Code: 在launch.json中添加env配置

**方法二：在命令行中设置并启动**
```powershell
set DEEPSEEK=your_api_key_here
mvn spring-boot:run
```

**方法三：修改application.yml直接配置（不推荐用于生产环境）**
```yaml
dashscope:
  api-key: your_actual_api_key_here
  model: qwen-turbo
```

### 2. 检查后端日志

查看启动日志中是否有以下信息：
```
DashScope API key 已从环境/配置加载（长度 XX，模型 qwen-turbo）
```

如果显示"未加载"，说明环境变量没有被正确读取。

### 3. 检查前端调用

#### 验证步骤：
1. 打开浏览器开发者工具（F12）
2. 切换到Network标签
3. 尝试上传文件进行AI分析
4. 查看`/api/document/ai-analyze`请求：
   - 是否发送了Authorization头
   - 响应状态码是什么
   - 响应内容是什么

#### 常见问题：
- 401 Unauthorized：未登录或token过期
- 503 Service Unavailable：API密钥未配置
- 500 Internal Server Error：AI服务调用失败

### 4. 测试API密钥有效性

创建一个简单的测试脚本来验证API密钥：

```bash
curl -X POST https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions \
  -H "Authorization: Bearer YOUR_API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "model": "qwen-turbo",
    "messages": [
      {
        "role": "user",
        "content": "Hello"
      }
    ]
  }'
```

### 5. 检查文件格式和内容

确保上传的文件：
- 格式支持：PDF、Word、Excel、PPT、TXT、Markdown、JSON、CSV、图片等
- 大小不超过50MB
- 包含可读的文本内容

### 6. 调试步骤

#### 后端调试：
1. 在QwenDocumentAnalyzeService中添加更多日志：
```java
log.info("API Key length: {}", apiKey != null ? apiKey.length() : 0);
log.info("Model: {}", model);
```

2. 检查HTTP请求和响应：
```java
log.info("Request body: {}", body);
log.info("Response status: {}", response.statusCode());
log.info("Response body: {}", response.body());
```

#### 前端调试：
1. 在QuickUploadDocument.vue中添加错误处理：
```javascript
catch (e) {
  console.error('AI分析错误详情:', e)
  console.error('错误响应:', e.response)
  ElMessage.error(e.message || 'AI 分析失败')
}
```

### 7. 常见错误及解决方案

| 错误代码 | 错误信息 | 解决方案 |
|---------|---------|---------|
| 401 | 未登录或令牌无效 | 重新登录获取新token |
| 503 | 未配置通义千问 API Key | 检查环境变量配置 |
| 500 | 调用 AI 失败 | 检查网络连接和API密钥有效性 |
| 400 | 请选择文件 | 确保正确选择了文件 |

### 8. 完整测试流程

1. **设置环境变量**：
   ```powershell
   setx DEEPSEEK "your_actual_api_key"
   # 重启终端和IDE
   ```

2. **启动后端**：
   ```powershell
   cd F:\aaasomehomework\code\framework\framework\backend
   mvn spring-boot:run
   ```

3. **启动前端**：
   ```powershell
   cd F:\aaasomehomework\code\framework\framework\frontend
   npm run dev
   ```

4. **登录系统**：
   - 访问 http://localhost:3000
   - 使用有效账号登录

5. **测试AI上传**：
   - 导航到快速上传页面
   - 选择一个测试文件
   - 观察AI分析过程

### 9. 故障排除清单

- [ ] 环境变量已正确设置
- [ ] 后端服务已重启以读取新环境变量
- [ ] 后端日志显示API密钥已加载
- [ ] 前端已正确登录并获得token
- [ ] 浏览器Network面板显示正确的请求头
- [ ] API密钥在阿里云DashScope控制台有效
- [ ] 网络连接正常，可以访问dashscope.aliyuncs.com
- [ ] 上传文件格式和大小符合要求

### 10. 联系支持

如果以上步骤都无法解决问题，请提供以下信息：
1. 后端启动日志
2. 浏览器Network面板中的请求和响应详情
3. 具体的错误消息
4. 环境变量设置截图
5. API密钥的有效性验证结果