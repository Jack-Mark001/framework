package com.example.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.OcrText;

/**
 * OCR文本Service接口
 */
public interface OcrTextService extends IService<OcrText> {
    
    /**
     * 从图片提取文本（需要集成真实OCR服务）
     */
    String extractTextFromImage(Long documentId, byte[] imageData);
    
    /**
     * 获取文档的OCR文本
     */
    String getDocumentOcrText(Long documentId);
    
    /**
     * 更新OCR处理状态
     */
    boolean updateOcrStatus(Long ocrId, String status, String errorMessage);
}
