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
 * OCR文本文档实体类（图片/PDF文字识别）
 */
@Data
@TableName("ocr_text")
public class OcrText implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 文档ID
     */
    private Long documentId;
    
    /**
     * 页码
     */
    private Integer pageNumber;
    
    /**
     * 提取的文本内容
     */
    private String extractedText;
    
    /**
     * 识别置信度
     */
    private BigDecimal confidenceScore;
    
    /**
     * 语言
     */
    private String language;
    
    /**
     * 处理状态: pending-待处理, processing-处理中, completed-已完成, failed-失败
     */
    private String processingStatus;
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    /**
     * 处理耗时（毫秒）
     */
    private Integer processingTime;
    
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
