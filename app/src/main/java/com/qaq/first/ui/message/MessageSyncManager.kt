package com.qaq.first.ui.message

import android.content.Context
import com.qaq.first.data.Message
import com.qaq.first.data.MessageRepository
import com.qaq.first.data.MessageStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 消息同步管理器
 * 处理离线消息同步逻辑
 */
class MessageSyncManager(private val context: Context) {
    private val repository = MessageRepository(context)
    private val scope = CoroutineScope(Dispatchers.IO)
    
    /**
     * 同步离线消息
     * 在用户登录时调用此方法获取未送达的消息
     */
    fun syncOfflineMessages(username: String, onSyncComplete: () -> Unit = {}) {
        scope.launch {
            try {
                // 获取所有未送达的消息
                val undeliveredMessages = repository.getUndeliveredMessages(username)
                
                // 更新这些消息的状态为已送达
                undeliveredMessages.forEach { message ->
                    repository.markAsDelivered(message.id)
                }
                
                // 在实际应用中，这里可能还需要通知UI更新或者发送确认回执给发送方
                onSyncComplete()
            } catch (e: Exception) {
                // 处理同步异常
                e.printStackTrace()
            }
        }
    }
    
    /**
     * 发送消息已读回执
     * 当用户阅读消息后，向发送方发送回执
     */
    fun sendReadReceipt(message: Message) {
        scope.launch {
            // 在实际应用中，这里会向服务器发送已读回执
            // 此处简化处理，只更新本地状态
            if (message.status != MessageStatus.READ) {
                repository.markAsRead(message.id)
            }
        }
    }
}