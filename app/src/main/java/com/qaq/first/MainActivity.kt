package com.qaq.first

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.qaq.first.data.User
import com.qaq.first.data.UserDatabase
import com.qaq.first.ui.LoginScreen
import com.qaq.first.ui.WelcomeScreen
import com.qaq.first.ui.theme.First_androidTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var database: UserDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        database = UserDatabase.getDatabase(this)
        
        // 初始化默认用户
        lifecycleScope.launch {
            val userDao = database.userDao()
            // 检查默认用户是否已存在
            if (userDao.getUserByUsername("ycp") == null) {
                // 添加默认用户
                userDao.insertUser(User("ycp", "123456"))
            }
        }
        
        setContent {
            First_androidTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }
                var loggedInUser by remember { mutableStateOf("") }
                
                when (currentScreen) {
                    Screen.Login -> {
                        LoginScreen(
                            onLoginSuccess = { username ->
                                loggedInUser = username
                                currentScreen = Screen.Welcome
                            }
                        )
                    }
                    Screen.Welcome -> {
                        WelcomeScreen(
                            username = loggedInUser,
                            onLogout = {
                                loggedInUser = ""
                                currentScreen = Screen.Login
                            }
                        )
                    }
                }
            }
        }
    }
}

sealed class Screen {
    object Login : Screen()
    object Welcome : Screen()
}