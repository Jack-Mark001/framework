# 系统健康检查脚本

Write-Host "======================================" -ForegroundColor Cyan
Write-Host "   文档管理系统 - 健康检查" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

# 1. 检查MySQL服务
Write-Host "[1/5] 检查MySQL服务..." -ForegroundColor Yellow
$mysqlService = Get-Service -Name "*mysql*" | Where-Object { $_.Status -eq "Running" } | Select-Object -First 1
if ($mysqlService) {
    Write-Host "  OK MySQL服务正在运行: $($mysqlService.Name)" -ForegroundColor Green
} else {
    Write-Host "  FAIL MySQL服务未运行" -ForegroundColor Red
    exit 1
}

# 2. 检查数据库连接
Write-Host "`n[2/5] 检查数据库连接..." -ForegroundColor Yellow
try {
    $dbCheck = mysql -u root -p123456 -e "SELECT SCHEMA_NAME FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME = 'framework_db';" 2>&1
    if ($dbCheck -match "framework_db") {
        Write-Host "  OK 数据库 framework_db 存在" -ForegroundColor Green
        
        # 检查表
        $tableCount = (mysql -u root -p123456 framework_db -e "SHOW TABLES;" 2>&1 | Where-Object { $_ -match "^[a-z]" }).Count
        Write-Host "  OK 数据库中有 $tableCount 个表" -ForegroundColor Green
    } else {
        Write-Host "  FAIL 数据库 framework_db 不存在" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "  FAIL 数据库连接失败: $_" -ForegroundColor Red
    exit 1
}

# 3. 检查后端服务
Write-Host "`n[3/5] 检查后端服务 (端口 8080)..." -ForegroundColor Yellow
try {
    $backendResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/user/login" -Method POST -ContentType "application/json" -Body '{"username":"admin","password":"123456"}' -TimeoutSec 5
    if ($backendResponse.StatusCode -eq 200) {
        Write-Host "  OK 后端服务正常运行" -ForegroundColor Green
        $loginData = $backendResponse.Content | ConvertFrom-Json
        $token = $loginData.data.token
        Write-Host "  OK 登录接口正常，获取到Token" -ForegroundColor Green
    } else {
        Write-Host "  FAIL 后端服务响应异常: $($backendResponse.StatusCode)" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "  FAIL 后端服务无法访问: $_" -ForegroundColor Red
    exit 1
}

# 4. 检查前端服务
Write-Host "`n[4/5] 检查前端服务 (端口 3000)..." -ForegroundColor Yellow
try {
    $frontendResponse = Invoke-WebRequest -Uri "http://localhost:3000" -Method GET -TimeoutSec 5
    if ($frontendResponse.StatusCode -eq 200) {
        Write-Host "  OK 前端服务正常运行" -ForegroundColor Green
    } else {
        Write-Host "  FAIL 前端服务响应异常: $($frontendResponse.StatusCode)" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "  FAIL 前端服务无法访问: $_" -ForegroundColor Red
    exit 1
}

# 5. 测试API功能
Write-Host "`n[5/5] 测试API功能..." -ForegroundColor Yellow
try {
    # 测试文档列表API
    $docUrl = "http://localhost:8080/api/document/list?page=1&size=10"
    $docResponse = Invoke-WebRequest -Uri $docUrl -Method GET -Headers @{Authorization="Bearer $token"} -TimeoutSec 5
    if ($docResponse.StatusCode -eq 200) {
        Write-Host "  OK 文档列表API正常" -ForegroundColor Green
    } else {
        Write-Host "  FAIL 文档列表API异常: $($docResponse.StatusCode)" -ForegroundColor Red
    }
    
    # 测试用户信息API
    $profileResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/profile/info" -Method GET -Headers @{Authorization="Bearer $token"} -TimeoutSec 5
    if ($profileResponse.StatusCode -eq 200) {
        Write-Host "  OK 用户信息API正常" -ForegroundColor Green
    } else {
        Write-Host "  FAIL 用户信息API异常: $($profileResponse.StatusCode)" -ForegroundColor Red
    }
} catch {
    Write-Host "  FAIL API测试失败: $_" -ForegroundColor Red
}

Write-Host "`n======================================" -ForegroundColor Cyan
Write-Host "   健康检查完成！" -ForegroundColor Green
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "系统状态总结：" -ForegroundColor White
Write-Host "  - MySQL服务: 运行中" -ForegroundColor Green
Write-Host "  - 数据库: 正常" -ForegroundColor Green
Write-Host "  - 后端服务: http://localhost:8080" -ForegroundColor Green
Write-Host "  - 前端服务: http://localhost:3000" -ForegroundColor Green
Write-Host ""
Write-Host "可以访问以下地址：" -ForegroundColor White
Write-Host "  - 前端界面: http://localhost:3000" -ForegroundColor Cyan
Write-Host "  - 后端API: http://localhost:8080" -ForegroundColor Cyan
Write-Host "  - Swagger文档: http://localhost:8080/swagger-ui.html" -ForegroundColor Cyan
Write-Host ""
Write-Host "默认管理员账号：" -ForegroundColor White
Write-Host "  - 用户名: admin" -ForegroundColor Yellow
Write-Host "  - 密码: 123456" -ForegroundColor Yellow
Write-Host ""
