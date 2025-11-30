# 即时通讯项目使用指南

本文档旨在帮助开发者和用户更好地理解、构建和使用本即时通讯项目。本文档涵盖了从项目设置到功能使用的全面指导。

## 目录

1. [项目简介](#项目简介)
2. [环境要求](#环境要求)
3. [项目设置](#项目设置)
4. [构建与运行](#构建与运行)
5. [功能使用指南](#功能使用指南)
6. [代码结构解析](#代码结构解析)
7. [常见问题解答](#常见问题解答)

## 项目简介

本项目是一个完整的即时通讯解决方案，包含 Android 客户端和 Spring Boot 后端服务。它提供了用户注册、登录、联系人管理和实时消息传递等核心功能。

### 主要特性

- 实时消息传递（基于 WebSocket）
- 用户认证和会话管理
- 联系人列表和状态显示
- 消息状态跟踪（已发送、已送达、已读）
- 本地数据存储（Room 数据库）
- 现代化 UI（Jetpack Compose）

## 环境要求

### 开发环境

#### 后端服务
- Java 8 或更高版本
- MySQL 5.7 或更高版本
- Maven 3.6 或更高版本
- IDE（推荐 IntelliJ IDEA 或 Eclipse）

#### Android 客户端
- Android Studio Flamingo 或更高版本
- Android SDK API Level 21 或更高版本
- Kotlin 1.8 或更高版本

### 运行环境
- 支持 Android 5.0 (API Level 21) 或更高版本的设备
- 可访问的 MySQL 数据库服务器
- 网络连接

## 项目设置

### 后端服务设置

1. **数据库配置**
   - 安装并启动 MySQL 服务器
   - 创建数据库：
     ```sql
     CREATE DATABASE im_db;
     ```
   - 在 `im-backend/src/main/resources/application.properties` 中配置数据库连接：
     ```properties
     spring.datasource.url=jdbc:mysql://localhost:3306/im_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
     spring.datasource.username=your_username
     spring.datasource.password=your_password
     ```

2. **项目导入**
   - 使用 IntelliJ IDEA 打开 `im-backend` 目录
   - 等待 Maven 自动下载依赖项
   - 确保项目正确构建无错误

### Android 客户端设置

1. **项目导入**
   - 使用 Android Studio 打开项目根目录
   - 等待 Gradle 同步完成
   - 确保所有依赖项正确下载

2. **网络配置**
   - 如果后端服务不在本地运行，需要修改 WebSocket 地址
   - 在 `app/src/main/java/com/qaq/first/network/WebSocketClient.kt` 中找到以下代码：
     ```kotlin
     val request = Request.Builder()
         .url("ws://10.0.2.2:8080/ws") // Android emulator localhost
         .build()
     ```
   - 根据实际情况修改 URL 地址

## 构建与运行

### 后端服务构建与运行

1. **命令行方式**
   ```bash
   cd im-backend
   mvn clean package
   java -jar target/im-0.0.1-SNAPSHOT.jar
   ```

2. **IDE 方式**
   - 在 IntelliJ IDEA 中打开项目
   - 运行 `ImApplication.java` 中的 `main` 方法

### Android 客户端构建与运行

1. **Android Studio 方式**
   - 在 Android Studio 中打开项目
   - 选择目标设备（真机或模拟器）
   - 点击 Run 按钮或按 Shift+F10

2. **命令行方式**
   ```bash
   ./gradlew assembleDebug
   ```

## 功能使用指南

### 用户认证流程

1. **注册新用户**
   - 启动应用后进入登录界面
   - 点击"没有账户？去注册"按钮
   - 输入用户名和密码进行注册
   - 注册成功后自动跳转到联系人界面

2. **用户登录**
   - 在登录界面输入已注册的用户名和密码
   - 点击"登录"按钮
   - 登录成功后进入联系人界面

### 联系人管理

- 登录后自动进入联系人界面
- 界面显示所有已注册用户
- 每个联系人显示最后一条消息预览
- 未读消息会显示未读计数

### 实时聊天

1. **发起聊天**
   - 在联系人界面点击任一联系人
   - 进入与该联系人的聊天界面

2. **发送消息**
   - 在聊天界面底部输入框输入消息
   - 点击发送按钮或按回车键发送
   - 发送的消息会显示在右侧，接收的消息显示在左侧

3. **消息状态**
   - 已发送：消息已发送到服务器
   - 已送达：消息已送达接收方
   - 已读：接收方已阅读消息

### 用户登出

- 在联系人界面或聊天界面点击右上角的退出图标
- 确认登出后会返回登录界面

## 代码结构解析

### Android 客户端

```
app/src/main/java/com/qaq/first/
├── data/                  # 数据模型和数据库访问对象
│   ├── Contact.kt         # 联系人数据模型
│   ├── Message.kt         # 消息数据模型
│   ├── User.kt            # 用户数据模型
│   ├── UserDao.kt         # 用户数据访问对象
│   ├── MessageDao.kt      # 消息数据访问对象
│   └── UserDatabase.kt    # Room 数据库实例
├── network/               # 网络通信相关类
│   ├── WebSocketClient.kt # WebSocket 客户端实现
│   ├── WebSocketManager.kt # WebSocket 管理器
│   └── ApiService.kt      # REST API 接口
├── repository/            # 数据仓库层
│   ├── UserRepository.kt  # 用户数据仓库
│   └── MessageRepository.kt # 消息数据仓库
├── ui/                    # UI 层（按功能模块划分）
│   ├── auth/              # 认证相关界面
│   ├── chat/              # 聊天界面
│   ├── contact/           # 联系人界面
│   └── theme/             # 应用主题样式
├── viewmodel/             # ViewModel 类
│   ├── AuthViewModel.kt   # 认证相关 ViewModel
│   └── MessageViewModel.kt # 消息相关 ViewModel
└── MainActivity.kt        # 主入口和导航控制
```

### Spring Boot 后端

```
im-backend/src/main/java/com/qaq/im/
├── config/                # 配置类
│   ├── DataInitializer.java # 数据初始化器
│   ├── WebSocketConfig.java # WebSocket 配置
│   └── SecurityConfig.java  # 安全配置
├── controller/            # REST 控制器
│   ├── UserController.java   # 用户控制器
│   └── MessageController.java # 消息控制器
├── model/                 # 数据模型
│   ├── User.java          # 用户模型
│   ├── Message.java       # 消息模型
│   ├── MessageType.java    # 消息类型枚举
│   └── MessageStatus.java  # 消息状态枚举
├── repository/            # 数据访问层
│   ├── UserRepository.java   # 用户数据访问
│   └── MessageRepository.java # 消息数据访问
├── service/               # 业务逻辑层
│   ├── UserService.java      # 用户服务
│   └── MessageService.java   # 消息服务
├── websocket/             # WebSocket 相关类
│   ├── WebSocketChatController.java # WebSocket 消息控制器
│   ├── UserStatusService.java       # 用户状态服务
│   └── WebSocketEventListener.java  # WebSocket 事件监听器
└── ImApplication.java     # 应用启动类
```

## 常见问题解答

### 1. 无法连接到后端服务

**问题描述**: Android 应用无法连接到后端服务。

**解决方案**:
- 检查后端服务是否正常运行
- 确认网络连接正常
- 检查防火墙设置
- 确认 Android 设备/模拟器可以访问后端服务地址
- 如果使用模拟器，确保使用正确的 IP 地址（通常为 10.0.2.2）

### 2. 数据库连接失败

**问题描述**: 后端服务启动时报数据库连接错误。

**解决方案**:
- 检查 MySQL 服务是否启动
- 确认数据库用户名和密码正确
- 确认数据库 `im_db` 已创建
- 检查 `application.properties` 中的数据库配置

### 3. 用户无法登录

**问题描述**: 输入正确的用户名和密码但仍无法登录。

**解决方案**:
- 检查后端服务是否正常运行
- 确认网络连接正常
- 检查是否存在该用户（可通过数据库查询确认）
- 确认密码正确（注意大小写）

### 4. 消息无法发送

**问题描述**: 可以正常登录但无法发送消息。

**解决方案**:
- 检查 WebSocket 连接是否正常
- 确认后端 WebSocket 服务正常运行
- 查看日志确认是否有错误信息
- 检查网络连接

### 5. 消息状态不更新

**问题描述**: 消息状态一直显示为"已发送"，不更新为"已送达"或"已读"。

**解决方案**:
- 确认接收方在线
- 检查 WebSocket 连接是否正常
- 查看后端服务日志确认消息处理流程

## 贡献指南

如果您希望为此项目做出贡献，请遵循以下步骤：

1. Fork 此仓库：访问 [Gitee 仓库地址](https://gitee.com/kwysdsny/android_first.git) 并 Fork 项目
2. 克隆您的 Fork 到本地：
   ```bash
   git clone https://gitee.com/your_username/android_first.git
   ```
3. 创建功能分支：
   ```bash
   git checkout -b feature/AmazingFeature
   ```
4. 提交更改：
   ```bash
   git commit -m 'Add some AmazingFeature'
   ```
5. 推送到分支：
   ```bash
   git push origin feature/AmazingFeature
   ```
6. 在 Gitee 上开启 Pull Request

## 许可证

本项目仅供学习和参考使用。

## 联系方式

如有任何问题或建议，请通过以下方式联系我们：

- 提交 Issue
- 发送邮件至项目维护者 2578632377@qq.com

---

*感谢您使用本即时通讯项目！*