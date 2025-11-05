package com.example.demo; // 包声明：定义该类所在的包结构

import org.springframework.boot.SpringApplication; // Spring Boot 启动入口类
import org.springframework.boot.autoconfigure.SpringBootApplication; // 组合注解，开启自动配置、组件扫描、配置类功能

/**
 * 应用入口类：
 * - @SpringBootApplication 组合注解，包含：
 *   - @Configuration：将该类作为配置类
 *   - @EnableAutoConfiguration：根据依赖与环境自动配置 Bean
 *   - @ComponentScan：扫描当前包及子包中的组件（Controller/Service/Repository 等）
 */
@SpringBootApplication
public class DemoApplication {

    /**
     * 主方法：Java 程序入口。
     * SpringApplication.run 会：
     * - 启动内嵌的 Tomcat（默认端口 8080）
     * - 初始化 Spring 上下文，加载配置与 Bean
     * - 执行自动配置（如 JPA、Flyway、Actuator 等）
     */
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args); // 触发 Spring Boot 启动流程
    }

}
