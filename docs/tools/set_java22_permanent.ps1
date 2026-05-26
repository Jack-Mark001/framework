# 永久设置Java 22为系统默认（需要管理员权限）
# 右键此文件 -> "以管理员身份运行"

Write-Host "======================================" -ForegroundColor Cyan
Write-Host "   永久设置Java 22环境变量" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

$java22Path = "E:\New Folder"

# 检查Java 22是否存在
if (!(Test-Path "$java22Path\bin\java.exe")) {
    Write-Host "错误: Java 22未找到在 $java22Path" -ForegroundColor Red
    Write-Host "请确认Java 22安装路径是否正确" -ForegroundColor Yellow
    pause
    exit
}

Write-Host "检测到Java 22位于: $java22Path" -ForegroundColor Green
& "$java22Path\bin\java.exe" -version 2>&1 | Select-String "version" | ForEach-Object { Write-Host $_ -ForegroundColor Green }
Write-Host ""

# 询问用户是否继续
Write-Host "警告: 此操作将修改系统环境变量，需要管理员权限" -ForegroundColor Yellow
Write-Host "是否继续？(Y/N)" -ForegroundColor Yellow
$confirm = Read-Host

if ($confirm -ne "Y" -and $confirm -ne "y") {
    Write-Host "操作已取消" -ForegroundColor Yellow
    pause
    exit
}

try {
    # 设置JAVA_HOME
    Write-Host "`n[1/3] 设置JAVA_HOME..." -ForegroundColor Cyan
    [Environment]::SetEnvironmentVariable("JAVA_HOME", $java22Path, "Machine")
    Write-Host "  OK JAVA_HOME已设置为: $java22Path" -ForegroundColor Green
    
    # 更新Path变量
    Write-Host "`n[2/3] 更新Path变量..." -ForegroundColor Cyan
    $currentPath = [Environment]::GetEnvironmentVariable("Path", "Machine")
    
    # 移除旧的Java路径
    $pathEntries = $currentPath.Split(';') | Where-Object { 
        $_ -notmatch 'java' -and $_ -notmatch 'jdk' -and $_ -notmatch 'jre' 
    }
    
    # 添加新的Java路径到最前面
    $newPath = "$java22Path\bin;" + ($pathEntries -join ';')
    [Environment]::SetEnvironmentVariable("Path", $newPath, "Machine")
    Write-Host "  OK Path已更新，Java 22 bin目录已添加到最前面" -ForegroundColor Green
    
    # 验证设置
    Write-Host "`n[3/3] 验证设置..." -ForegroundColor Cyan
    $env:JAVA_HOME = $java22Path
    $env:Path = "$java22Path\bin;$env:Path"
    
    Write-Host "`n当前Java版本：" -ForegroundColor White
    & "$java22Path\bin\java.exe" -version 2>&1 | Select-String "version" | ForEach-Object { Write-Host "  $_" -ForegroundColor Green }
    
    Write-Host "`nMaven将使用的Java版本：" -ForegroundColor White
    mvn -version 2>&1 | Select-String "Java version" | ForEach-Object { Write-Host "  $_" -ForegroundColor Green }
    
    Write-Host "`n======================================" -ForegroundColor Cyan
    Write-Host "   设置完成！" -ForegroundColor Green
    Write-Host "======================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "重要提示：" -ForegroundColor Yellow
    Write-Host "1. 请关闭所有已打开的命令行窗口" -ForegroundColor White
    Write-Host "2. 重新打开命令行窗口以使更改生效" -ForegroundColor White
    Write-Host "3. 运行 'java -version' 验证设置" -ForegroundColor White
    Write-Host ""
    
} catch {
    Write-Host "`n错误: 设置失败 - $_" -ForegroundColor Red
    Write-Host "请确保以管理员身份运行此脚本" -ForegroundColor Yellow
}

Write-Host ""
pause
