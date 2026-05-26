package com.example.framework.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.Message;

import java.util.List;
import java.util.Map;

/**
 * 站内消息Service接口
 */
public interface MessageService extends IService<Message> {
    
    /**
     * 发送消息
     */
    Long sendMessage(Long senderId, String senderName, Long receiverId,
                    String messageType, String title, String content,
                    Long relatedId, String relatedType, Integer priority);
    
    /**
     * 发送系统消息
     */
    Long sendSystemMessage(Long receiverId, String messageType,
                          String title, String content,
                          Long relatedId, String relatedType);
    
    /**
     * 获取用户消息列表
     */
    Page<Message> getUserMessages(Long userId, Integer current, Integer size, Boolean isRead);
    
    /**
     * 标记消息为已读
     */
    boolean markAsRead(Long messageId, Long userId);
    
    /**
     * 批量标记已读
     */
    boolean markAllAsRead(Long userId);
    
    /**
     * 删除消息
     */
    boolean deleteMessage(Long messageId, Long userId);
    
    /**
     * 获取未读消息数量
     */
    Map<String, Object> getUnreadCount(Long userId);
}
