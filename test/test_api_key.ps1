# 测试通义千问API密钥有效性
Write-Host "测试通义千问API密钥有效性" -ForegroundColor Green
Write-Host ""

# 从环境变量获取API密钥
$apiKey = $env:DEEPSEEK
if (-not $apiKey) { $apiKey = $env:deepseek }
if (-not $apiKey) { $apiKey = $env:DASHSCOPE_API_KEY }

if (-not $apiKey) {
    Write-Host "错误: 未找到API密钥环境变量" -ForegroundColor Red
    Write-Host "请设置 DEEPSEEK、deepseek 或 DASHSCOPE_API_KEY 环境变量" -ForegroundColor Yellow
    pause
    exit 1
}

Write-Host "使用API密钥(前5位): $($apiKey.Substring(0, [Math]::Min(5, $apiKey.Length)))..." -ForegroundColor Cyan
Write-Host ""

Write-Host "发送测试请求到通义千问API..." -ForegroundColor Cyan

# 创建请求体
$body = @{
    model = "qwen-turbo"
    messages = @(
        @{
            role = "user"
            content = "Hello"
        }
    )
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions" `
        -Method Post `
        -Headers @{
            "Authorization" = "Bearer $apiKey"
            "Content-Type" = "application/json"
        } `
        -Body $body
    
    Write-Host ""
    Write-Host "响应结果:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 10 | Write-Host
    
    if ($response.choices -and $response.choices.Count -gt 0) {
        Write-Host ""
        Write-Host "✓ API密钥有效！" -ForegroundColor Green
    } else {
        Write-Host ""
        Write-Host "✗ API响应格式异常" -ForegroundColor Yellow
    }
} catch {
    Write-Host ""
    Write-Host "请求失败:" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "详细错误信息:" -ForegroundColor Yellow
        Write-Host $responseBody -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "如果收到JSON响应且包含choices字段，说明API密钥有效" -ForegroundColor Cyan
Write-Host "如果收到错误信息，请检查API密钥是否正确" -ForegroundColor Cyan
pause