package com.example.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.DocumentSummary;

/**
 * 文档摘要Service接口
 */
public interface DocumentSummaryService extends IService<DocumentSummary> {
    
    /**
     * 生成文档摘要（AI模拟）
     */
    DocumentSummary generateSummary(Long documentId, String content);
    
    /**
     * 获取文档摘要
     */
    DocumentSummary getDocumentSummary(Long documentId);
    
    /**
     * 手动设置摘要
     */
    boolean setSummary(Long documentId, String summaryText, String keywords);
}
