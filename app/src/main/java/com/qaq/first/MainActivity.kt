package com.qaq.first

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.qaq.first.data.Contact
import com.qaq.first.data.UserDatabase
import com.qaq.first.repository.UserRepository
import com.qaq.first.repository.MessageRepository
import com.qaq.first.ui.auth.LoginScreen
import com.qaq.first.ui.auth.RegisterScreen
import com.qaq.first.ui.chat.ChatScreen
import com.qaq.first.ui.contact.ContactsScreen
import com.qaq.first.ui.theme.First_androidTheme
import com.qaq.first.viewmodel.AuthViewModel
import com.qaq.first.network.WebSocketManager
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var database: UserDatabase
    private lateinit var userRepository: UserRepository
    private lateinit var messageRepository: MessageRepository
    private lateinit var webSocketManager: WebSocketManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        database = UserDatabase.getDatabase(this)
        userRepository = UserRepository(database.userDao())
        messageRepository = MessageRepository(database.messageDao())
        webSocketManager = WebSocketManager.getInstance(this)

        // 同步用户和消息数据
        syncDataFromBackend()

        setContent {
            First_androidTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }
                var loggedInUser by remember { mutableStateOf("") }
                var chatPartner by remember { mutableStateOf<Contact?>(null) }
                var authViewModel by remember { mutableStateOf(AuthViewModel(this)) }

                Log.d("MainActivity", "Recomposition: currentScreen=$currentScreen, loggedInUser=$loggedInUser, chatPartner=$chatPartner")

                // 移除依赖loggedInUser的LaunchedEffect，避免自动切换的不可控性

                // 监控currentScreen的变化
                LaunchedEffect(currentScreen) {
                    Log.d("MainActivity", "Screen changed to: $currentScreen")
                }

                when (currentScreen) {
                    Screen.Login -> {
                        Log.d("MainActivity", "Rendering LoginScreen")
                        LoginScreen(
                            onNavigateToRegister = {
                                Log.d("MainActivity", "Navigating to Register screen")
                                currentScreen = Screen.Register
                            },
                            onLoginSuccess = { username ->
                                Log.d("MainActivity", "Login successful for user: $username")
                                loggedInUser = username
                                // 连接WebSocket
                                webSocketManager.connect(username)
                                // 登录成功后直接跳转到联系人界面，而不是欢迎界面
                                Log.d("MainActivity", "Navigating to Contacts screen after login")
                                currentScreen = Screen.Contacts
                            },
                            authViewModel = authViewModel
                        )
                    }
                    Screen.Register -> {
                        Log.d("MainActivity", "Rendering RegisterScreen")
                        RegisterScreen(
                            authViewModel = AuthViewModel(this),
                            onRegisterSuccess = { username ->
                                Log.d("MainActivity", "Registration successful for user: $username")
                                loggedInUser = username
                                // 连接WebSocket
                                webSocketManager.connect(username)
                                currentScreen = Screen.Contacts
                            },
                            onNavigateToLogin = {
                                Log.d("MainActivity", "Navigating to Login screen")
                                currentScreen = Screen.Login
                            }
                        )
                    }
                    Screen.Contacts -> {
                        Log.d("MainActivity", "Rendering ContactsScreen for user: $loggedInUser")
                        // 确保用户已登录
                        if (loggedInUser.isEmpty()) {
                            Log.d("MainActivity", "User not logged in, redirecting to Login screen")
                            currentScreen = Screen.Login
                            return@First_androidTheme
                        }

                        ContactsScreen(
                            currentUser = loggedInUser,
                            onContactSelected = { contact ->
                                Log.d("MainActivity", "Contact selected: ${contact.username}")
                                chatPartner = contact
                                currentScreen = Screen.Chat
                            },
                            onLogout = {
                                Log.d("MainActivity", "Logout initiated from Contacts screen")
                                // 断开WebSocket连接
                                webSocketManager.disconnect()
                                loggedInUser = ""
                                chatPartner = null // 清除聊天对象
                                authViewModel.logout()
                                // 重新创建AuthViewModel以确保状态完全清除
                                authViewModel = AuthViewModel(this@MainActivity)
                                currentScreen = Screen.Login // 立即切换到登录界面
                            }
                        )
                    }
                    Screen.Chat -> {
                        Log.d("MainActivity", "Rendering ChatScreen for user: $loggedInUser, chatPartner: ${chatPartner?.username}")
                        // 确保用户已登录且选择了聊天对象
                        if (loggedInUser.isEmpty()) {
                            Log.d("MainActivity", "User not logged in, redirecting to Login screen from Chat")
                            currentScreen = Screen.Login
                            return@First_androidTheme
                        }

                        chatPartner?.let { partner ->
                            ChatScreen(
                                currentUser = loggedInUser,
                                chatPartner = partner.username,
                                onBack = {
                                    Log.d("MainActivity", "Navigating back to Contacts screen")
                                    currentScreen = Screen.Contacts
                                },
                                onLogout = {
                                    Log.d("MainActivity", "Logout initiated from Chat screen")
                                    // 断开WebSocket连接
                                    webSocketManager.disconnect()
                                    loggedInUser = ""
                                    chatPartner = null // 清除聊天对象
                                    authViewModel.logout()
                                    // 重新创建AuthViewModel以确保状态完全清除
                                    authViewModel = AuthViewModel(this)
                                    currentScreen = Screen.Login // 立即切换到登录界面
                                }
                            )
                        } ?: run {
                            Log.d("MainActivity", "No chat partner, navigating back to Contacts screen")
                            currentScreen = Screen.Contacts
                        }
                    }
                }
            }
        }
    }

    // 以下syncDataFromBackend方法保持不变
    private fun syncDataFromBackend() {
        lifecycleScope.launch {
            try {
                Log.d("MainActivity", "开始同步数据...")

                // 清空本地用户表
                Log.d("MainActivity", "清空本地用户表...")
                database.userDao().deleteAllUsers()
                Log.d("MainActivity", "已清空本地用户表")

                // 从后端获取所有用户
                Log.d("MainActivity", "从后端获取所有用户...")
                val userResult = userRepository.getAllUsers()
                Log.d("MainActivity", "用户数据获取结果: isSuccess=${userResult.isSuccess}")
                if (userResult.isSuccess) {
                    val users = userResult.getOrNull()
                    Log.d("MainActivity", "从后端获取到 ${users?.size ?: 0} 个用户")
                    users?.let {
                        // 将用户数据保存到本地数据库
                        Log.d("MainActivity", "将用户数据保存到本地数据库...")
                        database.userDao().insertAllUsers(it)
                        Log.d("MainActivity", "已完成用户数据保存，保存数量: ${it.size}")

                        // 验证数据是否真的保存成功
                        val savedUsers = database.userDao().getAllUsers()
                        Log.d("MainActivity", "验证本地数据库中的用户数量: ${savedUsers.size}")
                    }
                } else {
                    Log.e("MainActivity", "获取用户列表失败: ${userResult.exceptionOrNull()?.message}")
                }

                // 清空本地消息表
                Log.d("MainActivity", "清空本地消息表...")
                database.messageDao().deleteAllMessages()
                Log.d("MainActivity", "已清空本地消息表")

                // 从后端获取所有消息
                Log.d("MainActivity", "从后端获取所有消息...")
                val messageResult = messageRepository.getAllMessages()
                Log.d("MainActivity", "消息数据获取结果: isSuccess=${messageResult.isSuccess}")
                if (messageResult.isSuccess) {
                    val messages = messageResult.getOrNull()
                    Log.d("MainActivity", "从后端获取到 ${messages?.size ?: 0} 条消息")
                    messages?.let {
                        // 将消息数据保存到本地数据库
                        Log.d("MainActivity", "将消息数据保存到本地数据库...")
                        database.messageDao().insertAllMessages(it)
                        Log.d("MainActivity", "已完成消息数据保存，保存数量: ${it.size}")
                    }
                } else {
                    Log.e("MainActivity", "获取消息列表失败: ${messageResult.exceptionOrNull()?.message}")
                }

                Log.d("MainActivity", "数据同步完成")
            } catch (e: Exception) {
                Log.e("MainActivity", "数据同步过程中发生错误", e)
                e.printStackTrace()
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // 断开WebSocket连接
        webSocketManager.disconnect()
    }
}

sealed class Screen {
    object Login : Screen()
    object Register : Screen()
    object Contacts : Screen()
    object Chat : Screen()
}