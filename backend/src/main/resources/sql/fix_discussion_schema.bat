@echo off
chcp 65001 >nul
echo ========================================
echo 修复讨论区数据库表结构
echo ========================================
echo.
echo 此脚本将执行以下操作：
echo 1. 重命名字段：creator_id -^> author_id, user_id -^> author_id
echo 2. 添加缺失字段：topic_kind, document_name, content, pinned, locked, like_count等
echo 3. 修改字段约束：document_id 允许NULL
echo.
echo 请确保：
echo - MySQL服务正在运行
echo - 知道数据库密码
echo - 已备份重要数据（如有）
echo.
pause

echo.
echo 正在执行SQL补丁...
echo.

mysql -u root -p framework_db < "%~dp0patch_discussion_schema_alignment.sql"

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo ✓ 修复成功！
    echo ========================================
    echo.
    echo 下一步操作：
    echo 1. 验证表结构：DESCRIBE discussion_topic; 和 DESCRIBE comment;
    echo 2. 重启后端服务
    echo 3. 测试讨论区功能
    echo.
) else (
    echo.
    echo ========================================
    echo ✗ 执行失败
    echo ========================================
    echo.
    echo 可能的原因：
    echo 1. MySQL未启动
    echo 2. 数据库密码错误
    echo 3. 字段已存在（可以忽略，继续执行其他SQL）
    echo.
    echo 建议：
    echo - 手动执行 SQL 文件查看具体错误
    echo - 或参考文档：DISCUSSION_SCHEMA_FIX.md
    echo.
)

pause
