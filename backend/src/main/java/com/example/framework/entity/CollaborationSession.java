package com.example.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 协同编辑会话实体类
 */
@Data
@TableName("collaboration_session")
public class CollaborationSession implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 文档ID
     */
    private Long documentId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户姓名
     */
    private String userName;
    
    /**
     * 会话ID
     */
    private String sessionId;
    
    /**
     * 加入时间
     */
    private LocalDateTime joinTime;
    
    /**
     * 最后活跃时间
     */
    private LocalDateTime lastActiveTime;
}
