package com.qaq.first.ui.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qaq.first.data.Message
import com.qaq.first.data.UserDatabase
import com.qaq.first.repository.MessageRepository
import com.qaq.first.data.MessageStatus
import com.qaq.first.network.WebSocketManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val database = UserDatabase.getDatabase(application)
    private val repository = MessageRepository(database.messageDao())
    private val webSocketManager = WebSocketManager.getInstance(application)
    
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages
    
    private var currentUser: String = ""
    private var chatPartner: String = ""
    
    fun loadMessages(user1: String, user2: String) {
        currentUser = user1
        chatPartner = user2
        
        viewModelScope.launch {
            // 从本地数据库加载消息
            repository.getMessagesBetweenUsers(user1, user2).collect { localMessages ->
                _messages.value = localMessages
            }
        }
    }
    
    fun sendMessage(message: Message) {
        viewModelScope.launch {
            // 发送到WebSocket服务器
            webSocketManager.sendMessage(message)
            
            // 保存到本地数据库
            repository.upsertMessage(message)
            
            // 更新UI
            val currentMessages = _messages.value.toMutableList()
            currentMessages.add(0, message)
            _messages.value = currentMessages
        }
    }
    
    fun markMessageAsRead(messageId: Long) {
        viewModelScope.launch {
            // 更新本地数据库
            val messageToUpdate = repository.getMessageById(messageId)
            messageToUpdate?.let {
                val updatedMessage = it.copy(status = MessageStatus.READ)
                repository.updateMessage(updatedMessage)
                
                // 通过WebSocket发送已读回执
                webSocketManager.markAsRead(updatedMessage)
            }
        }
    }
    
    fun markMessagesAsDelivered() {
        viewModelScope.launch {
            // 更新本地数据库
            repository.markMessagesAsDelivered(chatPartner, currentUser)
            
            // 更新本地状态 - 只更新接收到的消息，不更新发送的消息
            val updatedMessages = _messages.value.map { message ->
                // 只有当消息是别人发给当前用户的，并且状态是SENT时，才更新为DELIVERED
                if (message.receiver == currentUser && message.sender == chatPartner && message.status == MessageStatus.SENT) {
                    message.copy(status = MessageStatus.DELIVERED)
                } else {
                    message
                }
            }
            _messages.value = updatedMessages
            
            // 通过WebSocket发送已送达回执
            _messages.value.filter { it.receiver == currentUser && it.sender == chatPartner && it.status == MessageStatus.SENT }
                .forEach { message ->
                    // 注意：对于WebSocket，我们在服务端处理消息状态，不需要客户端单独发送状态更新
                    // 这里保留逻辑以防万一
                }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
    }
}