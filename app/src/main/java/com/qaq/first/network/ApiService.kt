package com.qaq.first.network

import com.qaq.first.data.User
import com.qaq.first.data.Message
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // User endpoints
    @POST("api/users/register")
    suspend fun register(@Body credentials: RegisterRequest): Response<ApiResponse<User>>

    @POST("api/users/login")
    suspend fun login(@Body credentials: LoginRequest): Response<ApiResponse<User>>

    @GET("api/users/{username}")
    suspend fun getUser(@Path("username") username: String): Response<ApiResponse<User>>
    
    @GET("api/users/all")
    suspend fun getAllUsers(): Response<UsersResponse>

    // Message endpoints
    @POST("api/messages/send")
    suspend fun sendMessage(@Body messageRequest: MessageRequest): Response<ApiResponse<Message>>

    @GET("api/messages/between")
    suspend fun getMessagesBetweenUsers(
        @Query("user1") user1: String,
        @Query("user2") user2: String
    ): Response<Map<String, Any>>

    @GET("api/messages/undelivered/{username}")
    suspend fun getUndeliveredMessages(@Path("username") username: String): Response<Map<String, Any>>

    @PUT("api/messages/{id}/delivered")
    suspend fun markAsDelivered(@Path("id") id: Long): Response<ApiResponse<Message>>

    @PUT("api/messages/{id}/read")
    suspend fun markAsRead(@Path("id") id: Long): Response<ApiResponse<Message>>
    
    // 添加获取所有消息的接口
    @GET("api/messages/all")
    suspend fun getAllMessages(): Response<MessagesResponse>
}

data class LoginRequest(val username: String, val password: String)
data class RegisterRequest(val username: String, val password: String)
data class MessageRequest(val sender: String, val receiver: String, val content: String)

// Generic response wrapper to match backend format
data class ApiResponse<T>(
    val success: Boolean,
    val user: T? = null,
    val message: T? = null,
    val messages: List<T>? = null
)

// 专门用于获取所有用户的响应类型
data class UsersResponse(
    val success: Boolean,
    val users: List<User>?
)

// 专门用于获取所有消息的响应类型
data class MessagesResponse(
    val success: Boolean,
    val messages: List<Message>?
)