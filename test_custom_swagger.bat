@echo off
chcp 65001 >nul
echo ========================================
echo   Testing Custom Swagger UI
echo ========================================
echo.

echo Opening custom Swagger UI in browser...
echo.
echo URL: http://localhost:8080/
echo.

start http://localhost:8080/

echo.
echo Browser should open automatically.
echo If not, please manually visit: http://localhost:8080/
echo.

pause
