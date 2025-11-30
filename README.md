# Android 即时通讯应用 (全栈)

这是一个完整的即时通讯应用，包含 Android 前端和 Spring Boot 后端。该应用支持用户注册、登录、联系人管理和实时消息传递功能。

![项目架构图](#)

## 项目概述

本项目是一个全栈即时通讯系统，实现了基本的聊天功能，包括用户认证、联系人管理和实时消息传递。系统采用了现代化的技术栈，前端使用 Kotlin 和 Jetpack Compose，后端使用 Spring Boot 和 MySQL。

## 技术架构

### 整体架构
```
┌─────────────────────┐
│   Android 客户端    │
│  (Kotlin + Compose) │
└─────────┬───────────┘
          │ WebSocket/HTTP
          ▼
┌─────────────────────┐
│     Spring Boot     │
│      后端服务       │
└─────────┬───────────┘
          │
          ▼
┌─────────────────────┐
│      MySQL DB       │
│     (消息存储)      │
└─────────────────────┘
```

### 前端技术栈
- **语言**: Kotlin
- **UI框架**: Jetpack Compose
- **架构模式**: MVVM (Model-View-ViewModel)
- **网络通信**: WebSocket 实时通信
- **本地存储**: Room 数据库
- **异步处理**: Kotlin Coroutines & Flow

### 后端技术栈
- **框架**: Spring Boot 2.7+
- **语言**: Java 8+
- **构建工具**: Maven
- **数据库**: MySQL
- **实时通信**: WebSocket (STOMP)
- **安全**: Spring Security (BCrypt 密码加密)
- **持久化**: JPA/Hibernate

## 项目结构

```
android_project_first/
├── app/                   # Android 前端应用
│   ├── src/main/java/com/qaq/first/
│   │   ├── data/          # 数据模型和数据库访问对象
│   │   ├── network/       # 网络通信相关类
│   │   ├── repository/    # 数据仓库层
│   │   ├── ui/            # UI 层（按功能模块划分）
│   │   ├── viewmodel/     # ViewModel 类
│   │   └── MainActivity.kt # 主入口和导航控制
│   └── README.md          # 前端详细文档
├── im-backend/            # Spring Boot 后端服务
│   ├── src/main/java/com/qaq/im/
│   │   ├── config/        # 配置类
│   │   ├── controller/    # REST 控制器
│   │   ├── model/         # 数据模型
│   │   ├── repository/    # 数据访问层
│   │   ├── service/       # 业务逻辑层
│   │   └── websocket/     # WebSocket 相关类
│   └── README.md          # 后端详细文档
└── README.md              # 项目根目录文档（当前文件）
```

## 核心功能

### 1. 用户认证
- 用户注册和登录
- 会话管理（登录/登出）
- 密码加密存储

### 2. 联系人管理
- 显示所有用户作为联系人列表
- 显示每个联系人的最后一条消息预览
- 显示未读消息计数

### 3. 实时聊天
- 与选定联系人进行实时文本消息交流
- 消息状态跟踪（已发送、已送达、已读）
- 个性化用户头像显示

### 4. 数据同步
- 应用启动时从后端同步初始数据
- 本地数据库与服务器数据保持一致
- 实时消息推送与接收

## 工作流程

1. **应用启动**：Android 应用启动时从后端同步用户和消息数据
2. **用户认证**：用户登录或注册后建立 WebSocket 连接
3. **联系人浏览**：显示所有用户及其最新消息状态
4. **消息发送**：通过 WebSocket 实时发送消息给接收者
5. **消息接收**：实时接收来自其他用户的消息
6. **状态更新**：消息状态（已送达、已读）实时更新

## 部署说明

### 后端部署
1. 确保已安装 Java 8+ 和 MySQL
2. 创建数据库 `im_db`
3. 修改 [im-backend/src/main/resources/application.properties](im-backend/src/main/resources/application.properties) 中的数据库连接信息
4. 构建项目：
   ```bash
   cd im-backend
   mvn clean package
   ```
5. 运行项目：
   ```bash
   java -jar target/im-0.0.1-SNAPSHOT.jar
   ```

### 前端部署
1. 使用 Android Studio 打开项目
2. 确保后端服务已运行
3. 修改网络配置以匹配后端地址（如果需要）
4. 构建并运行 Android 应用

## API 接口

### REST API
后端提供以下 RESTful API 接口：

#### 用户相关
- `POST /api/users/register` - 用户注册
- `POST /api/users/login` - 用户登录
- `GET /api/users/{username}` - 获取用户信息
- `GET /api/users/all` - 获取所有用户

#### 消息相关
- `POST /api/messages/send` - 发送消息
- `GET /api/messages/between` - 获取两个用户间的消息
- `GET /api/messages/undelivered/{username}` - 获取用户未送达的消息
- `PUT /api/messages/{id}/delivered` - 标记消息为已送达
- `PUT /api/messages/{id}/read` - 标记消息为已读
- `GET /api/messages/all` - 获取所有消息

### WebSocket 端点
- `/ws` - WebSocket 连接端点
- `/app/chat` - 发送聊天消息
- `/app/markAsRead` - 标记消息为已读
- `/user/queue/messages` - 接收消息队列
- `/user/queue/readReceipt` - 接收已读回执队列

## 数据库设计

### 用户表 (users)
| 字段 | 类型 | 描述 |
|------|------|------|
| username | VARCHAR(255) | 用户名（主键） |
| password | VARCHAR(255) | 加密后的密码 |
| created_at | DATETIME | 创建时间 |

### 消息表 (messages)
| 字段 | 类型 | 描述 |
|------|------|------|
| id | BIGINT | 消息ID（主键） |
| sender | VARCHAR(255) | 发送者 |
| receiver | VARCHAR(255) | 接收者 |
| content | TEXT | 消息内容 |
| timestamp | BIGINT | 时间戳 |
| type | VARCHAR(10) | 消息类型（TEXT, IMAGE, AUDIO, VIDEO） |
| status | VARCHAR(10) | 消息状态（SENT, DELIVERED, READ） |

## 实时通信机制

系统通过 WebSocket 实现实时通信：

1. 客户端连接到 WebSocket 端点 `/ws`
2. 客户端订阅 `/user/queue/messages` 队列接收消息
3. 客户端订阅 `/user/queue/readReceipt` 队列接收已读回执
4. 发送消息到 `/app/chat` 端点
5. 服务端将消息保存到数据库并推送给接收者
6. 接收者收到消息后发送已读确认到 `/app/markAsRead` 端点
7. 服务端更新消息状态并通知发送者

## 初始化数据

应用启动时会自动创建以下测试用户：

| 用户名 | 密码 |
|--------|------|
| 1 | 1 |
| 2 | 2 |
| 3 | 3 |
| 4 | 4 |
| 5 | 5 |

## 详细文档

有关更详细的文档，请参阅：

- [前端详细文档](app/README.md) - Android 应用的详细说明
- [后端详细文档](im-backend/README.md) - Spring Boot 服务的详细说明

## 已知限制

1. 当前版本仅支持文本消息，暂不支持图片、音频、视频等多媒体消息
2. 没有实现消息加密功能
3. 用户头像为程序生成，不支持自定义上传
4. 缺少消息撤回、编辑等功能
5. 没有实现群聊功能

## 未来改进计划

1. 支持多媒体消息（图片、音频、视频）
2. 实现端到端加密
3. 添加消息撤回和编辑功能
4. 实现群聊功能
5. 添加消息搜索功能
6. 支持消息云同步