package com.example.framework.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.OperationLog;

import java.time.LocalDateTime;

/**
 * 操作日志Service接口
 */
public interface OperationLogService extends IService<OperationLog> {
    
    /**
     * 记录操作日志
     */
    void logOperation(Long userId, String userName, String operationType, 
                     String module, Long targetId, String targetName, 
                     String description, String ipAddress);
    
    /**
     * 记录操作日志（带详细信息）
     */
    void logOperationWithDetails(Long userId, String userName, String operationType,
                                String module, Long targetId, String targetName,
                                String description, String requestMethod, String requestUrl,
                                String ipAddress, String userAgent, Integer executionTime,
                                Integer status, String errorMessage, String extraData);

    /**
     * 管理员分页查询全站操作日志（仅应由管理员 Controller 调用）
     */
    Page<OperationLog> pageAdmin(Page<OperationLog> page, Long userId, String userName,
                                 String operationType, String module, String ipAddress,
                                 LocalDateTime startTime, LocalDateTime endTime);
}
