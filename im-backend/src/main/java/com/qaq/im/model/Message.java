package com.qaq.im.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "messages")
public class Message {
    @Id
    private Long id;
    
    @Column(nullable = false)
    private String sender;
    
    @Column(nullable = false)
    private String receiver;
    
    @Column(nullable = false, length = 1000)
    private String content;
    
    private Long timestamp;
    
    @Enumerated(EnumType.STRING)
    private MessageType type;
    
    @Enumerated(EnumType.STRING)
    private MessageStatus status;
    
    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = System.currentTimeMillis();
        }
        if (type == null) {
            type = MessageType.TEXT;
        }
        if (status == null) {
            status = MessageStatus.SENT;
        }
    }
}