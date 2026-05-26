package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.DocumentPermission;
import com.example.framework.mapper.DocumentPermissionMapper;
import com.example.framework.service.DocumentPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文档权限Service实现类
 */
@Service
public class DocumentPermissionServiceImpl extends ServiceImpl<DocumentPermissionMapper, DocumentPermission> implements DocumentPermissionService {
    
    @Override
    @Transactional
    public boolean grantPermission(Long documentId, Long userId, String permissionType, Long grantedBy) {
        // 检查是否已存在权限
        QueryWrapper<DocumentPermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("document_id", documentId);
        queryWrapper.eq("user_id", userId);
        
        DocumentPermission existing = this.getOne(queryWrapper);
        
        if (existing != null) {
            // 更新现有权限
            existing.setPermissionType(permissionType);
            existing.setGrantedBy(grantedBy);
            existing.setUpdateTime(LocalDateTime.now());
            return this.updateById(existing);
        } else {
            // 创建新权限
            DocumentPermission permission = new DocumentPermission();
            permission.setDocumentId(documentId);
            permission.setUserId(userId);
            permission.setPermissionType(permissionType);
            permission.setGrantedBy(grantedBy);
            permission.setCreateTime(LocalDateTime.now());
            permission.setUpdateTime(LocalDateTime.now());
            return this.save(permission);
        }
    }
    
    @Override
    @Transactional
    public boolean revokePermission(Long documentId, Long userId) {
        QueryWrapper<DocumentPermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("document_id", documentId);
        queryWrapper.eq("user_id", userId);
        
        return this.remove(queryWrapper);
    }
    
    @Override
    public boolean hasPermission(Long documentId, Long userId, String requiredPermission) {
        QueryWrapper<DocumentPermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("document_id", documentId);
        queryWrapper.eq("user_id", userId);
        
        // 检查过期时间
        queryWrapper.and(wrapper -> wrapper
            .isNull("expire_time")
            .or()
            .gt("expire_time", LocalDateTime.now())
        );
        
        DocumentPermission permission = this.getOne(queryWrapper);
        
        if (permission == null) {
            return false;
        }
        
        // 权限等级：admin > write > read
        int requiredLevel = getPermissionLevel(requiredPermission);
        int actualLevel = getPermissionLevel(permission.getPermissionType());
        
        return actualLevel >= requiredLevel;
    }
    
    @Override
    public List<DocumentPermission> getDocumentPermissions(Long documentId) {
        QueryWrapper<DocumentPermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("document_id", documentId);
        
        // 过滤过期权限
        queryWrapper.and(wrapper -> wrapper
            .isNull("expire_time")
            .or()
            .gt("expire_time", LocalDateTime.now())
        );
        
        return this.list(queryWrapper);
    }
    
    @Override
    public List<DocumentPermission> getUserPermissions(Long userId) {
        QueryWrapper<DocumentPermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        
        // 过滤过期权限
        queryWrapper.and(wrapper -> wrapper
            .isNull("expire_time")
            .or()
            .gt("expire_time", LocalDateTime.now())
        );
        
        return this.list(queryWrapper);
    }
    
    /**
     * 获取权限等级
     */
    private int getPermissionLevel(String permissionType) {
        if (permissionType == null) {
            return 0;
        }
        
        switch (permissionType.toLowerCase()) {
            case "admin":
                return 3;
            case "write":
                return 2;
            case "read":
                return 1;
            default:
                return 0;
        }
    }
}
