@echo off
echo ========================================
echo   Execute New Features Database Script
echo ========================================
echo.

set /p MYSQL_USER="Enter MySQL username (default root): "
if "%MYSQL_USER%"=="" set MYSQL_USER=root

set /p MYSQL_PASS="Enter MySQL password: "

echo.
echo Executing database script...
echo.

mysql -u %MYSQL_USER% -p%MYSQL_PASS% framework_db < "%~dp0new_features.sql"

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo   Database script executed successfully!
    echo ========================================
    echo.
    echo Created tables:
    echo   - user_profile
    echo   - document_permission
    echo   - folder_permission
    echo   - operation_log
    echo   - message
    echo   - document_summary
    echo   - document_fingerprint
    echo   - ocr_text
    echo   - document_tag
    echo.
) else (
    echo.
    echo ========================================
    echo   Database script execution FAILED!
    echo ========================================
    echo.
    echo Please check:
    echo   1. MySQL service is running
    echo   2. Username and password are correct
    echo   3. framework_db database exists
    echo.
)

pause
