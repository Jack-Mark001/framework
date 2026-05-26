package com.example.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 文档摘要实体类（AI生成）
 */
@Data
@TableName("document_summary")
public class DocumentSummary implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 文档ID
     */
    private Long documentId;
    
    /**
     * 摘要内容
     */
    private String summaryText;
    
    /**
     * 关键词，逗号分隔
     */
    private String keywords;
    
    /**
     * 算法版本
     */
    private String algorithmVersion;
    
    /**
     * 置信度分数 0-1
     */
    private BigDecimal confidenceScore;
    
    /**
     * 生成方式: manual-手动, ai-auto-自动AI, ai-manual-手动触发AI
     */
    private String generatedBy;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
