package com.example.framework.controller;

import com.example.framework.common.Result;
import com.example.framework.entity.Document;
import com.example.framework.entity.DocumentContent;
import com.example.framework.enums.DocumentStatus;
import com.example.framework.security.SecurityUtils;
import com.example.framework.service.DocumentContentService;
import com.example.framework.service.DocumentService;
import com.example.framework.util.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * 文档内容控制器（在线阅读与正文保存；管理员只读不可保存）
 */
@RestController
@RequestMapping("/api/document/content")
public class DocumentContentController {
    
    @Autowired
    private DocumentContentService documentContentService;
    
    @Autowired
    private DocumentService documentService;

    @Autowired
    private FileStorageService fileStorageService;
    
    /**
     * 获取文档内容（需具备与文档详情一致的查看权限）
     */
    @GetMapping("/{documentId}")
    public Result<DocumentContent> getContent(@PathVariable Long documentId) {
        Long currentUserId = SecurityUtils.currentUserId().orElse(null);
        Document document = documentService.getById(documentId);
        if (document == null) {
            return Result.error(404, "文档不存在");
        }
        if (!canUserViewDocument(document, currentUserId)) {
            return Result.error(403, "无权查看此文档内容");
        }

        DocumentContent content = documentContentService.getDocumentContent(documentId);
        if (content == null) {
            DocumentContent empty = new DocumentContent();
            empty.setDocumentId(documentId);
            empty.setContent("");
            return Result.success(empty);
        }
        return Result.success(content);
    }
    
    /**
     * 保存文档内容
     */
    @PostMapping
    public Result<Boolean> saveContent(@RequestBody SaveContentRequest request) {
        Long uid = SecurityUtils.requireUserId();
        if (request.getEditorId() == null || !request.getEditorId().equals(uid)) {
            return Result.error(403, "编辑者与登录账号不一致");
        }

        Document document = documentService.getById(request.getDocumentId());
        if (document == null) {
            return Result.error(404, "文档不存在");
        }

        if (!canUserEdit(document, uid)) {
            if (SecurityUtils.isAdmin()) {
                return Result.error(403, "管理员仅可在线阅读，不可保存正文");
            }
            return Result.error(403, "无权保存在线正文（仅草稿或已拒绝状态的作者可保存）");
        }

        boolean result = documentContentService.updateDocumentContent(
                request.getDocumentId(),
                request.getContent(),
                request.getEditorId(),
                request.getEditorName()
        );
        if (!result) {
            return Result.error(500, "保存正文失败");
        }
        // 纯文本类附件：在线保存同时写回磁盘上的原文件，下载即可拿到最新内容
        if (isPlainTextAttachment(document) && document.getFilePath() != null && !document.getFilePath().isBlank()) {
            try {
                fileStorageService.overwriteTextFile(document.getFilePath(), request.getContent());
            } catch (IOException e) {
                return Result.error(500, "正文已写入数据库，但写回附件文件失败：" + e.getMessage());
            }
        }
        return Result.success(true);
    }

    private static boolean isPlainTextAttachment(Document document) {
        String name = document.getFileName();
        if (name != null) {
            String lower = name.toLowerCase();
            if (lower.endsWith(".txt") || lower.endsWith(".md") || lower.endsWith(".markdown") || lower.endsWith(".log")) {
                return true;
            }
        }
        String ft = document.getFileType();
        if (ft != null) {
            String ftl = ft.toLowerCase();
            return ftl.contains("text/plain") || ftl.contains("text/markdown");
        }
        return false;
    }
    
    /**
     * 管理员在线审阅仅只读，不可保存正文；普通作者仅在草稿/已拒绝时可保存在线正文。
     */
    private boolean canUserEdit(Document document, Long userId) {
        if (SecurityUtils.isAdmin()) {
            return false;
        }
        if (userId == null || !userId.equals(document.getAuthorId())) {
            return false;
        }
        String st = document.getStatus();
        return DocumentStatus.DRAFT.getCode().equals(st)
                || DocumentStatus.REJECTED.getCode().equals(st);
    }

    /** 与 DocumentController 文档详情可见范围一致 */
    private boolean canUserViewDocument(Document document, Long currentUserId) {
        if (SecurityUtils.isAdmin()) {
            return true;
        }
        if (DocumentStatus.APPROVED.getCode().equals(document.getStatus())) {
            return true;
        }
        if (DocumentStatus.ARCHIVED.getCode().equals(document.getStatus())) {
            return true;
        }
        if (DocumentStatus.REJECTED.getCode().equals(document.getStatus())) {
            return true;
        }
        return currentUserId != null && currentUserId.equals(document.getAuthorId());
    }
    
    /**
     * 保存内容请求对象
     */
    static class SaveContentRequest {
        private Long documentId;
        private String content;
        private Long editorId;
        private String editorName;
        
        public Long getDocumentId() { return documentId; }
        public void setDocumentId(Long documentId) { this.documentId = documentId; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Long getEditorId() { return editorId; }
        public void setEditorId(Long editorId) { this.editorId = editorId; }
        public String getEditorName() { return editorName; }
        public void setEditorName(String editorName) { this.editorName = editorName; }
    }
}
