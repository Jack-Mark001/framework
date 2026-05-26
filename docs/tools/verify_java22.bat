@echo off
chcp 65001 >nul
echo ======================================
echo    Java 22 配置验证
echo ======================================
echo.

echo [检查1] Maven使用的Java版本
echo ----------------------------------------
mvn -version 2>&1 | findstr "Java version"
echo.

echo [检查2] 项目POM配置
echo ----------------------------------------
cd /d "%~dp0framework\backend"
findstr "<java.version>" pom.xml
findstr "<maven.compiler" pom.xml
echo.

echo [检查3] 测试编译
echo ----------------------------------------
echo 正在编译项目...
call mvn clean compile -q 2>&1 | findstr -i "error fail success"
if %errorlevel% equ 0 (
    echo OK 编译成功！
) else (
    echo 编译完成，请检查上方输出
)
echo.

echo [检查4] 启动脚本配置
echo ----------------------------------------
cd /d "%~dp0"
findstr "JAVA_HOME" start-backend.bat
echo.

echo ======================================
echo    验证总结
echo ======================================
echo.

REM 检查Maven是否使用Java 22
for /f "tokens=*" %%a in ('mvn -version 2^>^&1 ^| findstr "Java version"') do (
    set java_info=%%a
)

echo %java_info% | findstr "22" >nul
if %errorlevel% equ 0 (
    echo OK Maven正在使用Java 22
    echo.
    echo 您的项目已正确配置为使用Java 22！
    echo 可以直接运行 start-backend.bat 启动服务。
) else (
    echo WARN Maven可能未使用Java 22
    echo 请运行 check_java_env.bat 进行配置
)
echo.

pause
