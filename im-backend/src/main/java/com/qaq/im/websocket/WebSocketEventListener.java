package com.qaq.im.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import org.springframework.web.socket.messaging.SessionUnsubscribeEvent;
import java.security.Principal;

@Component
public class WebSocketEventListener {
    
    private static final Logger logger = LoggerFactory.getLogger(WebSocketEventListener.class);
    
    private final UserStatusService userStatusService;
    
    public WebSocketEventListener(UserStatusService userStatusService) {
        this.userStatusService = userStatusService;
    }
    
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        logger.info("WebSocket连接已建立");
    }
    
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        Principal principal = event.getUser();
        if (principal != null) {
            String username = principal.getName();
            userStatusService.removeUser(username);
            logger.info("用户 {} 断开WebSocket连接", username);
        }
    }
    
    @EventListener
    public void handleSessionSubscribeEvent(SessionSubscribeEvent event) {
        Principal principal = event.getUser();
        if (principal != null) {
            String username = principal.getName();
            userStatusService.addUser(username);
            logger.info("用户 {} 订阅主题", username);
        }
    }
    
    @EventListener
    public void handleSessionUnsubscribeEvent(SessionUnsubscribeEvent event) {
        Principal principal = event.getUser();
        if (principal != null) {
            String username = principal.getName();
            userStatusService.removeUser(username);
            logger.info("用户 {} 取消订阅主题", username);
        }
    }
}