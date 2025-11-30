package com.qaq.im.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EntityScan(basePackages = "com.qaq.im.model")
@EnableJpaRepositories(basePackages = "com.qaq.im.repository")
public class DatabaseConfig {
}