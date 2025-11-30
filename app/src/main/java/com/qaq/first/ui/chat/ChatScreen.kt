package com.qaq.first.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qaq.first.data.Message
import com.qaq.first.data.MessageType
import com.qaq.first.data.MessageStatus
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    currentUser: String,
    chatPartner: String,
    onBack: () -> Unit,
    onLogout: () -> Unit = {}
) {
    val viewModel: ChatViewModel = viewModel()
    var messageText by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    
    val messages by viewModel.messages.collectAsState()
    
    // 只有当用户有效时才加载消息
    LaunchedEffect(currentUser, chatPartner) {
        if (currentUser.isNotEmpty() && chatPartner.isNotEmpty()) {
            viewModel.loadMessages(currentUser, chatPartner)
            // 当聊天界面加载后请求焦点以弹出键盘
            focusRequester.requestFocus()
        }
    }
    
    // 只有当用户有效且有消息时才标记为已送达
    LaunchedEffect(messages, currentUser, chatPartner) {
        if (currentUser.isNotEmpty() && chatPartner.isNotEmpty() && messages.isNotEmpty()) {
            // 在WebSocket模式下，消息状态由服务器实时更新，不需要手动标记
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            // 在WebSocket模式下，不需要停止定期同步
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(username = chatPartner, size = 32)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(chatPartner)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "退出登录"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                        .focusRequester(focusRequester),
                    placeholder = { Text("输入消息") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            // 点击键盘发送按钮时，只设置焦点到发送按钮
                            // 实际发送逻辑由发送按钮处理，避免重复发送
                            if (messageText.isNotBlank() && currentUser.isNotEmpty() && chatPartner.isNotEmpty()) {
                                // 触发按钮点击事件
                                focusRequester.freeFocus()
                            }
                        }
                    )
                )
                
                FloatingActionButton(
                    onClick = {
                        if (messageText.isNotBlank() && currentUser.isNotEmpty() && chatPartner.isNotEmpty()) {
                            // 发送消息
                            viewModel.sendMessage(
                                Message(
                                    sender = currentUser,
                                    receiver = chatPartner,
                                    content = messageText,
                                    type = MessageType.TEXT,
                                    status = MessageStatus.SENT // 初始状态为SENT
                                )
                            )
                            messageText = ""
                        }
                    }
                ) {
                    Icon(Icons.Filled.Send, contentDescription = "发送")
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            reverseLayout = true
        ) {
            items(messages.reversed()) { message ->
                // 只有当用户有效时才处理消息状态
                if (message.receiver == currentUser && message.status != MessageStatus.READ 
                    && currentUser.isNotEmpty() && chatPartner.isNotEmpty()) {
                    LaunchedEffect(message.id) {
                        viewModel.markMessageAsRead(message.id)
                    }
                }
                
                MessageItem(
                    message = message,
                    isCurrentUser = message.sender == currentUser
                )
            }
        }
    }
}

@Composable
fun MessageItem(
    message: Message,
    isCurrentUser: Boolean
) {
    val alignment = if (isCurrentUser) Alignment.End else Alignment.Start
    val backgroundColor = if (isCurrentUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
    val textColor = if (isCurrentUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalAlignment = alignment
    ) {
        // 显示发送者名称（仅对方消息）和头像
        if (!isCurrentUser) {
            Row(
                modifier = Modifier.padding(start = 16.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 显示发送者头像
                UserAvatar(username = message.sender, size = 24)
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = message.sender,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        // 消息气泡
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Text(
                text = message.content,
                color = textColor,
                modifier = Modifier
                    .background(
                        color = backgroundColor,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp)
            )
        }
        
        // 时间戳和状态
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            horizontalArrangement = if (isCurrentUser) Arrangement.End else Arrangement.Start
        ) {
            Text(
                text = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(message.timestamp)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            if (isCurrentUser) {
                Spacer(modifier = Modifier.width(8.dp))
                // 使用图标和颜色来表示消息状态，更加直观美观
                MessageStatusIndicator(message.status)
            }
        }
    }
}

@Composable
fun MessageStatusIndicator(status: MessageStatus) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (status) {
            MessageStatus.SENT -> {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "已发送",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
            MessageStatus.DELIVERED -> {
                Icon(
                    imageVector = Icons.Filled.DoneAll,
                    contentDescription = "已送达",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            MessageStatus.READ -> {
                Icon(
                    imageVector = Icons.Filled.DoneAll,
                    contentDescription = "已读",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = getMessageStatusText(status),
            style = MaterialTheme.typography.bodySmall,
            color = when (status) {
                MessageStatus.SENT -> MaterialTheme.colorScheme.tertiary
                MessageStatus.DELIVERED -> MaterialTheme.colorScheme.secondary
                MessageStatus.READ -> MaterialTheme.colorScheme.primary
            }
        )
    }
}

private fun getMessageStatusText(status: MessageStatus): String {
    return when (status) {
        MessageStatus.SENT -> "已发送"
        MessageStatus.DELIVERED -> "已送达"
        MessageStatus.READ -> "已读"
    }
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