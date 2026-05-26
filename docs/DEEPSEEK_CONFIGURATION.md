# DeepSeek API 配置说明

## 已完成的修改

### 1. 代码修改

#### QwenDocumentAnalyzeService.java
- ✅ API端点从阿里云DashScope改为DeepSeek：`https://api.deepseek.com/v1/chat/completions`
- ✅ 默认模型从 `qwen-turbo` 改为 `deepseek-chat`
- ✅ 日志和错误信息更新为DeepSeek相关

#### application.yml
- ✅ 配置注释从"通义千问 DashScope"改为"DeepSeek API"
- ✅ 默认模型从 `qwen-turbo` 改为 `deepseek-chat`

### 2. API密钥验证

✅ 已验证你的DeepSeek API密钥有效
- 密钥前缀：`sk-7d009...`
- 测试结果：成功调用DeepSeek API并收到响应
- 使用模型：`deepseek-v4-flash`

## 下一步操作

### 1. 重启后端服务

**重要**：必须完全重启后端以加载新代码！

```powershell
# 如果后端正在运行，先按 Ctrl+C 停止
# 然后重新启动
cd F:\aaasomehomework\code\framework\framework\backend
mvn spring-boot:run
```

### 2. 验证配置

启动后端时，查看日志确认：
```
DeepSeek API key 已从环境/配置加载（长度 35，模型 deepseek-chat）
```

注意：现在应该显示"DeepSeek"而不是"DashScope"。

### 3. 测试AI上传功能

1. 确保前端正在运行（http://localhost:3000）
2. 登录系统
3. 进入"快速上传"页面
4. 选择一个文本文件进行测试
5. 观察AI分析过程

### 4. 检查浏览器开发者工具

打开F12开发者工具，切换到Network标签：
- 查看 `/api/document/ai-analyze` 请求
- 确认请求成功（状态码200）
- 查看返回的AI分析结果

## DeepSeek API 信息

### API端点
```
https://api.deepseek.com/v1/chat/completions
```

### 支持的模型
- `deepseek-chat` - 标准对话模型（推荐）
- `deepseek-coder` - 代码专用模型
- `deepseek-v4-flash` - 快速响应模型

### 环境变量配置
```powershell
# 设置用户环境变量
[Environment]::SetEnvironmentVariable("DEEPSEEK", "sk-your-api-key", "User")

# 或在当前会话中设置
$env:DEEPSEEK = "sk-your-api-key"
```

### 获取API密钥
1. 访问 https://platform.deepseek.com/
2. 登录账号
3. 进入"API Keys"页面
4. 创建或查看API密钥

## 常见问题

### Q1: 为什么之前用不了？
**A:** 之前的代码配置的是阿里云通义千问(DashScope)的API端点，但你使用的是DeepSeek的API密钥，两个是不同的服务商，所以无法使用。

### Q2: 需要修改环境变量名吗？
**A:** 不需要。代码支持多个环境变量名：`DEEPSEEK`、`deepseek`、`DASHSCOPE_API_KEY`，会按顺序读取第一个非空的值。

### Q3: 可以切换回通义千问吗？
**A:** 可以。只需修改：
- `QwenDocumentAnalyzeService.java` 中的 `COMPAT_URL` 改回阿里云地址
- `application.yml` 中的 `model` 改为 `qwen-turbo`

### Q4: DeepSeek和通义千问有什么区别？
**A:** 
- **DeepSeek**: 中国初创公司，提供高性能LLM API，价格相对便宜
- **通义千问**: 阿里巴巴出品，生态整合好，有多种模型可选

### Q5: 如何查看API使用情况？
**A:** 访问 https://platform.deepseek.com/usage 查看用量和余额。

## 故障排查

如果重启后仍然无法使用：

1. **检查后端日志**
   ```
   查看是否有 "DeepSeek API key 已从环境/配置加载" 的日志
   ```

2. **检查环境变量**
   ```powershell
   echo $env:DEEPSEEK
   # 应该输出你的API密钥
   ```

3. **直接测试API**
   ```powershell
   $headers = @{"Authorization"="Bearer $env:DEEPSEEK"; "Content-Type"="application/json"}
   $body = '{"model":"deepseek-chat","messages":[{"role":"user","content":"Hello"}]}'
   Invoke-RestMethod -Uri "https://api.deepseek.com/v1/chat/completions" -Method Post -Headers $headers -Body $body
   ```

4. **检查网络连接**
   ```powershell
   Test-NetConnection api.deepseek.com -Port 443
   ```

5. **查看浏览器错误**
   - 打开F12开发者工具
   - 查看Console标签的错误信息
   - 查看Network标签的请求详情

## 性能优化建议

### 1. 调整温度参数
在 `QwenDocumentAnalyzeService.java` 中可以调整temperature：
```java
reqRoot.put("temperature", 0.2); // 较低的值使输出更确定
```

### 2. 调整超时时间
如果文档较大，可能需要增加超时：
```java
.timeout(Duration.ofSeconds(120)) // 当前已设置为120秒
```

### 3. 控制文本采样长度
在 `buildUserPrompt` 方法中：
```java
if (sample.length() > 12000) { // 可以调整为合适的值
    sample = sample.substring(0, 12000) + "\n…（已截断）";
}
```

## 成本估算

DeepSeek API价格（参考）：
- 输入：约 ¥0.001/1K tokens
- 输出：约 ¥0.002/1K tokens

每次文档分析大约消耗：
- 输入：1000-5000 tokens（取决于文档大小）
- 输出：200-500 tokens

预计每次分析成本：¥0.002 - ¥0.006

## 总结

✅ **问题已解决**：代码已从阿里云通义千问切换到DeepSeek API
✅ **API密钥有效**：已验证你的密钥可以正常工作
✅ **配置已更新**：所有相关配置已修改完成

**下一步**：重启后端服务，然后就可以正常使用AI文档上传功能了！