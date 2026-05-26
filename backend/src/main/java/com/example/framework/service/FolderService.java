package com.example.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.Folder;

import java.util.List;

public interface FolderService extends IService<Folder> {
    
    /**
     * 创建文件夹
     */
    Long createFolder(Folder folder);
    
    /**
     * 获取用户的文件夹列表
     */
    List<Folder> getUserFolders(Long userId, Long parentId);
    
    /**
     * 重命名文件夹
     */
    boolean renameFolder(Long folderId, String newName);
    
    /**
     * 删除文件夹（包括其下的所有文档和子文件夹）
     */
    boolean deleteFolder(Long folderId);
    
    /**
     * 移动文件夹
     */
    boolean moveFolder(Long folderId, Long newParentId);
}
