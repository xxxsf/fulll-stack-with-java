package com.example.demo.dto; // DTO 包：对外传输的数据结构

import jakarta.validation.constraints.*; // Bean Validation 注解，保障入参合法

/**
 * 用户数据传输对象（DTO）：
 * - 用于 Controller 接收请求体与返回响应体
 * - 与实体分离，便于控制暴露字段与校验策略
 */
public class UserDto {
    private Long id;

    @NotBlank(message = "name不能为空") // 非空
    @Size(max = 100, message = "name长度不能超过100") // 长度限制
    private String name; // 姓名

    @NotBlank(message = "email 不能为空") // 非空
    @Email(message = "email格式错误") // 格式校验
    private String email; // 邮箱

    @Min(value = 0, message = "age必须为非负数") // 最小值
    @Max(value = 150, message = "age过大") // 最大值
    private int age; // 年龄

    @NotBlank(message = "role不能为空") // 非空
    @Size(max = 50, message = "role长度不能超过50") // 长度限制
    private String role; // 角色

    // 以下为标准 Getter/Setter，用于序列化与框架绑定
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}