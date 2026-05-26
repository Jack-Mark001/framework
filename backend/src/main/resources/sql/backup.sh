#!/bin/bash
# =============================================
# Linux/Mac数据库备份脚本
# =============================================

MYSQL_USER="root"
MYSQL_PASSWORD="123456"
MYSQL_HOST="localhost"
MYSQL_PORT="3306"
DATABASE_NAME="framework_db"
BACKUP_DIR="./backups"

# 创建备份目录
mkdir -p $BACKUP_DIR

# 生成备份文件名(包含日期时间)
BACKUP_FILE="$BACKUP_DIR/backup_$(date +%Y%m%d_%H%M%S).sql"

echo "开始备份数据库..."
mysqldump -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD \
  --single-transaction \
  --routines \
  --triggers \
  --events \
  $DATABASE_NAME > $BACKUP_FILE

if [ $? -eq 0 ]; then
    echo "备份成功! 文件: $BACKUP_FILE"
    
    # 删除7天前的备份文件
    find $BACKUP_DIR -name "*.sql" -mtime +7 -delete
    echo "已清理7天前的备份文件"
else
    echo "备份失败! 错误代码: $?"
fi
