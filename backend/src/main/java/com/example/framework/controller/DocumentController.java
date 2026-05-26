package com.example.framework.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.framework.common.Result;
import com.example.framework.dto.DocumentAiAnalyzeResult;
import com.example.framework.entity.Document;
import com.example.framework.enums.DocumentStatus;
import com.example.framework.service.DocumentService;
import com.example.framework.service.QwenDocumentAnalyzeService;
import com.example.framework.security.JwtUserPrincipal;
import com.example.framework.security.SecurityUtils;
import com.example.framework.util.DocumentTextSample;
import com.example.framework.util.FileStorageService;
import com.example.framework.util.PermissionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文档控制器
 */
@RestController
@RequestMapping("/api/document")
public class DocumentController {
    
    @Autowired
    private DocumentService documentService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Autowired
    private PermissionValidator permissionValidator;

    @Autowired
    private QwenDocumentAnalyzeService qwenDocumentAnalyzeService;
    
    /**
     * 上传文档
     */
    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "folderId", required = false) Long folderId,
            @RequestParam(value = "authorId", required = false) Long authorId,
            @RequestParam(value = "authorName", required = false) String authorName) {
        
        System.out.println("========== 开始上传文件 ==========");
        System.out.println("文件名: " + file.getOriginalFilename());
        System.out.println("文件大小: " + file.getSize());
        System.out.println("文件类型: " + file.getContentType());
        System.out.println("标题: " + title);
        System.out.println("作者ID: " + authorId);
        System.out.println("作者名称: " + authorName);
        
        try {
            Long currentUserId = SecurityUtils.requireUserId();
            if (authorId != null && !authorId.equals(currentUserId)) {
                return Result.error(403, "作者信息与本账号不一致");
            }
            Long effectiveAuthorId = authorId != null ? authorId : currentUserId;

            // 存储文件
            String filePath = fileStorageService.storeFile(file);
            System.out.println("文件存储路径: " + filePath);
            
            // 创建文档记录
            Document document = new Document();
            document.setTitle(title);
            document.setDescription(description);
            document.setFileName(file.getOriginalFilename());
            document.setFileSize(file.getSize());
            document.setFileType(file.getContentType());
            document.setCategory(category != null ? category : "other");
            document.setFolderId(folderId);
            document.setAuthorId(effectiveAuthorId);
            document.setAuthorName(authorName != null ? authorName : "未知用户");
            
            Long documentId = documentService.uploadDocument(document, filePath);
            System.out.println("文档ID: " + documentId);
            
            Map<String, Object> data = new HashMap<>();
            data.put("id", documentId);
            data.put("fileName", file.getOriginalFilename());
            data.put("filePath", filePath);
            
            System.out.println("========== 上传成功 ==========");
            return Result.success(data);
        } catch (IOException e) {
            System.err.println("========== 上传失败 ==========");
            System.err.println("错误类型: " + e.getClass().getName());
            System.err.println("错误消息: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=============================");
            return Result.error(500, "文件上传失败: " + e.getMessage());
        }
    }

    /**
     * AI 智能分析上传文件（仅内存读取文本片段调用通义千问，不落盘）
     */
    @PostMapping(value = "/ai-analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<DocumentAiAnalyzeResult> aiAnalyze(@RequestParam("file") MultipartFile file) {
        try {
            SecurityUtils.requireUserId();
            if (file == null || file.isEmpty()) {
                return Result.error(400, "请选择文件");
            }
            String sample = DocumentTextSample.readSample(file, 12000);
            DocumentAiAnalyzeResult result = qwenDocumentAnalyzeService.analyze(
                    file.getOriginalFilename(),
                    file.getContentType(),
                    sample
            );
            return Result.success(result);
        } catch (IllegalStateException e) {
            return Result.error(503, e.getMessage());
        } catch (Exception e) {
            return Result.error(500, "AI 分析失败: " + e.getMessage());
        }
    }
    
    /**
     * 下载文档
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id,
                                             @RequestParam(value = "preview", required = false, defaultValue = "false") Boolean preview) {
        Long currentUserId = SecurityUtils.currentUserId().orElse(null);

        Document document = documentService.getById(id);
        if (document == null) {
            return ResponseEntity.notFound().build();
        }
        
        // 检查文档是否被删除
        if (document.getDeleted() != null && document.getDeleted() == 1) {
            return ResponseEntity.notFound().build();
        }
        
        // 权限控制：检查用户是否有权限下载此文档
        if (!canUserViewDocument(document, currentUserId)) {
            return ResponseEntity.status(403).build();
        }
        
        // 增加下载次数（仅在非预览模式下）
        if (!preview) {
            documentService.incrementDownloadCount(id);
        }
        
        // 获取文件
        String fullPath = fileStorageService.getFullPath(document.getFilePath());
        Resource resource = new FileSystemResource(fullPath);
        
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        
        // Content-Disposition：须使用 attachment / inline；filename 为空或非法 MIME 曾导致异常或浏览器误判为下载
        HttpHeaders headers = new HttpHeaders();
        String safeFileName = safeDownloadFilename(document.getFileName());
        ContentDisposition disposition = preview
                ? ContentDisposition.inline()
                    .filename(safeFileName, StandardCharsets.UTF_8)
                    .build()
                : ContentDisposition.attachment()
                    .filename(safeFileName, StandardCharsets.UTF_8)
                    .build();
        headers.setContentDisposition(disposition);

        if (preview) {
            headers.setContentType(resolvePreviewMediaType(document));
        } else {
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        }
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }
    
    /**
     * 获取文档列表
     */
    @GetMapping("/list")
    public Result<List<Document>> list(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "status", required = false) String status) {
        Long currentUserId = SecurityUtils.currentUserId().orElse(null);

        QueryWrapper<Document> queryWrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.like("title", keyword);
        }
        
        if (category != null && !category.isEmpty()) {
            queryWrapper.eq("category", category);
        }
        
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        // 未指定 status：综合浏览 = 已通过 或 本人文档
        if (status == null || status.isEmpty()) {
            if (currentUserId != null) {
                queryWrapper.and(wrapper -> wrapper
                    .eq("status", DocumentStatus.APPROVED.getCode())
                    .or()
                    .eq("author_id", currentUserId)
                );
            } else {
                queryWrapper.eq("status", DocumentStatus.APPROVED.getCode());
            }
        } else if (currentUserId != null && !SecurityUtils.isAdmin()) {
            if (DocumentStatus.DRAFT.getCode().equals(status)
                    || DocumentStatus.PENDING.getCode().equals(status)) {
                queryWrapper.eq("author_id", currentUserId);
            }
        }

        queryWrapper.orderByDesc("create_time");
        
        List<Document> documents = documentService.list(queryWrapper);
        return Result.success(documents);
    }
    
    /**
     * 分页查询文档
     */
    @GetMapping("/page")
    public Result<Page<Document>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "authorId", required = false) Long authorId) {
        try {
            Long currentUserId = SecurityUtils.currentUserId().orElse(null);
            System.out.println("========== 文档分页查询 ==========");
            System.out.println("currentUserId: " + currentUserId);
            System.out.println("current: " + current + ", size: " + size);
            System.out.println("keyword: " + keyword);
            System.out.println("category: " + category);
            System.out.println("status: " + status);
            System.out.println("authorId: " + authorId);

            Page<Document> page = new Page<>(current, size);
            QueryWrapper<Document> queryWrapper = new QueryWrapper<>();
            
            if (keyword != null && !keyword.isEmpty()) {
                queryWrapper.like("title", keyword);
            }
            
            if (category != null && !category.isEmpty()) {
                queryWrapper.eq("category", category);
            }
            
            if (status != null && !status.isEmpty()) {
                queryWrapper.eq("status", status);
            }
            
            if (authorId != null) {
                queryWrapper.eq("author_id", authorId);
            }
            
            // 与 /list 一致：未指定 status 时为「综合浏览」——仅已通过 + 当前用户自己的文档
            if (authorId == null && (status == null || status.isEmpty())) {
                if (currentUserId != null) {
                    queryWrapper.and(wrapper -> wrapper
                        .eq("status", DocumentStatus.APPROVED.getCode())
                        .or()
                        .eq("author_id", currentUserId)
                    );
                } else {
                    queryWrapper.eq("status", DocumentStatus.APPROVED.getCode());
                }
            } else if (authorId == null && status != null && !status.isEmpty()
                    && currentUserId != null && !SecurityUtils.isAdmin()) {
                // 显式按状态筛选时：普通用户查看待审核/草稿时只能看自己的，避免扫到他人文档
                if (DocumentStatus.DRAFT.getCode().equals(status)
                        || DocumentStatus.PENDING.getCode().equals(status)) {
                    queryWrapper.eq("author_id", currentUserId);
                }
            }
            // 管理员 + 显式 status（如 pending）：不再附加上述条件，可看到全部待审核文档

            queryWrapper.orderByDesc("create_time");
            
            System.out.println("执行查询...");
            Page<Document> result = documentService.page(page, queryWrapper);
            System.out.println("查询成功，返回 " + result.getTotal() + " 条记录");
            System.out.println("====================================");
            return Result.success(result);
        } catch (Exception e) {
            System.err.println("========== 文档分页查询失败 ==========");
            System.err.println("错误类型: " + e.getClass().getName());
            System.err.println("错误消息: " + e.getMessage());
            e.printStackTrace();
            System.err.println("====================================");
            return Result.error(500, "查询文档列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取文档详情
     */
    @GetMapping("/{id}")
    public Result<Document> getById(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.currentUserId().orElse(null);
        Document document = documentService.getById(id);
        if (document == null) {
            return Result.error(404, "文档不存在");
        }
        
        // 权限控制：检查用户是否有权限查看此文档
        if (!canUserViewDocument(document, currentUserId)) {
            return Result.error(403, "无权查看此文档");
        }
        
        // 增加浏览次数
        documentService.incrementViewCount(id);
        
        return Result.success(document);
    }
    
    /**
     * 更新文档信息
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody Document document) {
        Long currentUserId = SecurityUtils.requireUserId();
        // 验证权限：只有作者或有写权限的用户才能更新
        permissionValidator.validateDocumentPermission(document.getId(), currentUserId, "write");
        
        boolean result = documentService.updateById(document);
        return Result.success(result);
    }
    
    /**
     * 删除文档（仅文档作者或系统管理员；被授权 read/write/admin 的其他用户不可删除）
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.requireUserId();
        Document document = documentService.getById(id);
        if (document == null) {
            return Result.error(404, "文档不存在");
        }
        permissionValidator.validateDocumentAuthor(id, currentUserId);

        String relativePath = document.getFilePath();
        boolean result = documentService.removeById(id);
        fileStorageService.deleteFile(relativePath);
        return Result.success(result);
    }
    
    /**
     * 提交审核
     */
    @PostMapping("/{id}/submit")
    public Result<Boolean> submit(@PathVariable Long id,
                                   @RequestParam Long userId,
                                   @RequestParam String userName) {
        try {
            Long currentUserId = SecurityUtils.requireUserId();
            if (!currentUserId.equals(userId)) {
                return Result.error(403, "提交用户与本账号不一致");
            }
            // 验证权限：只有作者才能提交审核
            permissionValidator.validateDocumentAuthor(id, currentUserId);
            
            documentService.submitForAudit(id, userId, userName);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }
    
    /**
     * 审核通过
     */
    @PostMapping("/{id}/approve")
    public Result<Boolean> approve(@PathVariable Long id) {
        try {
            if (!SecurityUtils.isAdmin()) {
                return Result.error(403, "需要管理员权限");
            }
            Long uid = SecurityUtils.requireUserId();
            String auditorName = SecurityUtils.currentUser()
                    .map(JwtUserPrincipal::getUsername)
                    .filter(s -> s != null && !s.isBlank())
                    .orElse("管理员");
            documentService.approveDocument(id, uid, auditorName);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }
    
    /**
     * 审核拒绝
     */
    @PostMapping("/{id}/reject")
    public Result<Boolean> reject(@PathVariable Long id,
                                   @RequestParam String comment) {
        try {
            if (!SecurityUtils.isAdmin()) {
                return Result.error(403, "需要管理员权限");
            }
            Long uid = SecurityUtils.requireUserId();
            String auditorName = SecurityUtils.currentUser()
                    .map(JwtUserPrincipal::getUsername)
                    .filter(s -> s != null && !s.isBlank())
                    .orElse("管理员");
            documentService.rejectDocument(id, uid, auditorName, comment);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }
    
    private static String safeDownloadFilename(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "file";
        }
        return fileName.trim();
    }

    /**
     * 预览用的 Content-Type：非法 DB 中的 MIME 或缺失时按扩展名兜底，减少 iframe/img 被当成附件下载
     */
    private static MediaType resolvePreviewMediaType(Document document) {
        String ct = document.getFileType();
        if (ct != null && !ct.isBlank()) {
            try {
                return MediaType.parseMediaType(ct.trim());
            } catch (IllegalArgumentException ignored) {
                // 按文件名推断
            }
        }
        String name = document.getFileName();
        if (name != null) {
            String lower = name.toLowerCase();
            if (lower.endsWith(".pdf")) {
                return MediaType.APPLICATION_PDF;
            }
            if (lower.endsWith(".png")) {
                return MediaType.IMAGE_PNG;
            }
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
                return MediaType.IMAGE_JPEG;
            }
            if (lower.endsWith(".gif")) {
                return MediaType.IMAGE_GIF;
            }
            if (lower.endsWith(".webp")) {
                try {
                    return MediaType.parseMediaType("image/webp");
                } catch (IllegalArgumentException ignored) {
                    return MediaType.APPLICATION_OCTET_STREAM;
                }
            }
            if (lower.endsWith(".txt") || lower.endsWith(".md") || lower.endsWith(".log")) {
                return MediaType.TEXT_PLAIN;
            }
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }

    /**
     * 检查用户是否有权限查看文档
     * @param document 文档对象
     * @param currentUserId 当前用户ID
     * @return 是否有权限查看
     */
    private boolean canUserViewDocument(Document document, Long currentUserId) {
        // 管理员可查看全部文档（含待审核、草稿），用于在线审阅
        if (SecurityUtils.isAdmin()) {
            return true;
        }
        // 已通过的文档，所有人都可以看
        if (DocumentStatus.APPROVED.getCode().equals(document.getStatus())) {
            return true;
        }
        
        // 已归档的文档，所有人都可以看
        if (DocumentStatus.ARCHIVED.getCode().equals(document.getStatus())) {
            return true;
        }
        
        // 已拒绝的文档，所有人都可以看（用于反馈）
        if (DocumentStatus.REJECTED.getCode().equals(document.getStatus())) {
            return true;
        }
        
        // 草稿和待审核的文档，只有作者本人可以看
        if (currentUserId != null && currentUserId.equals(document.getAuthorId())) {
            return true;
        }
        
        // 其他情况无权查看
        return false;
    }
}
