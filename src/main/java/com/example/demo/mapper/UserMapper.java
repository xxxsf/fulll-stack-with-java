package com.example.demo.mapper; // 映射器：负责 DTO <-> Entity 的互转

import com.example.demo.dto.UserDto; // 数据传输对象
import com.example.demo.entity.User; // JPA 实体

/**
 * 简单的静态映射工具：
 * - 保持控制器与服务层只处理 DTO，不直接暴露实体
 * - 将字段一一复制，避免出现隐式转换问题
 */
public class UserMapper {
    /** 实体 -> DTO 映射 */
    public static UserDto toDto(User user) {
        if (user == null) return null; // 空安全处理
        UserDto dto = new UserDto(); // 创建目标对象
        dto.setId(user.getId()); // 复制主键
        dto.setName(user.getName()); // 复制姓名
        dto.setEmail(user.getEmail()); // 复制邮箱
        dto.setAge(user.getAge()); // 复制年龄
        dto.setRole(user.getRole()); // 复制角色
        return dto;
    }

    /** DTO -> 实体 映射 */
    public static User toEntity(UserDto dto) {
        if (dto == null) return null; // 空安全处理
        User user = new User(); // 创建目标实体
        user.setId(dto.getId()); // 复制主键（更新场景可能用到）
        user.setName(dto.getName()); // 复制姓名
        user.setEmail(dto.getEmail()); // 复制邮箱
        user.setAge(dto.getAge()); // 复制年龄
        user.setRole(dto.getRole()); // 复制角色
        return user;
    }
}