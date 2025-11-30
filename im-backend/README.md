# IM Backend (即时通讯后端)

这是一个基于 Spring Boot 构建的即时通讯后端服务，提供用户管理、消息处理和实时通信功能。该服务通过 WebSocket 实现实时消息传递，并通过 REST API 提供用户和消息相关的操作。

## 技术栈

- **框架**: Spring Boot 2.7+
- **语言**: Java 8+
- **构建工具**: Maven
- **数据库**: MySQL
- **实时通信**: WebSocket (STOMP)
- **安全**: Spring Security (BCrypt 密码加密)
- **持久化**: JPA/Hibernate
- **其他**: Lombok

## 项目结构

```
im-backend/
├── src/main/java/com/qaq/im/
│   ├── config/              # 配置类
│   ├── controller/          # REST 控制器
│   ├── exception/           # 异常处理
│   ├── model/               # 数据模型
│   ├── repository/          # 数据访问层
│   ├── service/             # 业务逻辑层
│   ├── websocket/           # WebSocket 相关类
│   └── ImApplication.java   # 应用启动类
└── src/main/resources/
    ├── application.properties # 应用配置
    └── schema.sql            # 数据库初始化脚本
```

## 功能模块

### 1. 用户管理
- 用户注册和登录
- 用户认证和密码加密
- 用户信息查询
- 获取所有用户列表

相关文件:
- [controller/UserController.java](src/main/java/com/qaq/im/controller/UserController.java)
- [service/UserService.java](src/main/java/com/qaq/im/service/UserService.java)
- [model/User.java](src/main/java/com/qaq/im/model/User.java)
- [repository/UserRepository.java](src/main/java/com/qaq/im/repository/UserRepository.java)

### 2. 消息管理
- 发送消息
- 查询用户间的历史消息
- 获取未送达的消息
- 更新消息状态（已送达、已读）
- 获取所有消息

相关文件:
- [controller/MessageController.java](src/main/java/com/qaq/im/controller/MessageController.java)
- [service/MessageService.java](src/main/java/com/qaq/im/service/MessageService.java)
- [model/Message.java](src/main/java/com/qaq/im/model/Message.java)
- [model/MessageType.java](src/main/java/com/qaq/im/model/MessageType.java)
- [model/MessageStatus.java](src/main/java/com/qaq/im/model/MessageStatus.java)
- [repository/MessageRepository.java](src/main/java/com/qaq/im/repository/MessageRepository.java)

### 3. 实时通信 (WebSocket)
- WebSocket 连接管理
- 实时消息推送
- 用户在线状态跟踪
- 消息已读回执

相关文件:
- [config/WebSocketConfig.java](src/main/java/com/qaq/im/config/WebSocketConfig.java)
- [websocket/WebSocketChatController.java](src/main/java/com/qaq/im/websocket/WebSocketChatController.java)
- [websocket/UserStatusService.java](src/main/java/com/qaq/im/websocket/UserStatusService.java)
- [websocket/WebSocketEventListener.java](src/main/java/com/qaq/im/websocket/WebSocketEventListener.java)

### 4. 配置管理
- 数据库配置
- WebSocket 配置
- 安全配置
- 数据初始化

相关文件:
- [config/DataInitializer.java](src/main/java/com/qaq/im/config/DataInitializer.java)
- [config/DatabaseConfig.java](src/main/java/com/qaq/im/config/DatabaseConfig.java)
- [config/SecurityConfig.java](src/main/java/com/qaq/im/config/SecurityConfig.java)
- [config/WebSocketConfig.java](src/main/java/com/qaq/im/config/WebSocketConfig.java)

## API 接口

### 用户相关接口

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | `/api/users/register` | 用户注册 |
| POST | `/api/users/login` | 用户登录 |
| GET | `/api/users/{username}` | 获取用户信息 |
| GET | `/api/users/all` | 获取所有用户 |

### 消息相关接口

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | `/api/messages/send` | 发送消息 |
| GET | `/api/messages/between` | 获取两个用户间的消息 |
| GET | `/api/messages/undelivered/{username}` | 获取用户未送达的消息 |
| PUT | `/api/messages/{id}/delivered` | 标记消息为已送达 |
| PUT | `/api/messages/{id}/read` | 标记消息为已读 |
| GET | `/api/messages/all` | 获取所有消息 |

### WebSocket 端点

| 端点 | 描述 |
|------|------|
| `/ws` | WebSocket 连接端点 |
| `/app/chat` | 发送聊天消息 |
| `/app/markAsRead` | 标记消息为已读 |
| `/user/queue/messages` | 接收消息队列 |
| `/user/queue/readReceipt` | 接收已读回执队列 |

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

## 配置说明

在 [application.properties](src/main/resources/application.properties) 文件中配置以下参数：

```properties
# 服务器端口
server.port=8080

# MySQL 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/im_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=123456
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA 配置
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

## 部署说明

1. 确保已安装 Java 8+ 和 MySQL
2. 创建数据库 `im_db`
3. 修改 [application.properties](src/main/resources/application.properties) 中的数据库连接信息
4. 构建项目：
   ```bash
   mvn clean package
   ```
5. 运行项目：
   ```bash
   java -jar target/im-0.0.1-SNAPSHOT.jar
   ```

## 初始化数据

应用启动时会自动创建以下测试用户：

| 用户名 | 密码 |
|--------|------|
| 1 | 1 |
| 2 | 2 |
| 3 | 3 |
| 4 | 4 |
| 5 | 5 |

## 实时通信流程

1. 客户端连接到 WebSocket 端点 `/ws`
2. 客户端订阅 `/user/queue/messages` 队列接收消息
3. 客户端订阅 `/user/queue/readReceipt` 队列接收已读回执
4. 发送消息到 `/app/chat` 端点
5. 服务端将消息保存到数据库并推送给接收者
6. 接收者收到消息后发送已读确认到 `/app/markAsRead` 端点
7. 服务端更新消息状态并通知发送者

## 架构设计

后端采用分层架构设计：

1. **Controller 层**: 处理 HTTP 请求和 WebSocket 消息
2. **Service 层**: 实现业务逻辑
3. **Repository 层**: 数据访问接口
4. **Model 层**: 数据模型定义
5. **Config 层**: 应用配置
6. **WebSocket 层**: 实时通信处理

这种分层架构使代码结构清晰，便于维护和扩展。