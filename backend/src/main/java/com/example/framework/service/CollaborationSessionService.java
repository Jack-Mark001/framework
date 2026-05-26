package com.example.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.CollaborationSession;

import java.util.List;

public interface CollaborationSessionService extends IService<CollaborationSession> {
    
    /**
     * 加入协同编辑会话
     */
    CollaborationSession joinSession(Long documentId, Long userId, String userName, String sessionId);
    
    /**
     * 离开协同编辑会话
     */
    void leaveSession(String sessionId);
    
    /**
     * 获取文档的活跃编辑者列表
     */
    List<CollaborationSession> getActiveEditors(Long documentId);
    
    /**
     * 更新用户活跃时间
     */
    void updateActiveTime(String sessionId);
    
    /**
     * 清理过期会话
     */
    void cleanExpiredSessions();
}
