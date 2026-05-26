package com.example.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 站内消息实体类
 */
@Data
@TableName("message")
public class Message implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 发送者ID，NULL表示系统消息
     */
    private Long senderId;
    
    /**
     * 发送者名称
     */
    private String senderName;
    
    /**
     * 接收者ID
     */
    private Long receiverId;
    
    /**
     * 消息类型: AUDIT_RESULT-审核结果, COLLAB_INVITE-协作邀请, COMMENT_NOTIFY-评论提醒, SYSTEM-系统通知
     */
    private String messageType;
    
    /**
     * 消息标题
     */
    private String title;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 关联对象ID（文档ID、评论ID等）
     */
    private Long relatedId;
    
    /**
     * 关联对象类型: DOCUMENT/COMMENT/COLLAB等
     */
    private String relatedType;
    
    /**
     * 是否已读: 0-未读, 1-已读
     */
    private Integer isRead;
    
    /**
     * 阅读时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime readTime;
    
    /**
     * 优先级: 0-普通, 1-重要, 2-紧急
     */
    private Integer priority;
    
    /**
     * 过期时间，NULL表示不过期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
