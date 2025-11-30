package com.qaq.first.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey val id: Long = 0, // 默认为0，表示未分配ID的临时消息
    val sender: String,
    val receiver: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: MessageType = MessageType.TEXT,
    val status: MessageStatus = MessageStatus.SENT
) {
    // 添加无参构造函数以兼容网络反序列化
    constructor() : this(0, "", "", "", 0, MessageType.TEXT, MessageStatus.SENT)
    
    companion object {
        fun messageTypeFromString(type: String?): MessageType {
            return when (type) {
                "IMAGE" -> MessageType.IMAGE
                "AUDIO" -> MessageType.AUDIO
                "VIDEO" -> MessageType.VIDEO
                else -> MessageType.TEXT
            }
        }
        
        fun messageStatusFromString(status: String?): MessageStatus {
            return when (status) {
                "DELIVERED" -> MessageStatus.DELIVERED
                "READ" -> MessageStatus.READ
                else -> MessageStatus.SENT
            }
        }
    }
}

enum class MessageType {
    TEXT,
    IMAGE,
    AUDIO,
    VIDEO
}

enum class MessageStatus {
    SENT,       // 消息已发送但服务器尚未保存（本地临时状态）
    DELIVERED,  // 服务器已将消息保存到数据库中
    READ        // 接收方已阅读消息
}