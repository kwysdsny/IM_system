package com.qaq.first.ui.contact.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qaq.first.data.Contact
import com.qaq.first.data.User
import com.qaq.first.data.UserDatabase
import com.qaq.first.repository.UserRepository
import com.qaq.first.data.Message
import com.qaq.first.repository.MessageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ContactsViewModel(application: Application) : AndroidViewModel(application) {
    private val database = UserDatabase.getDatabase(application)
    private val userRepository = UserRepository()
    private val messageRepository = MessageRepository(database.messageDao())
    
    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts

    fun loadContacts(currentUser: String) {
        viewModelScope.launch {
            try {
                Log.d("ContactsViewModel", "开始加载联系人列表，当前用户: $currentUser")
                // 从本地数据库获取所有用户
                val localUsers = database.userDao().getAllUsers()
                Log.d("ContactsViewModel", "从本地数据库获取到 ${localUsers.size} 个用户")
                Log.d("ContactsViewModel", "本地用户列表: $localUsers")
                // 过滤掉当前用户自己
                val filteredUsers = localUsers.filter { it.username != currentUser }
                Log.d("ContactsViewModel", "过滤后用户数量: ${filteredUsers.size}")
                
                // 获取每个联系人的最新消息和未读消息数
                val updatedContacts = filteredUsers.map { user ->
                    val latestMessage = database.messageDao().getLatestMessage(currentUser, user.username)
                    val unreadCount = database.messageDao().getUnreadMessageCount(currentUser, user.username)
                    
                    Contact(
                        username = user.username,
                        displayName = user.username,
                        latestMessage = latestMessage?.content,
                        unreadCount = unreadCount
                    )
                }
                
                _contacts.value = updatedContacts
                Log.d("ContactsViewModel", "联系人列表更新完成")
            } catch (e: Exception) {
                Log.e("ContactsViewModel", "加载联系人列表时发生异常", e)
                e.printStackTrace()
            }
        }
    }
}