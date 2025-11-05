package com.example.demo.entity; // 实体包：定义与数据库表映射的持久化对象

import jakarta.persistence.Entity; // 声明为 JPA 实体
import jakarta.persistence.GeneratedValue; // 主键生成方式注解
import jakarta.persistence.GenerationType; // 主键生成策略枚举
import jakarta.persistence.Id; // 标记主键字段
import jakarta.persistence.Table; // 指定表名
import jakarta.validation.constraints.*; // Bean Validation 校验注解集合

@Entity // 该类对应一张数据库表
@Table(name = "users") // 指定映射到 users 表
public class User {
    
    @Id // 指定主键
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 使用数据库自增主键
    private Long id; // 用户主键 ID
    
    @NotBlank(message = "name不能为空") // 非空校验
    @Size(max = 100, message = "name长度不能超过100") // 长度校验
    private String name; // 用户姓名

    @Min(value = 0, message = "age必须为非负数") // 最小值校验
    @Max(value = 150, message = "age过大") // 最大值校验
    private int age; // 用户年龄

    @NotBlank(message = "role不能为空") // 非空校验
    @Size(max = 50, message = "role长度不能超过50") // 长度校验
    private String role; // 用户角色（如 ADMIN/USER）

    @NotBlank(message = "email 不能为空") // 非空校验
    @Email(message = "email 格式错误") // 格式校验
    private String email; // 用户邮箱
    
    // Getters and Setters：JavaBean 规范方法，供框架/序列化调用
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
    
    public int getAge() {
        return age;
    }
    
    public void setAge(int age) {
        this.age = age;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
}