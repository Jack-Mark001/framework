package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.Message;
import com.example.framework.mapper.MessageMapper;
import com.example.framework.service.MessageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 站内消息Service实现类
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {
    
    @Override
    public Long sendMessage(Long senderId, String senderName, Long receiverId,
                           String messageType, String title, String content,
                           Long relatedId, String relatedType, Integer priority) {
        Message message = new Message();
        message.setSenderId(senderId);
        message.setSenderName(senderName);
        message.setReceiverId(receiverId);
        message.setMessageType(messageType);
        message.setTitle(title);
        message.setContent(content);
        message.setRelatedId(relatedId);
        message.setRelatedType(relatedType);
        message.setIsRead(0);
        message.setPriority(priority != null ? priority : 0);
        message.setCreateTime(LocalDateTime.now());
        
        this.save(message);
        return message.getId();
    }
    
    @Override
    public Long sendSystemMessage(Long receiverId, String messageType,
                                 String title, String content,
                                 Long relatedId, String relatedType) {
        return sendMessage(null, "系统", receiverId, messageType, title, content,
                          relatedId, relatedType, 1);
    }
    
    @Override
    public Page<Message> getUserMessages(Long userId, Integer current, Integer size, Boolean isRead) {
        Page<Message> page = new Page<>(current, size);
        QueryWrapper<Message> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("receiver_id", userId);
        
        if (isRead != null) {
            queryWrapper.eq("is_read", isRead ? 1 : 0);
        }
        
        // 过滤过期消息
        queryWrapper.and(wrapper -> wrapper
            .isNull("expire_time")
            .or()
            .gt("expire_time", LocalDateTime.now())
        );
        
        queryWrapper.orderByDesc("priority", "create_time");
        
        return this.page(page, queryWrapper);
    }
    
    @Override
    public boolean markAsRead(Long messageId, Long userId) {
        Message message = this.getById(messageId);
        if (message == null || !message.getReceiverId().equals(userId)) {
            return false;
        }
        
        message.setIsRead(1);
        message.setReadTime(LocalDateTime.now());
        return this.updateById(message);
    }
    
    @Override
    public boolean markAllAsRead(Long userId) {
        // 使用UpdateWrapper批量更新，避免查询后再循环更新
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Message> updateWrapper = 
            new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        updateWrapper.eq("receiver_id", userId);
        updateWrapper.eq("is_read", 0);
        updateWrapper.set("is_read", 1);
        updateWrapper.set("read_time", LocalDateTime.now());
        
        return this.update(updateWrapper);
    }
    
    @Override
    public boolean deleteMessage(Long messageId, Long userId) {
        Message message = this.getById(messageId);
        if (message == null || !message.getReceiverId().equals(userId)) {
            return false;
        }
        
        return this.removeById(messageId);
    }
    
    @Override
    public Map<String, Object> getUnreadCount(Long userId) {
        Map<String, Object> result = new HashMap<>();
        
        // 使用一次查询同时获取总未读数和重要消息数
        QueryWrapper<Message> queryWrapper = new QueryWrapper<>();
        queryWrapper.select(
            "COUNT(*) as total_count",
            "SUM(CASE WHEN priority >= 1 THEN 1 ELSE 0 END) as important_count"
        );
        queryWrapper.eq("receiver_id", userId);
        queryWrapper.eq("is_read", 0);
        
        List<Map<String, Object>> resultList = this.listMaps(queryWrapper);
        if (resultList != null && !resultList.isEmpty()) {
            Map<String, Object> row = resultList.get(0);
            result.put("totalCount", row.get("total_count") != null ? ((Number) row.get("total_count")).longValue() : 0L);
            result.put("importantCount", row.get("important_count") != null ? ((Number) row.get("important_count")).longValue() : 0L);
        } else {
            result.put("totalCount", 0L);
            result.put("importantCount", 0L);
        }
        
        return result;
    }
}
