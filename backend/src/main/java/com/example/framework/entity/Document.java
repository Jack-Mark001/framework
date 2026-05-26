package com.example.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文档实体类
 */
@Data
@TableName("document")
public class Document implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 文档标题
     */
    private String title;
    
    /**
     * 文档描述
     */
    private String description;
    
    /**
     * 文件原始名称
     */
    private String fileName;
    
    /**
     * 文件存储路径
     */
    private String filePath;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 文件类型（pdf, doc, image等）
     */
    private String fileType;
    
    /**
     * 文档分类（tech, product, meeting等）
     */
    private String category;
    
    /**
     * 文档状态（draft, pending, approved, rejected, archived）
     */
    private String status;
    
    /**
     * 作者ID（关联用户表）
     */
    private Long authorId;
    
    /**
     * 作者姓名
     */
    private String authorName;
    
    /**
     * 所属文件夹ID
     */
    private Long folderId;
    
    /**
     * 浏览量
     */
    private Integer viewCount;
    
    /**
     * 下载量
     */
    private Integer downloadCount;
    
    /**
     * 审核意见（拒绝原因等）
     */
    private String auditComment;
    
    /**
     * 审核人ID
     */
    private Long auditorId;
    
    /**
     * 审核时间
     */
    private LocalDateTime auditTime;
    
    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    private Integer deleted;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
