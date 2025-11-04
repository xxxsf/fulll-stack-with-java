package com.example.demo.dto;

import jakarta.validation.constraints.*;

public class UserDto {
    private Long id;

    @NotBlank(message = "name不能为空")
    @Size(max = 100, message = "name长度不能超过100")
    private String name;

    @NotBlank(message = "email 不能为空")
    @Email(message = "email格式错误")
    private String email;

    @Min(value = 0, message = "age必须为非负数")
    @Max(value = 150, message = "age过大")
    private int age;

    @NotBlank(message = "role不能为空")
    @Size(max = 50, message = "role长度不能超过50")
    private String role;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email;}
    public void setEmail(String email) { this.email = email; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}