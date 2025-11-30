package com.qaq.im.controller;

import com.qaq.im.model.Message;
import com.qaq.im.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {
    
    @Autowired
    private MessageService messageService;
    
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendMessage(@RequestBody Map<String, String> payload) {
        String sender = payload.get("sender");
        String receiver = payload.get("receiver");
        String content = payload.get("content");
        
        if (sender == null || receiver == null || content == null || 
            sender.isEmpty() || receiver.isEmpty() || content.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "发送者、接收者和内容不能为空");
            return ResponseEntity.badRequest().body(response);
        }
        
        Message message = messageService.sendMessage(sender, receiver, content);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/between")
    public ResponseEntity<Map<String, Object>> getMessagesBetweenUsers(
            @RequestParam String user1, 
            @RequestParam String user2) {
        List<Message> messages = messageService.getMessagesBetweenUsers(user1, user2);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("messages", messages);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/undelivered/{username}")
    public ResponseEntity<Map<String, Object>> getUndeliveredMessages(@PathVariable String username) {
        List<Message> messages = messageService.getUndeliveredMessages(username);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("messages", messages);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/delivered")
    public ResponseEntity<Map<String, Object>> markAsDelivered(@PathVariable Long id) {
        return messageService.markAsDelivered(id)
            .map(message -> {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", message);
                return ResponseEntity.ok(response);
            })
            .orElseGet(() -> {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "消息不存在");
                return ResponseEntity.notFound().build();
            });
    }
    
    @PutMapping("/{id}/read")
    public ResponseEntity<Map<String, Object>> markAsRead(@PathVariable Long id) {
        return messageService.markAsRead(id)
            .map(message -> {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", message);
                return ResponseEntity.ok(response);
            })
            .orElseGet(() -> {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "消息不存在");
                return ResponseEntity.notFound().build();
            });
    }
    
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllMessages() {
        List<Message> messages = messageService.findAllMessages();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("messages", messages);
        return ResponseEntity.ok(response);
    }
}