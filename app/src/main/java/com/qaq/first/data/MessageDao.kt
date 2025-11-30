package com.qaq.first.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE (sender = :user1 AND receiver = :user2) OR (sender = :user2 AND receiver = :user1) ORDER BY timestamp ASC")
    fun getMessagesBetweenUsers(user1: String, user2: String): Flow<List<Message>>
    
    @Query("SELECT * FROM messages WHERE id = :id")
    suspend fun getMessageById(id: Long): Message?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMessages(messages: List<Message>)

    @Update
    suspend fun updateMessage(message: Message)

    @Query("DELETE FROM messages")
    suspend fun deleteAllMessages()
    
    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteMessageById(id: Long)
    
    @Query("SELECT * FROM messages WHERE receiver = :username AND status = 'SENT'")
    fun getUnreadMessages(username: String): Flow<List<Message>>
    
    @Query("SELECT * FROM messages WHERE receiver = :username AND status = 'SENT'")
    suspend fun getUndeliveredMessages(username: String): List<Message>
    
    @Query("UPDATE messages SET status = 'DELIVERED' WHERE sender = :sender AND receiver = :receiver AND status = 'SENT'")
    suspend fun markMessagesAsDelivered(sender: String, receiver: String)
    
    @Query("UPDATE messages SET status = 'DELIVERED' WHERE id = :id")
    suspend fun markAsDelivered(id: Long)
    
    @Query("UPDATE messages SET status = 'READ' WHERE id = :id")
    suspend fun markAsRead(id: Long)
    
    // 添加用于联系人界面的新查询方法
    @Query("SELECT * FROM messages WHERE (sender = :currentUser AND receiver = :contactUser) OR (sender = :contactUser AND receiver = :currentUser) ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestMessage(currentUser: String, contactUser: String): Message?
    
    @Query("SELECT COUNT(*) FROM messages WHERE sender = :contactUser AND receiver = :currentUser AND status = 'SENT'")
    suspend fun getUnreadMessageCount(currentUser: String, contactUser: String): Int
}