package com.example.framework.controller;

import com.example.framework.common.Result;
import com.example.framework.entity.CollaborationSession;
import com.example.framework.security.SecurityUtils;
import com.example.framework.service.CollaborationSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 协同编辑控制器
 */
@RestController
@RequestMapping("/api/collaboration")
public class CollaborationController {
    
    @Autowired
    private CollaborationSessionService collaborationSessionService;
    
    /**
     * 加入协同编辑会话
     */
    @PostMapping("/join")
    public Result<CollaborationSession> join(@RequestBody JoinRequest request) {
        Long uid = SecurityUtils.requireUserId();
        if (request.getUserId() == null || !request.getUserId().equals(uid)) {
            return Result.error(403, "协同会话用户与本账号不一致");
        }
        CollaborationSession session = collaborationSessionService.joinSession(
                request.getDocumentId(),
                request.getUserId(),
                request.getUserName(),
                request.getSessionId()
        );
        return Result.success(session);
    }
    
    /**
     * 离开协同编辑会话
     */
    @PostMapping("/leave")
    public Result<Boolean> leave(@RequestParam String sessionId) {
        collaborationSessionService.leaveSession(sessionId);
        return Result.success(true);
    }
    
    /**
     * 获取活跃编辑者列表
     */
    @GetMapping("/editors/{documentId}")
    public Result<List<CollaborationSession>> getEditors(@PathVariable Long documentId) {
        List<CollaborationSession> editors = collaborationSessionService.getActiveEditors(documentId);
        return Result.success(editors);
    }
    
    /**
     * 更新活跃时间
     */
    @PostMapping("/heartbeat")
    public Result<Boolean> heartbeat(@RequestParam String sessionId) {
        collaborationSessionService.updateActiveTime(sessionId);
        return Result.success(true);
    }
    
    static class JoinRequest {
        private Long documentId;
        private Long userId;
        private String userName;
        private String sessionId;
        
        public Long getDocumentId() { return documentId; }
        public void setDocumentId(Long documentId) { this.documentId = documentId; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    }
}
