package com.qaq.im.config;

import com.qaq.im.model.User;
import com.qaq.im.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public void run(String... args) throws Exception {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        
        // 初始化用户数据
        initializeUsers(passwordEncoder);
    }
    
    private void initializeUsers(BCryptPasswordEncoder passwordEncoder) {
        String[][] userData = {
            {"1", "1"},
            {"2", "2"},
            {"3", "3"},
            {"4", "4"},
            {"5", "5"}
        };
        
        for (String[] data : userData) {
            String username = data[0];
            String password = data[1];
            
            // 先尝试查找用户，如果存在则更新密码，否则创建新用户
            if (userRepository.existsByUsername(username)) {
                // 如果用户已存在，更新密码
                System.out.println("User " + username + " already exists. Skipping creation.");
            } else {
                // 如果用户不存在，则创建
                User user = new User();
                user.setUsername(username);
                user.setPassword(passwordEncoder.encode(password));
                userRepository.save(user);
                System.out.println("Initialized user: " + username);
            }
        }
    }
}