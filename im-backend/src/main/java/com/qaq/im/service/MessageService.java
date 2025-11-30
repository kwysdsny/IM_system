package com.qaq.im.service;

import com.qaq.im.model.Message;
import com.qaq.im.model.MessageStatus;
import com.qaq.im.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MessageService {
    
    @Autowired
    private MessageRepository messageRepository;
    
    public Message sendMessage(String sender, String receiver, String content) {
        Message message = new Message();
        message.setId(System.currentTimeMillis());
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(content);
        message.setTimestamp(System.currentTimeMillis());
        return messageRepository.save(message);
    }
    
    public List<Message> getMessagesBetweenUsers(String user1, String user2) {
        return messageRepository.findBySenderAndReceiverOrSenderAndReceiverOrderByTimestampAsc(
            user1, user2);
    }
    
    public List<Message> getUndeliveredMessages(String username) {
        return messageRepository.findByReceiverAndStatusOrderByTimestampAsc(username, MessageStatus.SENT);
    }
    
    public Optional<Message> markAsDelivered(Long id) {
        Optional<Message> messageOptional = messageRepository.findById(id);
        if (messageOptional.isPresent()) {
            Message message = messageOptional.get();
            message.setStatus(MessageStatus.DELIVERED);
            return Optional.of(messageRepository.save(message));
        }
        return Optional.empty();
    }
    
    public Optional<Message> markAsRead(Long id) {
        Optional<Message> messageOptional = messageRepository.findById(id);
        if (messageOptional.isPresent()) {
            Message message = messageOptional.get();
            message.setStatus(MessageStatus.READ);
            return Optional.of(messageRepository.save(message));
        }
        return Optional.empty();
    }
    
    public List<Message> findAllMessages() {
        return messageRepository.findAll();
    }
}