package com.qaq.first.network

import android.content.Context
import com.qaq.first.data.Message
import com.qaq.first.repository.MessageRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WebSocketManager private constructor(context: Context) {
    private var webSocketClient: WebSocketClient? = null
    private var messageRepository: MessageRepository
    private var currentUser: String = ""
    private val scope = CoroutineScope(Dispatchers.IO)
    
    init {
        val db = com.qaq.first.data.UserDatabase.getDatabase(context)
        messageRepository = MessageRepository(db.messageDao())
    }
    
    companion object {
        @Volatile
        private var INSTANCE: WebSocketManager? = null
        
        fun getInstance(context: Context): WebSocketManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: WebSocketManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    fun connect(username: String) {
        if (webSocketClient != null) {
            return
        }
        
        currentUser = username
        val listener = object : WebSocketClient.WebSocketListener() {
            override fun onMessageReceived(message: Message) {
                // 保存接收到的消息到本地数据库
                scope.launch {
                    messageRepository.upsertMessage(message)
                }
            }
            
            override fun onConnectionOpened() {
                // 连接打开时的处理
            }
            
            override fun onConnectionClosed() {
                // 连接关闭时的处理
                webSocketClient = null
            }
            
            override fun onError(error: String) {
                // 错误处理
            }
        }
        
        webSocketClient = WebSocketClient(username, listener)
        webSocketClient?.connect()
    }
    
    fun disconnect() {
        webSocketClient?.disconnect()
        webSocketClient = null
    }
    
    fun sendMessage(message: Message) {
        webSocketClient?.sendMessage(message)
    }
    
    fun markAsRead(message: Message) {
        webSocketClient?.markAsRead(message)
    }
    
    fun isConnected(): Boolean {
        return webSocketClient != null
    }
}