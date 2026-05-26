@echo off
chcp 65001 >nul
echo ========================================
echo 修复 audit_record 表结构
echo ========================================
echo.

echo 正在执行SQL补丁...
echo.

mysql -u root -p framework_db < "%~dp0patch_audit_record_fields.sql"

if %errorlevel% equ 0 (
    echo.
    echo ✓ 修复成功！
    echo.
    echo 请重启后端服务使更改生效
) else (
    echo.
    echo ✗ 执行失败
    echo.
    echo 请手动执行以下SQL文件：
    echo %~dp0patch_audit_record_fields.sql
)

echo.
pause
