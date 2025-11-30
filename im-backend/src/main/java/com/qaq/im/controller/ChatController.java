package com.qaq.im.controller;

import com.qaq.im.model.Message;
import com.qaq.im.service.MessageService;
import com.qaq.im.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/history")
    public ResponseEntity<?> getChatHistory(
            @RequestParam String currentUser,
            @RequestParam String chatPartner) {
        
        if (currentUser == null || currentUser.isEmpty() || 
            chatPartner == null || chatPartner.isEmpty()) {
            return ResponseEntity.badRequest().body("用户信息不能为空");
        }
        
        // 检查用户是否存在
        if (!userService.findByUsername(currentUser).isPresent() || 
            !userService.findByUsername(chatPartner).isPresent()) {
            return ResponseEntity.badRequest().body("用户不存在");
        }
        
        List<Message> messages = messageService.getMessagesBetweenUsers(currentUser, chatPartner);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("messages", messages);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/send")
    public ResponseEntity<?> sendChatMessage(@RequestBody Map<String, String> payload) {
        String sender = payload.get("sender");
        String receiver = payload.get("receiver");
        String content = payload.get("content");
        
        if (sender == null || receiver == null || content == null || 
            sender.isEmpty() || receiver.isEmpty() || content.isEmpty()) {
            return ResponseEntity.badRequest().body("发送者、接收者和内容不能为空");
        }
        
        // 检查用户是否存在
        if (!userService.findByUsername(sender).isPresent() || 
            !userService.findByUsername(receiver).isPresent()) {
            return ResponseEntity.badRequest().body("用户不存在");
        }
        
        Message message = messageService.sendMessage(sender, receiver, content);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        return ResponseEntity.ok(response);
    }
}