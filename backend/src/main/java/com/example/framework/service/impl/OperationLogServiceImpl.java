package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.OperationLog;
import com.example.framework.mapper.OperationLogMapper;
import com.example.framework.service.OperationLogService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 操作日志Service实现类
 */
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {
    
    @Override
    @Async
    public void logOperation(Long userId, String userName, String operationType,
                            String module, Long targetId, String targetName,
                            String description, String ipAddress) {
        logOperationWithDetails(userId, userName, operationType, module, targetId,
                               targetName, description, null, null, ipAddress,
                               null, null, 1, null, null);
    }
    
    @Override
    @Async
    public void logOperationWithDetails(Long userId, String userName, String operationType,
                                       String module, Long targetId, String targetName,
                                       String description, String requestMethod, String requestUrl,
                                       String ipAddress, String userAgent, Integer executionTime,
                                       Integer status, String errorMessage, String extraData) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUserName(userName);
        log.setOperationType(operationType);
        log.setModule(module);
        log.setTargetId(targetId);
        log.setTargetName(targetName);
        log.setDescription(description);
        log.setRequestMethod(requestMethod);
        log.setRequestUrl(requestUrl);
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setExecutionTime(executionTime);
        log.setStatus(status != null ? status : 1);
        log.setErrorMessage(errorMessage);
        log.setExtraData(extraData);
        log.setCreateTime(LocalDateTime.now());
        
        this.save(log);
    }

    @Override
    public Page<OperationLog> pageAdmin(Page<OperationLog> page, Long userId, String userName,
                                        String operationType, String module, String ipAddress,
                                        LocalDateTime startTime, LocalDateTime endTime) {
        QueryWrapper<OperationLog> q = new QueryWrapper<>();
        if (userId != null) {
            q.eq("user_id", userId);
        }
        if (userName != null && !userName.isBlank()) {
            q.like("user_name", userName.trim());
        }
        if (operationType != null && !operationType.isBlank()) {
            q.like("operation_type", operationType.trim());
        }
        if (module != null && !module.isBlank()) {
            q.eq("module", module.trim());
        }
        if (ipAddress != null && !ipAddress.isBlank()) {
            q.like("ip_address", ipAddress.trim());
        }
        if (startTime != null) {
            q.ge("create_time", startTime);
        }
        if (endTime != null) {
            q.le("create_time", endTime);
        }
        q.orderByDesc("create_time");
        return page(page, q);
    }
}
