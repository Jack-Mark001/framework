package com.example.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.Document;

/**
 * 文档服务接口
 */
public interface DocumentService extends IService<Document> {
    
    /**
     * 上传文档
     * @param document 文档信息
     * @param filePath 文件存储路径
     * @return 文档ID
     */
    Long uploadDocument(Document document, String filePath);
    
    /**
     * 提交审核
     * @param documentId 文档ID
     * @param userId 用户ID
     * @param userName 用户名
     */
    void submitForAudit(Long documentId, Long userId, String userName);
    
    /**
     * 审核通过
     * @param documentId 文档ID
     * @param auditorId 审核人ID
     * @param auditorName 审核人姓名
     */
    void approveDocument(Long documentId, Long auditorId, String auditorName);
    
    /**
     * 审核拒绝
     * @param documentId 文档ID
     * @param auditorId 审核人ID
     * @param auditorName 审核人姓名
     * @param comment 拒绝原因
     */
    void rejectDocument(Long documentId, Long auditorId, String auditorName, String comment);
    
    /**
     * 增加浏览量
     * @param documentId 文档ID
     */
    void incrementViewCount(Long documentId);
    
    /**
     * 增加下载量
     * @param documentId 文档ID
     */
    void incrementDownloadCount(Long documentId);
}
