package com.example.framework.controller;

import com.example.framework.common.Result;
import com.example.framework.entity.Folder;
import com.example.framework.security.SecurityUtils;
import com.example.framework.service.FolderService;
import com.example.framework.util.PermissionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文件夹控制器
 */
@RestController
@RequestMapping("/api/folder")
public class FolderController {
    
    @Autowired
    private FolderService folderService;
    
    @Autowired
    private PermissionValidator permissionValidator;
    
    /**
     * 创建文件夹
     */
    @PostMapping
    public Result<Long> createFolder(@RequestBody Folder folder) {
        Long uid = SecurityUtils.requireUserId();
        if (folder.getOwnerId() != null && !folder.getOwnerId().equals(uid)) {
            return Result.error(403, "所有者与本账号不一致");
        }
        folder.setOwnerId(uid);
        Long folderId = folderService.createFolder(folder);
        return Result.success(folderId);
    }
    
    /**
     * 获取用户的文件夹列表
     */
    @GetMapping("/list")
    public Result<List<Folder>> list(
            @RequestParam Long userId,
            @RequestParam(required = false) Long parentId) {
        Long uid = SecurityUtils.requireUserId();
        if (!uid.equals(userId) && !SecurityUtils.isAdmin()) {
            return Result.error(403, "无权查看他人的文件夹列表");
        }
        List<Folder> folders = folderService.getUserFolders(userId, parentId);
        return Result.success(folders);
    }
    
    /**
     * 重命名文件夹
     */
    @PutMapping("/{id}/rename")
    public Result<Boolean> rename(@PathVariable Long id,
                                   @RequestParam String name) {
        Long currentUserId = SecurityUtils.requireUserId();
        permissionValidator.validateFolderOwner(id, currentUserId);
        
        boolean result = folderService.renameFolder(id, name);
        return Result.success(result);
    }
    
    /**
     * 删除文件夹
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.requireUserId();
        permissionValidator.validateFolderOwner(id, currentUserId);
        
        boolean result = folderService.deleteFolder(id);
        return Result.success(result);
    }
    
    /**
     * 移动文件夹
     */
    @PutMapping("/{id}/move")
    public Result<Boolean> move(@PathVariable Long id,
                                 @RequestParam Long newParentId) {
        Long currentUserId = SecurityUtils.requireUserId();
        permissionValidator.validateFolderOwner(id, currentUserId);
        
        boolean result = folderService.moveFolder(id, newParentId);
        return Result.success(result);
    }
}
