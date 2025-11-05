package com.example.demo.service; // 服务层：承载业务逻辑与数据访问编排

import com.example.demo.dto.UserDto; // 请求/响应 DTO
import com.example.demo.entity.User; // JPA 实体
import com.example.demo.mapper.UserMapper; // DTO 与实体互转工具
import com.example.demo.repository.UserRepository; // JPA 仓库，封装 CRUD
import org.springframework.beans.factory.annotation.Autowired; // 依赖注入
import org.springframework.data.domain.Page; // 分页结果
import org.springframework.data.domain.Pageable; // 分页参数
import org.springframework.stereotype.Service; // 声明服务组件

import java.util.Optional; // Optional：避免返回 null 的语义化封装

@Service // 交给 Spring 管理的服务类
public class UserService {

    @Autowired
    private UserRepository userRepository; // 注入 JPA 仓库，实现数据持久化操作

    /**
     * 分页获取用户列表。
     * - 使用 JPA 的 findAll(Pageable) 获取实体分页
     * - 通过 Page#map 将实体转换为 DTO，保持层间隔离
     */
    public Page<UserDto> findAll(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable); // 从数据库读取分页数据
        return page.map(UserMapper::toDto); // 映射为 DTO 分页
    }

    /** 根据主键查询用户，存在则返回 DTO，否则返回空 Optional */
    public Optional<UserDto> findById(Long id) {
        return userRepository.findById(id).map(UserMapper::toDto);
    }

    /**
     * 新建用户：
     * - 将 DTO 转为实体
     * - 调用仓库保存（写入数据库）
     * - 将保存后的实体转回 DTO 返回
     */
    public UserDto save(UserDto dto) {
        User user = UserMapper.toEntity(dto); // DTO -> 实体
        System.out.println("准备保存用户: " + dto); // 简单调试输出（生产环境建议使用日志）
        User saved = userRepository.save(user); // 持久化保存
        System.out.println("用户保存成功: " + saved);
        return UserMapper.toDto(saved); // 实体 -> DTO
    }

    /**
     * 更新用户：
     * - 先查出要更新的实体
     * - 逐字段覆盖（保持显式赋值，避免遗漏）
     * - 保存后转换为 DTO 返回
     */
    public Optional<UserDto> update(Long id, UserDto payload) {
        return userRepository.findById(id).map(existing -> {
            existing.setName(payload.getName()); // 更新姓名
            existing.setEmail(payload.getEmail()); // 更新邮箱
            existing.setAge(payload.getAge()); // 更新年龄
            existing.setRole(payload.getRole()); // 更新角色
            User updated = userRepository.save(existing); // 持久化更新
            return UserMapper.toDto(updated); // 返回 DTO
        });
    }

    /** 删除用户：存在则删除返回 true；不存在返回 false */
    public boolean deleteById(Long id) {
        if (userRepository.existsById(id)) { // 先判断是否存在，避免异常
            userRepository.deleteById(id); // 执行删除
            return true;
        }
        return false; // 未找到则返回 false
    }
}