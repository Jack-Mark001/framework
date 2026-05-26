#!/bin/bash

echo "========================================"
echo "  执行新功能数据库脚本"
echo "========================================"
echo ""

read -p "请输入MySQL用户名 (默认root): " MYSQL_USER
MYSQL_USER=${MYSQL_USER:-root}

read -sp "请输入MySQL密码: " MYSQL_PASS
echo ""

echo ""
echo "正在执行数据库脚本..."
echo ""

mysql -u "$MYSQL_USER" -p"$MYSQL_PASS" framework_db < "$(dirname "$0")/new_features.sql"

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================"
    echo "  数据库脚本执行成功！"
    echo "========================================"
    echo ""
    echo "已创建以下新表："
    echo "  - user_profile (用户资料)"
    echo "  - document_permission (文档权限)"
    echo "  - folder_permission (文件夹权限)"
    echo "  - operation_log (操作日志)"
    echo "  - message (站内消息)"
    echo "  - document_summary (文档摘要)"
    echo "  - document_fingerprint (文档指纹)"
    echo "  - ocr_text (OCR文本)"
    echo "  - document_tag (文档标签)"
    echo ""
    echo "已扩展以下表："
    echo "  - user (添加密码重置字段)"
    echo "  - document (添加摘要和检测字段)"
    echo ""
else
    echo ""
    echo "========================================"
    echo "  数据库脚本执行失败！"
    echo "========================================"
    echo ""
    echo "请检查："
    echo "  1. MySQL服务是否启动"
    echo "  2. 用户名和密码是否正确"
    echo "  3. framework_db数据库是否存在"
    echo ""
fi
