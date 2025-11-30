package com.qaq.im.repository;

import com.qaq.im.model.Message;
import com.qaq.im.model.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    @Query("SELECT m FROM Message m WHERE ((m.sender = :user1 AND m.receiver = :user2) OR (m.sender = :user2 AND m.receiver = :user1)) ORDER BY m.timestamp ASC")
    List<Message> findBySenderAndReceiverOrSenderAndReceiverOrderByTimestampAsc(
        @Param("user1") String user1, 
        @Param("user2") String user2);
    
    List<Message> findByReceiverAndStatusOrderByTimestampAsc(String receiver, MessageStatus status);
}