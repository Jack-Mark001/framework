package com.example.framework.util;

import com.example.framework.entity.Document;
import com.example.framework.entity.Folder;
import com.example.framework.exception.BusinessException;
import com.example.framework.security.SecurityUtils;
import com.example.framework.service.DocumentPermissionService;
import com.example.framework.service.DocumentService;
import com.example.framework.service.FolderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 权限验证工具类
 */
@Component
public class PermissionValidator {
    
    @Autowired
    private DocumentService documentService;
    
    @Autowired
    private FolderService folderService;
    
    @Autowired
    private DocumentPermissionService documentPermissionService;
    
    /**
     * 验证文档操作权限
     * @param documentId 文档ID
     * @param currentUserId 当前用户ID
     * @param requiredPermission 需要的权限类型: read/write/admin
     * @throws BusinessException 如果权限不足
     */
    public void validateDocumentPermission(Long documentId, Long currentUserId, String requiredPermission) {
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        
        Document document = documentService.getById(documentId);
        if (document == null) {
            throw new BusinessException(404, "文档不存在");
        }
        
        // 检查逻辑删除
        if (document.getDeleted() != null && document.getDeleted() == 1) {
            throw new BusinessException(404, "文档不存在");
        }

        // 系统管理员具备全部文档操作权限
        if (SecurityUtils.isAdmin()) {
            return;
        }
        
        // 检查文档级权限
        if (!documentPermissionService.hasPermission(documentId, currentUserId, requiredPermission)) {
            // 如果没有显式权限,检查是否是文档作者(作者默认拥有admin权限)；兼容 JDBC Long / Integer 不一致
            if (!sameNumericUser(currentUserId, document.getAuthorId())) {
                throw new BusinessException(403, "无权执行此操作");
            }
        }
    }

    private static boolean sameNumericUser(Long currentUserId, Object authorId) {
        if (currentUserId == null || authorId == null) {
            return false;
        }
        if (authorId instanceof Number n) {
            return currentUserId.longValue() == n.longValue();
        }
        return false;
    }
    
    /**
     * 验证文件夹操作权限
     * @param folderId 文件夹ID
     * @param currentUserId 当前用户ID
     * @throws BusinessException 如果权限不足
     */
    public void validateFolderOwner(Long folderId, Long currentUserId) {
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        
        Folder folder = folderService.getById(folderId);
        if (folder == null) {
            throw new BusinessException(404, "文件夹不存在");
        }
        
        // 检查逻辑删除
        if (folder.getDeleted() != null && folder.getDeleted() == 1) {
            throw new BusinessException(404, "文件夹不存在");
        }
        
        // 只有所有者才能操作文件夹
        if (!currentUserId.equals(folder.getOwnerId())) {
            throw new BusinessException(403, "无权执行此操作");
        }
    }
    
    /**
     * 验证是否是文档作者
     * @param documentId 文档ID
     * @param currentUserId 当前用户ID
     * @throws BusinessException 如果不是作者
     */
    public void validateDocumentAuthor(Long documentId, Long currentUserId) {
        if (currentUserId == null) {
            throw new BusinessException(401, "请先登录");
        }
        
        Document document = documentService.getById(documentId);
        if (document == null) {
            throw new BusinessException(404, "文档不存在");
        }
        
        if (SecurityUtils.isAdmin()) {
            return;
        }
        if (!sameNumericUser(currentUserId, document.getAuthorId())) {
            throw new BusinessException(403, "只有文档作者才能执行此操作");
        }
    }
}
