@echo off
REM =============================================
REM Windows数据库备份脚本
REM =============================================

SET MYSQL_USER=root
SET MYSQL_PASSWORD=123456
SET MYSQL_HOST=localhost
SET MYSQL_PORT=3306
SET DATABASE_NAME=framework_db
SET BACKUP_DIR=F:\aaasomehomework\code\framework\framework\backups

REM 创建备份目录
if not exist %BACKUP_DIR% mkdir %BACKUP_DIR%

REM 生成备份文件名(包含日期时间)
FOR /F "tokens=2 delims==" %%I IN ('wmic os get localdatetime /value') DO SET datetime=%%I
SET BACKUP_FILE=%BACKUP_DIR%\backup_%datetime:~0,8%_%datetime:~8,6%.sql

ECHO 开始备份数据库...
mysqldump -h%MYSQL_HOST% -P%MYSQL_PORT% -u%MYSQL_USER% -p%MYSQL_PASSWORD% ^
  --single-transaction ^
  --routines ^
  --triggers ^
  --events ^
  %DATABASE_NAME% > %BACKUP_FILE%

IF %ERRORLEVEL% EQU 0 (
    ECHO 备份成功! 文件: %BACKUP_FILE%
    
    REM 删除7天前的备份文件
    FORFILES /P %BACKUP_DIR% /S /M *.sql /D -7 /C "cmd /c del @path"
    ECHO 已清理7天前的备份文件
) ELSE (
    ECHO 备份失败! 错误代码: %ERRORLEVEL%
)

PAUSE
