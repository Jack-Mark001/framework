package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.CollaborationSession;
import com.example.framework.mapper.CollaborationSessionMapper;
import com.example.framework.service.CollaborationSessionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CollaborationSessionServiceImpl extends ServiceImpl<CollaborationSessionMapper, CollaborationSession> implements CollaborationSessionService {
    
    @Override
    public CollaborationSession joinSession(Long documentId, Long userId, String userName, String sessionId) {
        CollaborationSession session = new CollaborationSession();
        session.setDocumentId(documentId);
        session.setUserId(userId);
        session.setUserName(userName);
        session.setSessionId(sessionId);
        session.setJoinTime(LocalDateTime.now());
        session.setLastActiveTime(LocalDateTime.now());
        save(session);
        return session;
    }
    
    @Override
    public void leaveSession(String sessionId) {
        QueryWrapper<CollaborationSession> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("session_id", sessionId);
        remove(queryWrapper);
    }
    
    @Override
    public List<CollaborationSession> getActiveEditors(Long documentId) {
        QueryWrapper<CollaborationSession> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("document_id", documentId);
        // 只返回5分钟内活跃的用户
        queryWrapper.ge("last_active_time", LocalDateTime.now().minusMinutes(5));
        return list(queryWrapper);
    }
    
    @Override
    public void updateActiveTime(String sessionId) {
        QueryWrapper<CollaborationSession> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("session_id", sessionId);
        CollaborationSession session = getOne(queryWrapper);
        if (session != null) {
            session.setLastActiveTime(LocalDateTime.now());
            updateById(session);
        }
    }
    
    @Override
    public void cleanExpiredSessions() {
        QueryWrapper<CollaborationSession> queryWrapper = new QueryWrapper<>();
        // 清理10分钟未活跃的会话
        queryWrapper.lt("last_active_time", LocalDateTime.now().minusMinutes(10));
        remove(queryWrapper);
    }
}
