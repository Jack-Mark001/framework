package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.DocumentFingerprint;
import com.example.framework.mapper.DocumentFingerprintMapper;
import com.example.framework.service.DocumentFingerprintService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 文档指纹Service实现类（重复检测）
 */
@Service
public class DocumentFingerprintServiceImpl extends ServiceImpl<DocumentFingerprintMapper, DocumentFingerprint> implements DocumentFingerprintService {
    
    @Override
    @Transactional
    public DocumentFingerprint calculateFingerprint(Long documentId, byte[] fileData, Long fileSize) {
        DocumentFingerprint fingerprint = new DocumentFingerprint();
        fingerprint.setDocumentId(documentId);
        fingerprint.setFileSize(fileSize);
        
        // 计算文件MD5哈希
        String fileHash = DigestUtils.md5DigestAsHex(fileData);
        fingerprint.setFileHash(fileHash);
        
        // 对于文本文件，计算内容哈希
        String contentHash = null;
        try {
            String content = new String(fileData, StandardCharsets.UTF_8);
            // 去除空白字符后计算哈希
            String normalizedContent = content.replaceAll("\\s+", "");
            contentHash = DigestUtils.md5DigestAsHex(normalizedContent.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            // 非文本文件，跳过内容哈希
        }
        fingerprint.setContentHash(contentHash);
        
        fingerprint.setSimilarityThreshold(new BigDecimal("0.85"));
        fingerprint.setCreateTime(LocalDateTime.now());
        
        this.save(fingerprint);
        return fingerprint;
    }
    
    @Override
    public Map<String, Object> checkDuplicate(Long documentId, String fileHash, Long fileSize) {
        Map<String, Object> result = new HashMap<>();
        
        // 查找相同文件哈希的文档
        QueryWrapper<DocumentFingerprint> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("file_hash", fileHash);
        queryWrapper.ne("document_id", documentId);
        
        List<DocumentFingerprint> exactDuplicates = this.list(queryWrapper);
        
        // 查找相似大小的文档（±10%）
        long minSize = fileSize * 9 / 10;
        long maxSize = fileSize * 11 / 10;
        
        QueryWrapper<DocumentFingerprint> sizeQuery = new QueryWrapper<>();
        sizeQuery.between("file_size", minSize, maxSize);
        sizeQuery.ne("document_id", documentId);
        
        List<DocumentFingerprint> similarSizeDocs = this.list(sizeQuery);
        
        result.put("isDuplicate", !exactDuplicates.isEmpty());
        result.put("exactDuplicateCount", exactDuplicates.size());
        result.put("similarSizeCount", similarSizeDocs.size());
        result.put("exactDuplicates", exactDuplicates);
        result.put("similarDocuments", similarSizeDocs);
        
        return result;
    }
    
    @Override
    public List<Map<String, Object>> findSimilarDocuments(String contentHash, Double threshold) {
        if (contentHash == null) {
            return Collections.emptyList();
        }
        
        // 查找所有内容哈希不为空的文档
        QueryWrapper<DocumentFingerprint> queryWrapper = new QueryWrapper<>();
        queryWrapper.isNotNull("content_hash");
        
        List<DocumentFingerprint> allFingerprints = this.list(queryWrapper);
        
        // 计算相似度并过滤
        List<Map<String, Object>> similarDocs = allFingerprints.stream()
            .map(fp -> {
                double similarity = calculateSimilarity(contentHash, fp.getContentHash());
                if (similarity >= threshold) {
                    Map<String, Object> doc = new HashMap<>();
                    doc.put("documentId", fp.getDocumentId());
                    doc.put("similarity", similarity);
                    doc.put("fileSize", fp.getFileSize());
                    return doc;
                }
                return null;
            })
            .filter(Objects::nonNull)
            .sorted((a, b) -> Double.compare((double)b.get("similarity"), (double)a.get("similarity")))
            .collect(Collectors.toList());
        
        return similarDocs;
    }
    
    /**
     * 计算两个哈希值的相似度（简化版）
     * TODO: 使用更复杂的相似度算法（如SimHash、MinHash等）
     */
    private double calculateSimilarity(String hash1, String hash2) {
        if (hash1 == null || hash2 == null) {
            return 0.0;
        }
        
        if (hash1.equals(hash2)) {
            return 1.0;
        }
        
        // 简单的字符串相似度计算
        int maxLen = Math.max(hash1.length(), hash2.length());
        if (maxLen == 0) {
            return 1.0;
        }
        
        int distance = levenshteinDistance(hash1, hash2);
        return 1.0 - (double) distance / maxLen;
    }
    
    /**
     * 计算编辑距离
     */
    private int levenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];
        
        for (int i = 0; i <= s1.length(); i++) {
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                        dp[i - 1][j - 1] + (s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1)
                    );
                }
            }
        }
        
        return dp[s1.length()][s2.length()];
    }
}
