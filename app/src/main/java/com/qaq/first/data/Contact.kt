package com.qaq.first.data

data class Contact(
    val username: String,
    val displayName: String = username,
    val avatarUrl: String? = null,
    val lastSeen: Long = System.currentTimeMillis(),
    val latestMessage: String? = null,
    val unreadCount: Int = 0
)