@echo off
chcp 65001 >nul
echo ======================================
echo    设置Java 22为系统默认Java版本
echo ======================================
echo.

set JAVA_HOME=E:\New Folder
set PATH=%JAVA_HOME%\bin;%PATH%

echo 当前Java版本：
java -version
echo.
echo Maven使用的Java版本：
mvn -version | findstr "Java version"
echo.
echo ======================================
echo Java 22已设置为当前会话的默认版本
echo ======================================
echo.
echo 注意：这只是临时设置当前CMD窗口
echo 如需永久设置，请手动修改系统环境变量
echo.
pause
