@echo off
chcp 65001 >nul
echo 测试通义千问API密钥有效性
echo.

REM 从环境变量获取API密钥
set API_KEY=%DEEPSEEK%
if "%API_KEY%"=="" set API_KEY=%deepseek%
if "%API_KEY%"=="" set API_KEY=%DASHSCOPE_API_KEY%

if "%API_KEY%"=="" (
    echo 错误: 未找到API密钥环境变量
    echo 请设置 DEEPSEEK、deepseek 或 DASHSCOPE_API_KEY 环境变量
    pause
    exit /b 1
)

echo 使用API密钥(前5位): %API_KEY:~0,5%...
echo.

echo 发送测试请求到通义千问API...
curl -X POST "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions" ^
  -H "Authorization: Bearer %API_KEY%" ^
  -H "Content-Type: application/json" ^
  -d "{\"model\":\"qwen-turbo\",\"messages\":[{\"role\":\"user\",\"content\":\"Hello\"}]}"

echo.
echo.
echo 如果收到JSON响应且包含choices字段，说明API密钥有效
echo 如果收到错误信息，请检查API密钥是否正确
pause