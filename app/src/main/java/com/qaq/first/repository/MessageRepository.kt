package com.qaq.first.repository

import android.util.Log
import com.qaq.first.data.Message
import com.qaq.first.data.MessageDao
import com.qaq.first.data.MessageStatus
import com.qaq.first.network.ApiResponse
import com.qaq.first.network.RetrofitClient
import kotlinx.coroutines.flow.Flow

class MessageRepository(private val messageDao: MessageDao) {
    private val apiService = RetrofitClient.apiService

    fun getMessagesBetweenUsers(user1: String, user2: String): Flow<List<Message>> {
        return messageDao.getMessagesBetweenUsers(user1, user2)
    }

    suspend fun sendMessage(sender: String, receiver: String, content: String): Result<Message> {
        return try {
            val request = com.qaq.first.network.MessageRequest(sender, receiver, content)
            val response = apiService.sendMessage(request)
            
            if (response.isSuccessful && response.body()?.success == true) {
                val message = response.body()?.message
                if (message != null) {
                    // 保存到本地数据库，此时消息状态已经是DELIVERED（服务器已保存）
                    messageDao.insertMessage(message)
                    Result.success(message)
                } else {
                    Result.failure(Exception("发送消息失败：消息为空"))
                }
            } else {
                Result.failure(Exception("发送消息失败：${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markAsDelivered(id: Long): Result<Message> {
        return try {
            val response = apiService.markAsDelivered(id)
            
            if (response.isSuccessful && response.body()?.success == true) {
                val message = response.body()?.message
                if (message != null) {
                    // 更新本地数据库
                    messageDao.updateMessage(message)
                    Result.success(message)
                } else {
                    Result.failure(Exception("标记为已送达失败：消息为空"))
                }
            } else {
                Result.failure(Exception("标记为已送达失败：${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markAsRead(id: Long): Result<Message> {
        return try {
            val response = apiService.markAsRead(id)
            
            if (response.isSuccessful && response.body()?.success == true) {
                val message = response.body()?.message
                if (message != null) {
                    // 更新本地数据库
                    messageDao.updateMessage(message)
                    Result.success(message)
                } else {
                    Result.failure(Exception("标记为已读失败：消息为空"))
                }
            } else {
                Result.failure(Exception("标记为已读失败：${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUndeliveredMessages(username: String): Result<List<Message>> {
        return try {
            val response = apiService.getUndeliveredMessages(username)
            
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    val messages = body["messages"] as? List<Map<String, Any>>
                    if (messages != null) {
                        val messageList = messages.map { map ->
                            Message(
                                id = (map["id"] as? Number)?.toLong() ?: 0L,
                                sender = map["sender"] as? String ?: "",
                                receiver = map["receiver"] as? String ?: "",
                                content = map["content"] as? String ?: "",
                                timestamp = (map["timestamp"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                                type = Message.Companion.messageTypeFromString(map["type"] as? String ?: "TEXT"),
                                status = Message.Companion.messageStatusFromString(map["status"] as? String ?: "SENT")
                            )
                        }
                        Result.success(messageList)
                    } else {
                        Result.failure(Exception("获取未送达消息失败：消息列表为空"))
                    }
                } else {
                    Result.failure(Exception("获取未送达消息失败：响应体为空"))
                }
            } else {
                Result.failure(Exception("获取未送达消息失败：${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getAllMessages(): Result<List<Message>> {
        return try {
            Log.d("MessageRepository", "开始从后端获取所有消息")
            val response = apiService.getAllMessages()
            Log.d("MessageRepository", "收到后端响应: successful=${response.isSuccessful}, code=${response.code()}")

            if (response.isSuccessful && response.body()?.success == true) {
                val body = response.body()
                Log.d("MessageRepository", "响应体内容: $body")
                Log.d("MessageRepository", "解析响应体")
                if (body != null) {
                    val messages = body.messages
                    Log.d("MessageRepository", "消息列表大小: ${messages?.size}")
                    if (messages != null) {
                        Log.d("MessageRepository", "消息列表内容: $messages")
                        Result.success(messages)
                    } else {
                        Log.e("MessageRepository", "获取消息列表失败：消息列表为空")
                        Result.failure(Exception("获取消息列表失败：消息列表为空"))
                    }
                } else {
                    Log.e("MessageRepository", "获取消息列表失败：响应体为空")
                    Result.failure(Exception("获取消息列表失败：响应体为空"))
                }
            } else {
                val error = "获取消息列表失败：${response.message()}"
                Log.e("MessageRepository", error)
                Log.e("MessageRepository", "响应错误内容: ${response.errorBody()?.string()}")
                Result.failure(Exception(error))
            }
        } catch (e: Exception) {
            Log.e("MessageRepository", "获取消息列表时发生异常", e)
            Result.failure(e)
        }
    }
    
    suspend fun syncMessagesFromServer() {
        try {
            // 清空本地消息表
            messageDao.deleteAllMessages()
            
            // 从服务器获取所有消息
            val result = getAllMessages()
            if (result.isSuccess) {
                val messages = result.getOrNull()
                messages?.let {
                    // 将消息数据保存到本地数据库
                    messageDao.insertAllMessages(it)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    suspend fun upsertMessage(message: Message) {
        val existingMessage = messageDao.getMessageById(message.id)
        if (existingMessage != null) {
            messageDao.updateMessage(message)
        } else {
            messageDao.insertMessage(message)
        }
    }
    
    suspend fun updateMessage(message: Message) {
        messageDao.updateMessage(message)
    }
    
    suspend fun getMessageById(id: Long): Message? {
        return messageDao.getMessageById(id)
    }
    
    suspend fun markMessagesAsDelivered(sender: String, receiver: String) {
        messageDao.markMessagesAsDelivered(sender, receiver)
    }
}