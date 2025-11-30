package com.qaq.im.websocket;

import com.qaq.im.model.Message;
import com.qaq.im.model.MessageStatus;
import com.qaq.im.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class WebSocketMessageController {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private UserStatusService userStatusService;
    
    @MessageMapping("/sendMessage")
    public void sendMessage(@Payload Message chatMessage, Principal principal) {
        // 设置消息发送者为当前认证用户
        chatMessage.setSender(principal.getName());
        chatMessage.setTimestamp(System.currentTimeMillis());
        chatMessage.setStatus(MessageStatus.SENT);
        
        // 保存消息到数据库
        Message savedMessage = messageService.sendMessage(
            chatMessage.getSender(),
            chatMessage.getReceiver(),
            chatMessage.getContent()
        );
        
        // 向发送者和接收者双方发送消息
        messagingTemplate.convertAndSendToUser(
            chatMessage.getSender(), 
            "/queue/messages", 
            savedMessage
        );
        
        messagingTemplate.convertAndSendToUser(
            chatMessage.getReceiver(), 
            "/queue/messages", 
            savedMessage
        );
        
        // 如果接收者在线，更新消息状态为DELIVERED
        if (userStatusService.isUserOnline(chatMessage.getReceiver())) {
            messageService.markAsDelivered(savedMessage.getId());
        }
    }
}