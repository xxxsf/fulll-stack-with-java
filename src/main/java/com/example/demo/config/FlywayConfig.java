package com.example.demo.config;

import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;

@Configuration
public class FlywayConfig {
    @Bean
    public FlywayMigrationStrategy flywayMigrationStrategy() {
        return flyway -> {
            // 修复失败的迁移记录后再执行迁移
            try {
                flyway.repair();
            } catch (Exception ignored) {
                // 如果 repair 不需要或失败，继续尝试迁移
            }
            flyway.migrate();
        };
    }
}