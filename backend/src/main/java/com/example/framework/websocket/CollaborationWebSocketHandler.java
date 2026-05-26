package com.example.framework.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 协同编辑WebSocket处理器
 */
@Component
public class CollaborationWebSocketHandler extends TextWebSocketHandler {
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    // 存储文档ID到会话列表的映射
    private static final Map<Long, ConcurrentHashMap<String, WebSocketSession>> documentSessions = new ConcurrentHashMap<>();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("WebSocket连接建立: " + session.getId());
    }
    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            JsonNode jsonNode = objectMapper.readTree(message.getPayload());
            String type = jsonNode.get("type").asText();
            Long documentId = jsonNode.get("documentId").asLong();
            
            switch (type) {
                case "join":
                    handleJoin(session, documentId);
                    break;
                case "leave":
                    handleLeave(session, documentId);
                    break;
                case "edit":
                    handleEdit(session, documentId, jsonNode);
                    break;
                case "cursor":
                    handleCursor(session, documentId, jsonNode);
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        // 清理所有文档中的该会话
        for (Map.Entry<Long, ConcurrentHashMap<String, WebSocketSession>> entry : documentSessions.entrySet()) {
            entry.getValue().remove(session.getId());
        }
        System.out.println("WebSocket连接关闭: " + session.getId());
    }
    
    /**
     * 处理加入文档编辑
     */
    private void handleJoin(WebSocketSession session, Long documentId) throws IOException {
        documentSessions.computeIfAbsent(documentId, k -> new ConcurrentHashMap<>());
        documentSessions.get(documentId).put(session.getId(), session);
        
        // 通知其他用户有新用户加入
        broadcastToDocument(documentId, createMessage("user_joined", documentId, 
                "用户 " + session.getId() + " 加入编辑"));
    }
    
    /**
     * 处理离开文档编辑
     */
    private void handleLeave(WebSocketSession session, Long documentId) throws IOException {
        if (documentSessions.containsKey(documentId)) {
            documentSessions.get(documentId).remove(session.getId());
            
            // 通知其他用户有用户离开
            broadcastToDocument(documentId, createMessage("user_left", documentId,
                    "用户 " + session.getId() + " 离开编辑"));
        }
    }
    
    /**
     * 处理编辑内容
     */
    private void handleEdit(WebSocketSession session, Long documentId, JsonNode jsonNode) throws IOException {
        String content = jsonNode.get("content").asText();
        String userId = jsonNode.get("userId").asText();
        
        // 广播编辑内容给其他用户
        broadcastToDocument(documentId, createMessage("edit_update", documentId, content, userId), session.getId());
    }
    
    /**
     * 处理光标位置
     */
    private void handleCursor(WebSocketSession session, Long documentId, JsonNode jsonNode) throws IOException {
        int position = jsonNode.get("position").asInt();
        String userId = jsonNode.get("userId").asText();
        
        // 广播光标位置给其他用户
        broadcastToDocument(documentId, createMessage("cursor_update", documentId, 
                null, userId, position));
    }
    
    /**
     * 向文档的所有参与者广播消息
     */
    private void broadcastToDocument(Long documentId, String message) throws IOException {
        broadcastToDocument(documentId, message, null);
    }
    
    /**
     * 向文档的所有参与者广播消息（排除指定会话）
     */
    private void broadcastToDocument(Long documentId, String message, String excludeSessionId) throws IOException {
        if (documentSessions.containsKey(documentId)) {
            for (Map.Entry<String, WebSocketSession> entry : documentSessions.get(documentId).entrySet()) {
                if (!entry.getKey().equals(excludeSessionId) && entry.getValue().isOpen()) {
                    entry.getValue().sendMessage(new TextMessage(message));
                }
            }
        }
    }
    
    /**
     * 创建消息
     */
    private String createMessage(String type, Long documentId, String content) throws IOException {
        return createMessage(type, documentId, content, null, null);
    }
    
    private String createMessage(String type, Long documentId, String content, String userId) throws IOException {
        return createMessage(type, documentId, content, userId, null);
    }
    
    private String createMessage(String type, Long documentId, String content, String userId, Integer position) throws IOException {
        Map<String, Object> message = new ConcurrentHashMap<>();
        message.put("type", type);
        message.put("documentId", documentId);
        if (content != null) message.put("content", content);
        if (userId != null) message.put("userId", userId);
        if (position != null) message.put("position", position);
        message.put("timestamp", System.currentTimeMillis());
        return objectMapper.writeValueAsString(message);
    }
}
