package com.example.demo.repository; // 仓库层：与数据库进行 CRUD 交互

import org.springframework.data.jpa.repository.JpaRepository; // Spring Data JPA 通用接口
import com.example.demo.entity.User; // 目标实体类型

/**
 * 用户仓库接口：
 * - 继承 JpaRepository，自动获得常用的 CRUD 方法：
 *   - save, findById, findAll(Pageable), deleteById, existsById 等
 * - 泛型参数 <User, Long> 表示操作 User 实体，主键类型为 Long。
 */
public interface UserRepository extends JpaRepository<User, Long> {
    // 可在此扩展自定义查询方法，如：Optional<User> findByEmail(String email);
}