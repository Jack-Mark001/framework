package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.DocumentSummary;
import com.example.framework.mapper.DocumentSummaryMapper;
import com.example.framework.service.DocumentSummaryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 文档摘要Service实现类（AI模拟）
 */
@Service
public class DocumentSummaryServiceImpl extends ServiceImpl<DocumentSummaryMapper, DocumentSummary> implements DocumentSummaryService {
    
    @Override
    @Transactional
    public DocumentSummary generateSummary(Long documentId, String content) {
        // 检查是否已有摘要
        QueryWrapper<DocumentSummary> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("document_id", documentId);
        DocumentSummary existing = this.getOne(queryWrapper);
        
        if (existing != null) {
            // 更新现有摘要
            existing.setSummaryText(extractSummary(content));
            existing.setKeywords(extractKeywords(content));
            existing.setAlgorithmVersion("simple-v1.0");
            existing.setConfidenceScore(new BigDecimal("0.75"));
            existing.setGeneratedBy("ai-auto");
            existing.setUpdateTime(LocalDateTime.now());
            this.updateById(existing);
            return existing;
        }
        
        // 创建新摘要
        DocumentSummary summary = new DocumentSummary();
        summary.setDocumentId(documentId);
        summary.setSummaryText(extractSummary(content));
        summary.setKeywords(extractKeywords(content));
        summary.setAlgorithmVersion("simple-v1.0");
        summary.setConfidenceScore(new BigDecimal("0.75"));
        summary.setGeneratedBy("ai-auto");
        summary.setCreateTime(LocalDateTime.now());
        summary.setUpdateTime(LocalDateTime.now());
        
        this.save(summary);
        return summary;
    }
    
    @Override
    public DocumentSummary getDocumentSummary(Long documentId) {
        QueryWrapper<DocumentSummary> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("document_id", documentId);
        return this.getOne(queryWrapper);
    }
    
    @Override
    @Transactional
    public boolean setSummary(Long documentId, String summaryText, String keywords) {
        QueryWrapper<DocumentSummary> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("document_id", documentId);
        DocumentSummary existing = this.getOne(queryWrapper);
        
        if (existing != null) {
            existing.setSummaryText(summaryText);
            existing.setKeywords(keywords);
            existing.setGeneratedBy("manual");
            existing.setUpdateTime(LocalDateTime.now());
            return this.updateById(existing);
        } else {
            DocumentSummary summary = new DocumentSummary();
            summary.setDocumentId(documentId);
            summary.setSummaryText(summaryText);
            summary.setKeywords(keywords);
            summary.setGeneratedBy("manual");
            summary.setCreateTime(LocalDateTime.now());
            summary.setUpdateTime(LocalDateTime.now());
            return this.save(summary);
        }
    }
    
    /**
     * 简单提取摘要（取前200字符）
     * TODO: 集成真实AI API进行智能摘要生成
     */
    private String extractSummary(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        
        // 去除HTML标签
        String plainText = content.replaceAll("<[^>]+>", "");
        
        // 取前200字符
        if (plainText.length() > 200) {
            return plainText.substring(0, 200) + "...";
        }
        
        return plainText;
    }
    
    /**
     * 简单提取关键词
     * TODO: 使用TF-IDF或TextRank算法提取关键词
     */
    private String extractKeywords(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        
        // 简单按空格分割，取前5个词
        String[] words = content.split("\\s+");
        int count = Math.min(5, words.length);
        
        return String.join(",", Arrays.copyOfRange(words, 0, count));
    }
}
