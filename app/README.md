# Android 即时通讯应用 (前端)

这是一个使用 Kotlin 和 Jetpack Compose 构建的 Android 即时通讯应用的前端部分。该应用支持用户注册、登录、联系人管理和实时消息传递功能。

## 技术栈

- **语言**: Kotlin
- **UI框架**: Jetpack Compose
- **架构模式**: MVVM (Model-View-ViewModel)
- **网络通信**: WebSocket 实时通信
- **本地存储**: Room 数据库
- **依赖注入**: 无（手动管理依赖）
- **异步处理**: Kotlin Coroutines & Flow

## 项目结构

```
app/
├── src/main/java/com/qaq/first/
│   ├── data/              # 数据模型和数据库访问对象
│   ├── network/           # 网络通信相关类
│   ├── repository/        # 数据仓库层
│   ├── ui/                # UI 层（按功能模块划分）
│   │   ├── auth/          # 认证相关界面（登录、注册）
│   │   ├── chat/          # 聊天界面
│   │   ├── contact/       # 联系人界面
│   │   ├── message/       # 消息相关
│   │   └── theme/         # 应用主题样式
│   ├── viewmodel/         # ViewModel 类
│   └── MainActivity.kt    # 主入口和导航控制
```

## 功能模块

### 1. 用户认证
- **登录**: 用户可以通过输入用户名和密码进行登录
- **注册**: 新用户可以创建账户
- **会话管理**: 支持用户登出操作

相关文件:
- [ui/auth/LoginScreen.kt](src/main/java/com/qaq/first/ui/auth/LoginScreen.kt)
- [ui/auth/RegisterScreen.kt](src/main/java/com/qaq/first/ui/auth/RegisterScreen.kt)
- [viewmodel/AuthViewModel.kt](src/main/java/com/qaq/first/viewmodel/AuthViewModel.kt)

### 2. 联系人管理
- 显示所有用户作为联系人列表
- 显示每个联系人的最后一条消息预览
- 显示未读消息计数

相关文件:
- [ui/contact/ContactsScreen.kt](src/main/java/com/qaq/first/ui/contact/ContactsScreen.kt)
- [ui/contact/viewmodel/ContactsViewModel.kt](src/main/java/com/qaq/first/ui/contact/viewmodel/ContactsViewModel.kt)

### 3. 实时聊天
- 与选定联系人进行实时文本消息交流
- 消息状态跟踪（已发送、已送达、已读）
- 个性化用户头像显示

相关文件:
- [ui/chat/ChatScreen.kt](src/main/java/com/qaq/first/ui/chat/ChatScreen.kt)
- [viewmodel/MessageViewModel.kt](src/main/java/com/qaq/first/viewmodel/MessageViewModel.kt)

### 4. 数据持久化
- 使用 Room 数据库存储用户和消息数据
- 应用启动时从后端同步初始数据

相关文件:
- [data/User.kt](src/main/java/com/qaq/first/data/User.kt)
- [data/Message.kt](src/main/java/com/qaq/first/data/Message.kt)
- [data/UserDatabase.kt](src/main/java/com/qaq/first/data/UserDatabase.kt)

### 5. 网络通信
- 通过 WebSocket 与后端实现实时双向通信
- 启动时从后端获取初始用户和消息数据

相关文件:
- [network/WebSocketManager.kt](src/main/java/com/qaq/first/network/WebSocketManager.kt)
- [network/WebSocketClient.kt](src/main/java/com/qaq/first/network/WebSocketClient.kt)
- [repository/UserRepository.kt](src/main/java/com/qaq/first/repository/UserRepository.kt)
- [repository/MessageRepository.kt](src/main/java/com/qaq/first/repository/MessageRepository.kt)

## 核心特性

### 实时通信
应用通过 WebSocket 与后端建立持久连接，实现消息的实时发送和接收。当用户发送消息时，消息立即通过 WebSocket 发送到服务器，同时也会保存在本地数据库中。

### 数据同步
应用启动时会从后端同步用户和消息数据到本地数据库，确保本地数据与服务器保持一致。

### 消息状态追踪
每条消息都有详细的状态信息：
- SENT（已发送）：消息已经发送但服务器尚未确认
- DELIVERED（已送达）：服务器已确认接收消息
- READ（已读）：接收方已阅读消息

### 用户体验优化
- 个性化的用户头像（基于用户名生成的颜色）
- 消息时间戳显示
- 未读消息计数提示
- Material Design 3 设计风格

## 界面导航

应用采用单 Activity 多 Composable 的导航方式：

1. **登录界面** → 注册界面 或 联系人界面
2. **注册界面** → 登录界面
3. **联系人界面** → 聊天界面 或 登录界面（登出）
4. **聊天界面** → 联系人界面（返回）或 登录界面（登出）

## 本地数据库设计

使用 Room 持久化库管理本地数据：

### User 表
- `username`: 用户名（主键）
- `password`: 密码

### Message 表
- `id`: 消息唯一标识（主键）
- `sender`: 发送者用户名
- `receiver`: 接收者用户名
- `content`: 消息内容
- `timestamp`: 时间戳
- `type`: 消息类型（TEXT, IMAGE, AUDIO, VIDEO）
- `status`: 消息状态（SENT, DELIVERED, READ）

## 网络通信协议

应用使用 WebSocket 与后端通信，传输 JSON 格式的数据。

### 消息格式
```json
{
  "id": 123456,
  "sender": "alice",
  "receiver": "bob",
  "content": "Hello Bob!",
  "timestamp": 1640995200000,
  "type": "TEXT",
  "status": "SENT"
}
```

### 特殊消息类型
- AUTH: 用户身份验证消息
- MARK_AS_READ: 标记消息为已读

## 架构设计

应用遵循 MVVM 架构模式，分离关注点：

1. **View 层**: Jetpack Compose UI 组件
2. **ViewModel 层**: 管理 UI 相关的数据和业务逻辑
3. **Repository 层**: 提供统一的数据访问接口
4. **Data 层**: 包含数据模型和数据访问对象
5. **Network 层**: 处理网络通信

这种分层架构使代码更加清晰、可维护，并有利于单元测试。

## 已知限制

1. 当前版本仅支持文本消息，暂不支持图片、音频、视频等多媒体消息
2. 没有实现消息加密功能
3. 用户头像为程序生成，不支持自定义上传
4. 缺少消息撤回、编辑等功能