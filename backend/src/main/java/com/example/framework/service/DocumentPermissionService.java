package com.example.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.DocumentPermission;

import java.util.List;

/**
 * 文档权限Service接口
 */
public interface DocumentPermissionService extends IService<DocumentPermission> {
    
    /**
     * 授予文档权限
     */
    boolean grantPermission(Long documentId, Long userId, String permissionType, Long grantedBy);
    
    /**
     * 撤销文档权限
     */
    boolean revokePermission(Long documentId, Long userId);
    
    /**
     * 检查用户是否有文档权限
     */
    boolean hasPermission(Long documentId, Long userId, String requiredPermission);
    
    /**
     * 获取文档的所有权限列表
     */
    List<DocumentPermission> getDocumentPermissions(Long documentId);
    
    /**
     * 获取用户的文档权限列表
     */
    List<DocumentPermission> getUserPermissions(Long userId);
}
