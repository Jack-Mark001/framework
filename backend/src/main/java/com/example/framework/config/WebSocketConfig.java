package com.example.framework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import com.example.framework.websocket.CollaborationWebSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(collaborationWebSocketHandler(), "/ws/collaboration")
                .setAllowedOrigins("*");
    }
    
    @Bean
    public CollaborationWebSocketHandler collaborationWebSocketHandler() {
        return new CollaborationWebSocketHandler();
    }
}
