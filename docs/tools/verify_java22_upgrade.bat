@echo off
chcp 65001 >nul
echo ======================================
echo   Java 22 Upgrade Verification
echo ======================================
echo.

echo [1] Checking Maven Java version...
echo ----------------------------------------
mvn -version 2>&1 | findstr "Java version"
echo.

echo [2] Checking POM configuration...
echo ----------------------------------------
cd /d "%~dp0framework\backend"
findstr "<java.version>" pom.xml
echo.

echo [3] Testing compilation...
echo ----------------------------------------
echo Compiling project with Java 22...
call mvn clean compile -q
if %errorlevel% equ 0 (
    echo [OK] Compilation successful!
) else (
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)
echo.

echo [4] Checking startup script...
echo ----------------------------------------
cd /d "%~dp0"
findstr "JAVA_HOME" start-backend.bat | findstr "New Folder"
if %errorlevel% equ 0 (
    echo [OK] Startup script configured for Java 22
) else (
    echo [WARN] Startup script may not be configured correctly
)
echo.

echo ======================================
echo   Verification Summary
echo ======================================
echo.

for /f "tokens=*" %%a in ('mvn -version 2^>^&1 ^| findstr "Java version"') do (
    set java_info=%%a
)

echo %java_info% | findstr "22" >nul 2>&1
if %errorlevel% equ 0 (
    echo [SUCCESS] Project is configured to use Java 22!
    echo.
    echo You can now start the application:
    echo   - Run: start-backend.bat
    echo   - Or: cd framework\backend ^&^& mvn spring-boot:run
) else (
    echo [INFO] Maven Java version check completed
    echo Please verify: mvn -version
)
echo.

pause
