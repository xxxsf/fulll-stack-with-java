package com.example.demo.config; // 数据库迁移配置：修复并执行 Flyway 迁移

import org.flywaydb.core.Flyway; // Flyway 核心类
import org.springframework.context.annotation.Bean; // 注入 Bean
import org.springframework.context.annotation.Configuration; // 声明配置类
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy; // 自定义迁移策略接口

@Configuration // 让 Spring 识别为配置类
public class FlywayConfig {
    @Bean
    public FlywayMigrationStrategy flywayMigrationStrategy() {
        return flyway -> {
            // 先尝试修复失败的迁移记录，避免校验阶段报错阻塞启动
            try {
                flyway.repair();
            } catch (Exception ignored) {
                // 如果 repair 不需要或失败，忽略异常并继续迁移
            }
            flyway.migrate(); // 执行数据库迁移脚本（V1/V2/...）
        };
    }
}