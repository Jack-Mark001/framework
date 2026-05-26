package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.DocumentContent;
import com.example.framework.mapper.DocumentContentMapper;
import com.example.framework.service.DocumentContentService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DocumentContentServiceImpl extends ServiceImpl<DocumentContentMapper, DocumentContent> implements DocumentContentService {
    
    @Override
    public DocumentContent getDocumentContent(Long documentId) {
        QueryWrapper<DocumentContent> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("document_id", documentId);
        return getOne(queryWrapper);
    }
    
    @Override
    public boolean saveDocumentContent(Long documentId, String content, Long editorId, String editorName) {
        DocumentContent docContent = new DocumentContent();
        docContent.setDocumentId(documentId);
        docContent.setContent(content);
        docContent.setVersion(1);
        docContent.setLastEditorId(editorId);
        docContent.setLastEditorName(editorName);
        return save(docContent);
    }
    
    @Override
    public boolean updateDocumentContent(Long documentId, String content, Long editorId, String editorName) {
        DocumentContent docContent = getDocumentContent(documentId);
        if (docContent != null) {
            docContent.setContent(content);
            docContent.setVersion(docContent.getVersion() + 1);
            docContent.setLastEditorId(editorId);
            docContent.setLastEditorName(editorName);
            docContent.setUpdateTime(LocalDateTime.now());
            return updateById(docContent);
        } else {
            return saveDocumentContent(documentId, content, editorId, editorName);
        }
    }
}
