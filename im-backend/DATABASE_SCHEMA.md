# 数据库表结构说明

根据Android客户端的Room数据库模型，创建了对应的MySQL数据库表结构。

## 与客户端Room数据库的对应关系

| 客户端(Room) | 服务端(JPA) | 说明 |
|------------|-----------|-----|
| User实体 | User实体 | 用户名为主键 |
| Message实体 | Message实体 | ID为Long类型 |
| MessageType枚举 | MessageType枚举 | 枚举值保持一致 |
| MessageStatus枚举 | MessageStatus枚举 | 枚举值保持一致 |
| Contact数据类 | 未持久化 | 客户端内存中使用 |

## 1. 用户表 (users)

| 字段名 | 类型 | 约束 | 描述 |
|-------|------|-----|-----|
| username | VARCHAR(255) | PRIMARY KEY | 用户名 |
| password | VARCHAR(255) | NOT NULL | 密码 |
| created_at | DATETIME | NULLABLE | 创建时间 |

```sql
CREATE TABLE users (
    username VARCHAR(255) PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    created_at DATETIME NULL
);
```

## 2. 消息表 (messages)

| 字段名 | 类型 | 约束 | 描述 |
|-------|------|-----|-----|
| id | BIGINT | PRIMARY KEY | 消息ID |
| sender | VARCHAR(255) | NOT NULL | 发送者用户名 |
| receiver | VARCHAR(255) | NOT NULL | 接收者用户名 |
| content | TEXT | NOT NULL | 消息内容 |
| timestamp | BIGINT | NULLABLE | 时间戳 |
| type | ENUM | NULLABLE | 消息类型(TEXT, IMAGE, AUDIO, VIDEO) |
| status | ENUM | NULLABLE | 消息状态(SENT, DELIVERED, READ) |

```sql
CREATE TABLE messages (
    id BIGINT PRIMARY KEY,
    sender VARCHAR(255) NOT NULL,
    receiver VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    timestamp BIGINT NULL,
    type ENUM('TEXT', 'IMAGE', 'AUDIO', 'VIDEO') NULL,
    status ENUM('SENT', 'DELIVERED', 'READ') NULL
);
```

## 3. 联系人表 (contacts)

注意：在客户端中，Contact是一个数据类，但在当前实现中并未存储在数据库中。如果需要持久化联系人信息，可以创建以下表：

| 字段名 | 类型 | 约束 | 描述 |
|-------|------|-----|-----|
| id | BIGINT | PRIMARY KEY AUTO_INCREMENT | 主键 |
| owner_username | VARCHAR(255) | NOT NULL | 所有者用户名 |
| contact_username | VARCHAR(255) | NOT NULL | 联系人用户名 |
| display_name | VARCHAR(255) | NULLABLE | 显示名称 |
| avatar_url | VARCHAR(255) | NULLABLE | 头像URL |
| last_seen | BIGINT | NULLABLE | 最后在线时间 |

```sql
CREATE TABLE contacts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    owner_username VARCHAR(255) NOT NULL,
    contact_username VARCHAR(255) NOT NULL,
    display_name VARCHAR(255) NULL,
    avatar_url VARCHAR(255) NULL,
    last_seen BIGINT NULL
);
```

## 索引

为了提高查询效率，建议创建以下索引：

1. 消息表索引：
   ```sql
   CREATE INDEX idx_messages_sender_receiver ON messages(sender, receiver);
   CREATE INDEX idx_messages_receiver_status ON messages(receiver, status);
   CREATE INDEX idx_messages_timestamp ON messages(timestamp);
   ```

2. 联系人表索引：
   ```sql
   CREATE INDEX idx_contacts_owner ON contacts(owner_username);
   CREATE INDEX idx_contacts_contact ON contacts(contact_username);
   ```

## 注意事项

1. 密码在数据库中以BCrypt加密方式存储
2. 时间戳使用Unix时间戳格式（毫秒）
3. 消息ID在客户端使用`System.currentTimeMillis()`生成
4. 所有枚举值均以字符串形式存储
5. 为了与客户端保持一致，在生产环境中应该使用BCrypt加密密码