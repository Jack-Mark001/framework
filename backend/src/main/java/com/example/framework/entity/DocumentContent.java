package com.example.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文档内容实体类（用于在线编辑）
 */
@Data
@TableName("document_content")
public class DocumentContent implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 文档ID
     */
    private Long documentId;
    
    /**
     * 文档内容（HTML格式）
     */
    private String content;
    
    /**
     * 版本号
     */
    private Integer version;
    
    /**
     * 最后编辑者ID
     */
    private Long lastEditorId;
    
    /**
     * 最后编辑者姓名
     */
    private String lastEditorName;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
