package com.qaq.im;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import javax.sql.DataSource;
import java.sql.Connection;

@SpringBootTest
public class DatabaseSchemaTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private DataSource dataSource;

    @Test
    public void testDatabaseSchemaCreation() throws Exception {
        // 测试数据库表结构是否正确创建
        try (Connection connection = dataSource.getConnection()) {
            // 执行schema.sql脚本
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("schema.sql"));
            
            // 验证表是否存在
            connection.prepareStatement("SELECT COUNT(*) FROM users").executeQuery();
            connection.prepareStatement("SELECT COUNT(*) FROM messages").executeQuery();
            
            System.out.println("数据库表结构验证通过");
        }
    }
}