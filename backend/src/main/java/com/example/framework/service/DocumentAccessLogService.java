package com.example.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.DocumentAccessLog;

import java.util.List;
import java.util.Map;

public interface DocumentAccessLogService extends IService<DocumentAccessLog> {
    
    /**
     * 记录访问日志
     */
    void logAccess(Long documentId, Long userId, String userName, String action, String ipAddress);
    
    /**
     * 获取文档统计数据
     */
    Map<String, Object> getDocumentStatistics();
    
    /**
     * 获取用户活跃度统计
     */
    Map<String, Object> getUserActivityStatistics();
    
    /**
     * 获取每日上传量统计
     */
    Map<String, Object> getDailyUploadStatistics();
    
    /**
     * 获取用户活跃度按天统计
     */
    List<Map<String, Object>> getUserActivityByDay();
}
