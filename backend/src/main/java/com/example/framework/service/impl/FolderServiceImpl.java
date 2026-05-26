package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.Document;
import com.example.framework.entity.Folder;
import com.example.framework.mapper.DocumentMapper;
import com.example.framework.mapper.FolderMapper;
import com.example.framework.service.FolderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FolderServiceImpl extends ServiceImpl<FolderMapper, Folder> implements FolderService {
    
    @Autowired
    private DocumentMapper documentMapper;
    
    @Override
    public Long createFolder(Folder folder) {
        save(folder);
        return folder.getId();
    }
    
    @Override
    public List<Folder> getUserFolders(Long userId, Long parentId) {
        if (userId == null) {
            return java.util.Collections.emptyList();
        }
        
        QueryWrapper<Folder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("owner_id", userId);
        
        // 处理parentId：如果为null或0，都查询根目录文件夹
        if (parentId != null && parentId != 0) {
            queryWrapper.eq("parent_id", parentId);
        } else {
            queryWrapper.eq("parent_id", 0);
        }
        
        queryWrapper.orderByDesc("create_time");
        return list(queryWrapper);
    }
    
    @Override
    public boolean renameFolder(Long folderId, String newName) {
        Folder folder = getById(folderId);
        if (folder != null) {
            folder.setName(newName);
            return updateById(folder);
        }
        return false;
    }
    
    @Override
    @Transactional
    public boolean deleteFolder(Long folderId) {
        // 删除文件夹下的所有文档
        QueryWrapper<Document> docQuery = new QueryWrapper<>();
        docQuery.eq("folder_id", folderId);
        documentMapper.delete(docQuery);
        
        // 递归删除子文件夹
        QueryWrapper<Folder> folderQuery = new QueryWrapper<>();
        folderQuery.eq("parent_id", folderId);
        List<Folder> subFolders = list(folderQuery);
        for (Folder subFolder : subFolders) {
            deleteFolder(subFolder.getId());
        }
        
        // 删除当前文件夹
        return removeById(folderId);
    }
    
    @Override
    public boolean moveFolder(Long folderId, Long newParentId) {
        Folder folder = getById(folderId);
        if (folder != null) {
            folder.setParentId(newParentId != null ? newParentId : 0);
            return updateById(folder);
        }
        return false;
    }
}
