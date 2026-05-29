@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo.
echo ========================================
echo   微博热搜爬虫 - 文档系统数据填充工具
echo ========================================
echo.
echo 正在启动爬虫程序...
echo.

REM 尝试用 python 或 python3 运行
python scraper.py 2>nul
if %errorlevel% neq 0 (
    python3 scraper.py 2>nul
    if %errorlevel% neq 0 (
        echo [FAIL] 未找到 Python，请先安装 Python 3
        echo 下载地址: https://www.python.org/downloads/
        pause
        exit /b 1
    )
)
