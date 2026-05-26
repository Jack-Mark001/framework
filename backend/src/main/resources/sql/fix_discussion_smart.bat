@echo off
chcp 65001 >nul
echo ========================================
echo 智能修复讨论区数据库表结构（安全版）
echo ========================================
echo.
echo 此脚本特点：
echo ✓ 自动检测字段是否存在
echo ✓ 只修改需要的部分
echo ✓ 可以安全重复执行
echo ✓ 不会产生错误
echo.
pause

echo.
echo 正在执行智能修复脚本...
echo.

mysql -u root -p framework_db < "%~dp0patch_discussion_schema_smart.sql"

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo ✓ 修复成功！
    echo ========================================
    echo.
    echo 下一步：
    echo 1. 检查上方输出的表结构是否正确
    echo 2. 重启后端服务
    echo 3. 测试讨论区功能
    echo.
) else (
    echo.
    echo ========================================
    echo ✗ 执行失败
    echo ========================================
    echo.
    echo 请检查：
    echo 1. MySQL服务是否运行
    echo 2. 数据库密码是否正确
    echo 3. framework_db 数据库是否存在
    echo.
)

pause
