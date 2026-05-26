package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.OcrText;
import com.example.framework.mapper.OcrTextMapper;
import com.example.framework.service.OcrTextService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * OCR文本Service实现类（模拟实现）
 */
@Service
public class OcrTextServiceImpl extends ServiceImpl<OcrTextMapper, OcrText> implements OcrTextService {
    
    @Override
    public String extractTextFromImage(Long documentId, byte[] imageData) {
        // TODO: 集成真实OCR服务（如Tesseract、百度OCR等）
        // 这里返回模拟数据
        
        OcrText ocrText = new OcrText();
        ocrText.setDocumentId(documentId);
        ocrText.setPageNumber(1);
        ocrText.setExtractedText("这是模拟的OCR识别文本内容。在实际应用中，这里应该调用真实的OCR服务来提取图片中的文字。");
        ocrText.setConfidenceScore(new BigDecimal("0.92"));
        ocrText.setLanguage("zh-CN");
        ocrText.setProcessingStatus("completed");
        ocrText.setProcessingTime(1500);
        ocrText.setCreateTime(LocalDateTime.now());
        ocrText.setUpdateTime(LocalDateTime.now());
        
        this.save(ocrText);
        
        return ocrText.getExtractedText();
    }
    
    @Override
    public String getDocumentOcrText(Long documentId) {
        QueryWrapper<OcrText> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("document_id", documentId);
        queryWrapper.orderByAsc("page_number");
        
        java.util.List<OcrText> ocrTexts = this.list(queryWrapper);
        
        if (ocrTexts.isEmpty()) {
            return null;
        }
        
        // 合并所有页面的文本
        StringBuilder sb = new StringBuilder();
        for (OcrText ocrText : ocrTexts) {
            if ("completed".equals(ocrText.getProcessingStatus())) {
                sb.append(ocrText.getExtractedText());
                sb.append("\n");
            }
        }
        
        return sb.toString();
    }
    
    @Override
    public boolean updateOcrStatus(Long ocrId, String status, String errorMessage) {
        OcrText ocrText = this.getById(ocrId);
        if (ocrText == null) {
            return false;
        }
        
        ocrText.setProcessingStatus(status);
        ocrText.setErrorMessage(errorMessage);
        ocrText.setUpdateTime(LocalDateTime.now());
        
        if ("completed".equals(status)) {
            ocrText.setProcessingTime(1500); // 模拟处理时间
        }
        
        return this.updateById(ocrText);
    }
}
