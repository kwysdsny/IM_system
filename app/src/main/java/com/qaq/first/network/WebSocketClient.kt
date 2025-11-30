package com.qaq.first.network

import android.util.Log
import com.qaq.first.data.Message
import com.google.gson.Gson
import okhttp3.*
import java.util.concurrent.TimeUnit

class WebSocketClient(private val username: String, private val listener: WebSocketListener) {
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()
    
    private var webSocket: WebSocket? = null
    private val gson = Gson()
    private val webSocketListener = createWebSocketListener()
    
    fun connect() {
        val request = Request.Builder()
            .url("ws://10.0.2.2:8080/ws") // Android emulator localhost
            .build()
        
        webSocket = client.newWebSocket(request, webSocketListener)
    }
    
    fun disconnect() {
        webSocket?.close(1000, "Goodbye")
        client.dispatcher.executorService.shutdown()
    }
    
    fun sendMessage(message: Message) {
        val messageJson = gson.toJson(message)
        webSocket?.send(messageJson)
    }
    
    fun markAsRead(message: Message) {
        // 对于标记已读，我们可以发送一个特殊的消息类型
        val readMessage = mapOf(
            "type" to "MARK_AS_READ",
            "messageId" to message.id
        )
        val jsonPayload = gson.toJson(readMessage)
        webSocket?.send(jsonPayload)
    }
    
    private fun createWebSocketListener(): okhttp3.WebSocketListener {
        return object : okhttp3.WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                super.onOpen(webSocket, response)
                Log.d("WebSocketClient", "连接已打开")
                listener.onConnectionOpened()
                
                // 发送认证消息
                val authMessage = mapOf(
                    "type" to "AUTH",
                    "username" to username
                )
                val authJson = gson.toJson(authMessage)
                webSocket.send(authJson)
            }
            
            override fun onMessage(webSocket: WebSocket, text: String) {
                super.onMessage(webSocket, text)
                Log.d("WebSocketClient", "收到消息: $text")
                
                try {
                    // 尝试解析为消息对象
                    val message = gson.fromJson(text, Message::class.java)
                    listener.onMessageReceived(message)
                } catch (e: Exception) {
                    Log.e("WebSocketClient", "解析消息失败: $text", e)
                    listener.onError("解析消息失败: ${e.message}")
                }
            }
            
            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                super.onClosing(webSocket, code, reason)
                Log.d("WebSocketClient", "连接正在关闭: code=$code, reason=$reason")
                webSocket.close(1000, null)
                listener.onConnectionClosed()
            }
            
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                super.onFailure(webSocket, t, response)
                Log.e("WebSocketClient", "连接失败", t)
                listener.onError(t.message ?: "连接失败")
            }
        }
    }
    
    abstract class WebSocketListener {
        abstract fun onMessageReceived(message: Message)
        abstract fun onConnectionOpened()
        abstract fun onConnectionClosed()
        abstract fun onError(error: String)
    }
}