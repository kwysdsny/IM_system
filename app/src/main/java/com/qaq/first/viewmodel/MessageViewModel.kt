package com.qaq.first.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qaq.first.data.Message
import com.qaq.first.data.UserDatabase
import com.qaq.first.repository.MessageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MessageViewModel(private val context: Context) : ViewModel() {
    private val repository = MessageRepository(UserDatabase.getDatabase(context).messageDao())

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun sendMessage(sender: String, receiver: String, content: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val result = repository.sendMessage(sender, receiver, content)
                if (result.isSuccess) {
                    // 添加新发送的消息到消息列表
                    val newMessage = result.getOrNull()
                    if (newMessage != null) {
                        // 通知ChatViewModel更新临时消息为真实消息
                        // 检查是否已经存在相同ID的消息，避免重复
                        if (_messages.value.none { it.id == newMessage.id }) {
                            _messages.value = _messages.value + newMessage
                        } else {
                            // 如果已经存在，则更新该消息
                            _messages.value = _messages.value.map { 
                                if (it.id == newMessage.id) newMessage else it 
                            }
                        }
                    }
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message ?: "发送消息失败"
                }
            } catch (e: Exception) {
                _errorMessage.value = "网络错误: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMessagesBetweenUsers(user1: String, user2: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                // 注意：getMessagesBetweenUsers 返回的是 Flow 类型，不能像 Result 一样处理
                // 这里我们不需要处理它，因为 ChatViewModel 会处理 Flow
                // 我们只处理从服务器获取的新消息
                
                // 这个方法主要用于触发从服务器获取消息的操作
                // 实际的消息更新由 ChatViewModel 处理
            } catch (e: Exception) {
                _errorMessage.value = "网络错误: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadUndeliveredMessages(username: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val result = repository.getUndeliveredMessages(username)
                if (result.isSuccess) {
                    val undeliveredMessages = result.getOrNull() ?: emptyList()
                    // 将未送达消息添加到消息列表中
                    _messages.value = _messages.value + undeliveredMessages
                    
                    // 更新本地数据库
                    updateLocalDatabase(undeliveredMessages)
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message ?: "加载未送达消息失败"
                }
            } catch (e: Exception) {
                _errorMessage.value = "网络错误: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun markAsDelivered(id: Long) {
        viewModelScope.launch {
            try {
                val result = repository.markAsDelivered(id)
                if (result.isSuccess) {
                    // 更新本地消息状态
                    val updatedMessage = result.getOrNull()
                    if (updatedMessage != null) {
                        _messages.value = _messages.value.map { message ->
                            if (message.id == id) {
                                updatedMessage
                            } else {
                                message
                            }
                        }
                        
                        // 更新本地数据库
                        repository.updateMessage(updatedMessage)
                    }
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message ?: "标记消息为已送达失败"
                }
            } catch (e: Exception) {
                _errorMessage.value = "网络错误: ${e.message}"
            }
        }
    }

    fun markAsRead(id: Long) {
        viewModelScope.launch {
            try {
                val result = repository.markAsRead(id)
                if (result.isSuccess) {
                    // 更新本地消息状态
                    val updatedMessage = result.getOrNull()
                    if (updatedMessage != null) {
                        _messages.value = _messages.value.map { message ->
                            if (message.id == id) {
                                updatedMessage
                            } else {
                                message
                            }
                        }
                        
                        // 更新本地数据库
                        repository.updateMessage(updatedMessage)
                    }
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message ?: "标记消息为已读失败"
                }
            } catch (e: Exception) {
                _errorMessage.value = "网络错误: ${e.message}"
            }
        }
    }
    
    private suspend fun updateLocalDatabase(messages: List<Message>) {
        for (message in messages) {
            repository.upsertMessage(message)
        }
    }
}