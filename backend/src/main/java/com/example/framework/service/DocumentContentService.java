package com.example.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.DocumentContent;

public interface DocumentContentService extends IService<DocumentContent> {
    
    /**
     * 获取文档内容
     */
    DocumentContent getDocumentContent(Long documentId);
    
    /**
     * 保存文档内容
     */
    boolean saveDocumentContent(Long documentId, String content, Long editorId, String editorName);
    
    /**
     * 更新文档内容
     */
    boolean updateDocumentContent(Long documentId, String content, Long editorId, String editorName);
}
