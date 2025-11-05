package com.example.demo.config; // Web 配置包：提供 MVC 相关的全局配置

import org.springframework.context.annotation.Configuration; // 声明配置类
import org.springframework.web.servlet.config.annotation.CorsRegistry; // CORS 注册器
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer; // MVC 配置扩展接口

// 全局 CORS 配置，允许前端跨域请求（开发环境）
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**") // 允许 /api/** 路径的跨域
                .allowedOrigins("http://localhost:3000") // 允许的前端来源（Next.js 默认 3000 端口）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // 允许的 HTTP 方法
                .allowCredentials(true); // 允许携带 Cookie 等凭证
    }
}