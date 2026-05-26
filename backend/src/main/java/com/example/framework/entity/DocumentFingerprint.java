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
 * 文档指纹实体类（用于重复检测）
 */
@Data
@TableName("document_fingerprint")
public class DocumentFingerprint implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 文档ID
     */
    private Long documentId;
    
    /**
     * 文件哈希值（MD5/SHA256）
     */
    private String fileHash;
    
    /**
     * 内容哈希值（文本提取后）
     */
    private String contentHash;
    
    /**
     * 文件大小
     */
    private Long fileSize;
    
    /**
     * 相似度阈值
     */
    private BigDecimal similarityThreshold;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
