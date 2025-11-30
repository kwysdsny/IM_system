package com.qaq.first.repository

import android.util.Log
import com.qaq.first.data.User
import com.qaq.first.data.UserDao
import com.qaq.first.network.ApiResponse
import com.qaq.first.network.LoginRequest
import com.qaq.first.network.RegisterRequest
import com.qaq.first.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository(private val userDao: UserDao? = null) {
    private val apiService = RetrofitClient.apiService

    suspend fun register(username: String, password: String): Result<User> {
        return try {
            val request = RegisterRequest(username, password)
            val response = apiService.register(request)
            
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()?.user ?: response.body()?.message
                if (user != null) {
                    // 将新注册的用户保存到本地数据库
                    userDao?.insertUser(user)
                    Result.success(user)
                } else {
                    Result.failure(Exception("注册失败：用户信息为空"))
                }
            } else {
                Result.failure(Exception("注册失败：${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(username: String, password: String): Result<User> {
        return try {
            val request = LoginRequest(username, password)
            val response = apiService.login(request)
            
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()?.user ?: response.body()?.message
                if (user != null) {
                    Result.success(user)
                } else {
                    Result.failure(Exception("登录失败：用户信息为空"))
                }
            } else {
                Result.failure(Exception("登录失败：${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUser(username: String): Result<User> {
        return try {
            val response = apiService.getUser(username)
            
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()?.user ?: response.body()?.message
                if (user != null) {
                    Result.success(user)
                } else {
                    Result.failure(Exception("获取用户信息失败：用户信息为空"))
                }
            } else {
                Result.failure(Exception("获取用户信息失败：${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getAllUsers(): Result<List<User>> {
        return try {
            Log.d("UserRepository", "开始从后端获取所有用户")
            val response = apiService.getAllUsers()
            Log.d("UserRepository", "收到后端响应: successful=${response.isSuccessful}, code=${response.code()}")
            
            if (response.isSuccessful && response.body()?.success == true) {
                val body = response.body()
                Log.d("UserRepository", "响应体内容: $body")
                val users = body?.users
                Log.d("UserRepository", "解析到用户列表，大小: ${users?.size}")
                if (users != null) {
                    Log.d("UserRepository", "用户列表内容: $users")
                    Result.success(users)
                } else {
                    Log.e("UserRepository", "获取用户列表失败：用户列表为空")
                    Result.failure(Exception("获取用户列表失败：用户列表为空"))
                }
            } else {
                val error = "获取用户列表失败：${response.message()}"
                Log.e("UserRepository", error)
                Log.e("UserRepository", "响应错误内容: ${response.errorBody()?.string()}")
                Result.failure(Exception(error))
            }
        } catch (e: Exception) {
            Log.e("UserRepository", "获取用户列表时发生异常", e)
            Result.failure(e)
        }
    }
}