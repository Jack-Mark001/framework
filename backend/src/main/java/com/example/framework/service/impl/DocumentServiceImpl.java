package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.AuditRecord;
import com.example.framework.entity.Document;
import com.example.framework.enums.DocumentStatus;
import com.example.framework.mapper.AuditRecordMapper;
import com.example.framework.mapper.DocumentMapper;
import com.example.framework.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 文档服务实现类
 */
@Service
public class DocumentServiceImpl extends ServiceImpl<DocumentMapper, Document> implements DocumentService {
    
    @Autowired
    private AuditRecordMapper auditRecordMapper;
    
    @Override
    @Transactional
    public Long uploadDocument(Document document, String filePath) {
        document.setFilePath(filePath);
        document.setStatus(DocumentStatus.DRAFT.getCode());
        document.setViewCount(0);
        document.setDownloadCount(0);
        document.setDeleted(0);
        document.setCreateTime(LocalDateTime.now());
        document.setUpdateTime(LocalDateTime.now());
        
        save(document);
        return document.getId();
    }
    
    @Override
    @Transactional
    public void submitForAudit(Long documentId, Long userId, String userName) {
        Document document = getById(documentId);
        if (document == null) {
            throw new RuntimeException("文档不存在");
        }
        
        String oldStatus = document.getStatus();
        document.setStatus(DocumentStatus.PENDING.getCode());
        document.setUpdateTime(LocalDateTime.now());
        updateById(document);
        
        // 记录审核日志
        saveAuditRecord(documentId, userId, userName, "submit", "提交审核", oldStatus, DocumentStatus.PENDING.getCode());
    }
    
    @Override
    @Transactional
    public void approveDocument(Long documentId, Long auditorId, String auditorName) {
        Document document = getById(documentId);
        if (document == null) {
            throw new RuntimeException("文档不存在");
        }
        
        String oldStatus = document.getStatus();
        document.setStatus(DocumentStatus.APPROVED.getCode());
        document.setAuditorId(auditorId);
        document.setAuditTime(LocalDateTime.now());
        document.setUpdateTime(LocalDateTime.now());
        updateById(document);
        
        // 记录审核日志
        saveAuditRecord(documentId, auditorId, auditorName, "approve", "审核通过", oldStatus, DocumentStatus.APPROVED.getCode());
    }
    
    @Override
    @Transactional
    public void rejectDocument(Long documentId, Long auditorId, String auditorName, String comment) {
        Document document = getById(documentId);
        if (document == null) {
            throw new RuntimeException("文档不存在");
        }
        
        String oldStatus = document.getStatus();
        document.setStatus(DocumentStatus.REJECTED.getCode());
        document.setAuditComment(comment);
        document.setAuditorId(auditorId);
        document.setAuditTime(LocalDateTime.now());
        document.setUpdateTime(LocalDateTime.now());
        updateById(document);
        
        // 记录审核日志
        saveAuditRecord(documentId, auditorId, auditorName, "reject", comment, oldStatus, DocumentStatus.REJECTED.getCode());
    }
    
    @Override
    @Async
    public void incrementViewCount(Long documentId) {
        // 使用UpdateWrapper直接更新，避免先查询再更新
        UpdateWrapper<Document> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", documentId);
        updateWrapper.setSql("view_count = view_count + 1");
        update(updateWrapper);
    }
    
    @Override
    @Async
    public void incrementDownloadCount(Long documentId) {
        // 使用UpdateWrapper直接更新，避免先查询再更新
        UpdateWrapper<Document> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", documentId);
        updateWrapper.setSql("download_count = download_count + 1");
        update(updateWrapper);
    }
    
    /**
     * 保存审核记录
     */
    private void saveAuditRecord(Long documentId, Long auditorId, String auditorName, 
                                  String action, String comment, String beforeStatus, String afterStatus) {
        AuditRecord record = new AuditRecord();
        record.setDocumentId(documentId);
        record.setAuditorId(auditorId);
        record.setAuditorName(auditorName);
        record.setAction(action);
        record.setComment(comment);
        record.setBeforeStatus(beforeStatus);
        record.setAfterStatus(afterStatus);
        record.setCreateTime(LocalDateTime.now());
        
        auditRecordMapper.insert(record);
    }
}
