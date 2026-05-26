package com.example.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.DocumentFingerprint;

import java.util.List;
import java.util.Map;

/**
 * 文档指纹Service接口（重复检测）
 */
public interface DocumentFingerprintService extends IService<DocumentFingerprint> {
    
    /**
     * 计算文件指纹
     */
    DocumentFingerprint calculateFingerprint(Long documentId, byte[] fileData, Long fileSize);
    
    /**
     * 检测重复文档
     */
    Map<String, Object> checkDuplicate(Long documentId, String fileHash, Long fileSize);
    
    /**
     * 查找相似文档
     */
    List<Map<String, Object>> findSimilarDocuments(String contentHash, Double threshold);
}
