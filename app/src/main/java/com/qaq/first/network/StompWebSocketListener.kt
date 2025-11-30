package com.qaq.first.network

import android.util.Log
import com.qaq.first.data.Message
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import com.google.gson.Gson

class StompWebSocketListener(private val clientListener: WebSocketClient.WebSocketListener) : WebSocketListener() {
    private val gson = Gson()
    private val TAG = "StompWebSocketListener"
    
    override fun onOpen(webSocket: WebSocket, response: Response) {
        super.onOpen(webSocket, response)
        Log.d(TAG, "WebSocket连接已打开")
        clientListener.onConnectionOpened()
        
        // 连接STOMP协议
        val connectHeaders = mapOf(
            "accept-version" to "1.1,1.2",
            "heart-beat" to "10000,10000"
        )
        
        val connectFrame = buildStompFrame("CONNECT", connectHeaders, null)
        webSocket.send(connectFrame)
    }
    
    override fun onMessage(webSocket: WebSocket, text: String) {
        super.onMessage(webSocket, text)
        Log.d(TAG, "收到消息: $text")
        
        try {
            // 解析STOMP帧
            if (text.startsWith("MESSAGE")) {
                // 提取消息内容
                val lines = text.lines()
                var contentLineIndex = -1
                for (i in lines.indices) {
                    if (lines[i].isEmpty()) {
                        contentLineIndex = i + 1
                        break
                    }
                }
                
                if (contentLineIndex != -1 && contentLineIndex < lines.size) {
                    val content = lines.subList(contentLineIndex, lines.size).joinToString("\n")
                    val message = gson.fromJson(content, Message::class.java)
                    clientListener.onMessageReceived(message)
                }
            } else if (text.startsWith("RECEIPT")) {
                // 处理回执
                Log.d(TAG, "收到回执: $text")
            } else if (text.startsWith("ERROR")) {
                // 处理错误
                Log.e(TAG, "收到错误: $text")
                clientListener.onError(text)
            }
        } catch (e: Exception) {
            Log.e(TAG, "解析消息时出错", e)
        }
    }
    
    override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
        super.onMessage(webSocket, bytes)
        Log.d(TAG, "收到二进制消息")
    }
    
    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
        super.onClosing(webSocket, code, reason)
        Log.d(TAG, "WebSocket正在关闭: code=$code, reason=$reason")
        webSocket.close(1000, null)
        clientListener.onConnectionClosed()
    }
    
    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        super.onFailure(webSocket, t, response)
        Log.e(TAG, "WebSocket连接失败", t)
        clientListener.onError(t.message ?: "连接失败")
    }
    
    private fun buildStompFrame(command: String, headers: Map<String, String>, body: String?): String {
        val sb = StringBuilder()
        sb.append(command).append("\n")
        
        headers.forEach { (key, value) ->
            sb.append(key).append(":").append(value).append("\n")
        }
        
        sb.append("\n")
        
        if (body != null) {
            sb.append(body)
        }
        
        sb.append("\u0000") // Null字节终止符
        return sb.toString()
    }
}