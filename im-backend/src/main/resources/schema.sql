-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(255) PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    created_at DATETIME NULL
);

-- 创建消息表
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT PRIMARY KEY,
    sender VARCHAR(255) NOT NULL,
    receiver VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    timestamp BIGINT NULL,
    type VARCHAR(10) NULL,
    status VARCHAR(10) NULL
);

-- 创建索引以提高查询性能
-- 注意：如果索引已存在，需要先删除再创建
-- CREATE INDEX idx_messages_sender_receiver ON messages(sender, receiver);
-- CREATE INDEX idx_messages_receiver_status ON messages(receiver, status);
-- CREATE INDEX idx_messages_timestamp ON messages(timestamp);