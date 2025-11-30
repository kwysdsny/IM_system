package com.qaq.first.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class MessageRepository(context: Context) {
    private val messageDao = UserDatabase.getDatabase(context).messageDao()

    fun getMessagesBetweenUsers(user1: String, user2: String): Flow<List<Message>> {
        return messageDao.getMessagesBetweenUsers(user1, user2)
    }

    suspend fun insertMessage(message: Message) {
        messageDao.insertMessage(message)
    }

    suspend fun updateMessage(message: Message) {
        messageDao.updateMessage(message)
    }

    fun getUnreadMessages(username: String): Flow<List<Message>> {
        return messageDao.getUnreadMessages(username)
    }

    suspend fun getUndeliveredMessages(username: String): List<Message> {
        return messageDao.getUndeliveredMessages(username)
    }

    suspend fun markAsDelivered(messageId: Long) {
        messageDao.markAsRead(messageId)
    }

    suspend fun markAsRead(messageId: Long) {
        messageDao.markAsRead(messageId)
    }

    suspend fun markMessagesAsDelivered(sender: String, receiver: String) {
        messageDao.markMessagesAsDelivered(sender, receiver)
    }
    
    suspend fun insertAllMessages(messages: List<Message>) {
        messageDao.insertAllMessages(messages)
    }
    
    suspend fun deleteAllMessages() {
        messageDao.deleteAllMessages()
    }
    
    suspend fun upsertMessage(message: Message) {
        val existingMessage = messageDao.getMessageById(message.id)
        if (existingMessage != null) {
            messageDao.updateMessage(message)
        } else {
            messageDao.insertMessage(message)
        }
    }
}