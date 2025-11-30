package com.qaq.first.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "users")
data class User(
    @PrimaryKey val username: String,
    val password: String,
    val createdAt: Date? = null
) {
    // 添加无参构造函数以兼容网络反序列化
    constructor() : this("", "")
}