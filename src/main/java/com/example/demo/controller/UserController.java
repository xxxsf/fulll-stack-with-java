// 包声明，用于指定当前类所属的包（命名空间）
package com.example.demo.controller; // 控制器包：对外提供 HTTP 接口

import com.example.demo.dto.UserDto; // 传输对象，用于请求与响应
import com.example.demo.service.UserService; // 业务服务层，处理核心逻辑
import jakarta.validation.Valid; // 参数校验注解，触发 Bean Validation
import org.springframework.beans.factory.annotation.Autowired; // 自动注入依赖
import org.springframework.data.domain.Page; // 分页结果类型
import org.springframework.data.domain.PageRequest; // 创建分页请求
import org.springframework.data.domain.Pageable; // 分页与排序参数封装
import org.springframework.data.domain.Sort; // 排序
import org.springframework.http.ResponseEntity; // 统一构造 HTTP 响应
import org.springframework.web.bind.annotation.*; // Web 注解集合（RestController、RequestMapping 等）

@RestController // 声明 REST 控制器，返回 JSON
@RequestMapping("/api/users") // 统一前缀，所有用户相关接口路径开头均为 /api/users
public class UserController {

    @Autowired
    private UserService userService; // 注入用户服务，用于操作业务逻辑

    @GetMapping // GET /api/users
    /**
     * 分页获取所有用户列表。
     * - 请求参数：
     *   - page：页码（默认 0）
     *   - size：每页数量（默认 20）
     *   - sort：排序（格式：字段,方向；默认 id,asc）
     * - 返回：Page<UserDto>（包含分页元信息与数据内容）
     */
    public ResponseEntity<Page<UserDto>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,asc") String sort
    ) {
        String[] sortParts = sort.split(","); // 将排序字符串按逗号拆分为 [字段,方向]
        Sort.Direction dir = sortParts.length > 1 && "desc".equalsIgnoreCase(sortParts[1])
                ? Sort.Direction.DESC // 若方向为 desc 则降序
                : Sort.Direction.ASC; // 否则默认升序
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sortParts[0])); // 构造分页与排序请求
        Page<UserDto> users = userService.findAll(pageable); // 调用服务层获取分页数据
        return ResponseEntity.ok(users); // 200 OK 返回分页结果
    }

    @GetMapping("/{id}") // GET /api/users/{id}
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        // 根据 id 查询，若存在则返回 200 + 数据，不存在返回 404
        return userService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping // POST /api/users
    public ResponseEntity<UserDto> addUser(@Valid @RequestBody UserDto user) {
        // @Valid 触发字段校验（如 email 格式、name 非空等）
        UserDto created = userService.save(user); // 保存并返回创建后的对象
        return ResponseEntity.status(201).body(created); // 201 Created + 新建资源
    }

    @PutMapping("/{id}") // PUT /api/users/{id}
    public ResponseEntity<UserDto> updateUser(@PathVariable Long id, @Valid @RequestBody UserDto user) {
        // 若更新目标存在则返回 200 + 更新后对象；不存在返回 404
        return userService.update(id, user)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}") // DELETE /api/users/{id}
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        boolean deleted = userService.deleteById(id); // 删除成功返回 true
        if (deleted) return ResponseEntity.noContent().build(); // 204 No Content
        return ResponseEntity.notFound().build(); // 404 Not Found
    }
}