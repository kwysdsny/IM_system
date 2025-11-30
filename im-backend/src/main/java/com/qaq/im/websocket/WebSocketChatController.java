package com.qaq.im.websocket;

import com.qaq.im.model.Message;
import com.qaq.im.model.MessageStatus;
import com.qaq.im.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class WebSocketChatController {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private UserStatusService userStatusService;
    
    @MessageMapping("/chat")
    public void processMessage(@Payload Message message) {
        // 保存消息到数据库
        Message savedMessage = messageService.sendMessage(
            message.getSender(), 
            message.getReceiver(), 
            message.getContent()
        );
        
        // 推送给接收者
        messagingTemplate.convertAndSendToUser(
            message.getReceiver(), 
            "/queue/messages", 
            savedMessage
        );
        
        // 如果接收者在线，更新消息状态为DELIVERED
        if (userStatusService.isUserOnline(message.getReceiver())) {
            messageService.markAsDelivered(savedMessage.getId());
        }
    }
    
    @MessageMapping("/markAsRead")
    public void markAsRead(@Payload Message message) {
        // 更新消息状态为已读
        messageService.markAsRead(message.getId());
        
        // 通知发送者消息已被阅读
        messagingTemplate.convertAndSendToUser(
            message.getSender(),
            "/queue/readReceipt",
            message
        );
    }
}