package com.qaq.first.ui.contact

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qaq.first.data.Contact
import com.qaq.first.ui.contact.viewmodel.ContactsViewModel
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    currentUser: String,
    onContactSelected: (Contact) -> Unit,
    onLogout: () -> Unit = {}
) {
    val viewModel: ContactsViewModel = viewModel()
    val contacts by viewModel.contacts.collectAsState()

    // 只有当用户有效时才加载联系人
    LaunchedEffect(currentUser) {
        if (currentUser.isNotEmpty()) {
            viewModel.loadContacts(currentUser)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("联系人") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "退出登录"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            items(contacts) { contact ->
                ContactItem(
                    contact = contact,
                    onClick = { 
                        // 只有当用户有效时才允许选择联系人
                        if (currentUser.isNotEmpty()) {
                            onContactSelected(contact)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ContactItem(
    contact: Contact,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clickable { onClick() }
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 根据用户名生成个性化头像
        UserAvatar(username = contact.username)
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = contact.displayName,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            // 显示最新消息
            contact.latestMessage?.let { latestMessage ->
                if (latestMessage.isNotEmpty()) {
                    Text(
                        text = latestMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        
        // 显示未读消息数
        if (contact.unreadCount > 0) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = contact.unreadCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onError
                )
            }
        }
    }
    
    // 分隔线 - 使用更现代的设计
    Divider(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 72.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    )
}

@Composable
fun UserAvatar(username: String, size: Int = 48) {
    val backgroundColor = getColorForUsername(username)
    val textColor = if (isColorDark(backgroundColor)) Color.White else Color.Black
    
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = getUsernameInitials(username),
            color = textColor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

// 根据用户名生成颜色
fun getColorForUsername(username: String): Color {
    val colors = listOf(
        Color(0xFF34A853), // Google Green
        Color(0xFF4285F4), // Google Blue
        Color(0xFFFBBC05), // Google Yellow
        Color(0xFFEA4335), // Google Red
        Color(0xFF6B46C1), // Purple
        Color(0xFFD946EF), // Fuchsia
        Color(0xFFEC4899), // Pink
        Color(0xFFFF6B6B), // Light Red
        Color(0xFF4ADE80), // Light Green
        Color(0xFF38BDF8), // Light Blue
        Color(0xFFF87171), // Coral
        Color(0xFFFBBF24)  // Amber
    )
    
    val hash = abs(username.hashCode())
    return colors[hash % colors.size]
}

// 计算颜色亮度判断是否为深色
fun isColorDark(color: Color): Boolean {
    val darkness = 1 - (0.299 * color.red + 0.587 * color.green + 0.114 * color.blue)
    return darkness >= 0.5
}

// 获取用户名的首字母
fun getUsernameInitials(username: String): String {
    return if (username.isNotEmpty()) {
        username.first().uppercaseChar().toString()
    } else {
        "U"
    }
}