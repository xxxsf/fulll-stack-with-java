# 给已有接口新增字段操作手册（以 `email` 为例）

## 目的
- 为已有系统在数据库、后端 API、前端界面与请求中新增字段提供一步步操作指南，确保兼容历史数据与平滑上线。

## 适用场景
- 已上线或已有数据的系统，需要无破坏地新增字段（如给 `users` 表新增 `email`）。
- 技术栈：Spring Boot + Flyway + MySQL + Next.js。

## 前置准备
- 数据库：确认能访问目标库（示例为 `demo`）。
- 迁移管理：项目已启用 Flyway，迁移脚本位于 `src/main/resources/db/migration/`。
- 后端：Spring Boot，实体/DTO/Mapper/Service/Controller 层结构清晰。
- 前端：Next.js，代理 `/api/*` 到后端已配置在 `frontend/next.config.js`。
- Git：忽略构建产物，避免将 `frontend/.next/` 等临时文件提交到版本库。

## 总体流程
1) 数据库层：新增迁移脚本（不要改老脚本），保证老数据平滑过渡。
2) 后端层：更新实体与 DTO、映射与服务逻辑、控制器契约与文档。
3) 前端层：更新请求负载与展示逻辑，保持与后端契约一致。
4) 验证层：运行迁移，查看表结构，调用 API，检查前端显示。
5) 清理与提交：仅提交必要改动，排除构建产物与临时文件。

## 数据库迁移
### 原则
- 用新的版本号（例如 `V2__add_email_to_users.sql`），不要改动 `V1__init.sql`。
- 先以可空列上线并填充历史数据，再改为非空或加约束，降低失败风险。
- 考虑 MySQL 版本兼容性，不使用不支持的语法（如部分版本不支持 `ALTER TABLE ... ADD COLUMN IF NOT EXISTS`）。

### 示例：`src/main/resources/db/migration/V2__add_email_to_users.sql`
```sql
-- 兼容旧版本 MySQL：仅当不存在时添加列（不使用 IF NOT EXISTS）
SET @col_exists := (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'users'
    AND COLUMN_NAME = 'email'
);

SET @ddl := IF(@col_exists = 0,
  'ALTER TABLE users ADD COLUMN email VARCHAR(255) NULL',
  'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 为历史行填充占位值（可按实际规则生成）
UPDATE users SET email = CONCAT(name, '@example.local') WHERE email IS NULL;

-- 设置为非空约束（确保已填充数据后再执行）
ALTER TABLE users MODIFY COLUMN email VARCHAR(255) NOT NULL;

-- 可选：唯一约束（如业务需要唯一邮箱），建议新开 V3 脚本
-- ALTER TABLE users ADD UNIQUE KEY uk_users_email (email);
```

### 迁移失败修复（Flyway）
- 若迁移因语法或环境失败，Flyway 会记录失败状态，之后校验时报错。
- 处理方式：执行 `flyway.repair` 清除失败记录，再重试迁移。
- 代码策略（可选）：新增一个 `FlywayMigrationStrategy`，启动时先 `repair()` 再 `migrate()`。
```java
// src/main/java/com/example/demo/config/FlywayConfig.java
import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;

@Configuration
public class FlywayConfig {
    @Bean
    public FlywayMigrationStrategy flywayMigrationStrategy() {
        return flyway -> {
            try { flyway.repair(); } catch (Exception ignored) {}
            flyway.migrate();
        };
    }
}
```

## 后端改动
- 实体 `User`：新增 `email` 字段，类型 `String`，长度与数据库一致（`255`）。必要时添加校验注解（`@Email`、`@NotBlank`）。
- DTO `UserDto`：新增 `email` 字段，并在请求/响应中传递。
- Mapper（MapStruct 或手写）：映射新增字段，避免遗漏。
- Service：完善校验或默认值逻辑（非空、唯一性等）。
- Controller：请求体与返回体包含新字段；若有 Swagger/OpenAPI，同步更新文档。
- 注意：不要依赖 `spring.jpa.hibernate.ddl-auto=update` 在生产改表；迁移应由 Flyway 管理。

## 前端改动（Next.js）
- 请求负载：在创建或更新时加入新字段，例如：
```js
fetch('/api/users', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ name: 'FrontendUser', age: 25, role: 'USER', email: 'frontend.user@example.com' })
});
```
- 展示逻辑：在列表或详情中显示新字段，例如：
```js
<li>
  {u.name} · {u.age} · {u.role} · {u.email}
</li>
```
- 代理一致性：`frontend/next.config.js` 已将 `/api/*` 转发到后端。
- 构建产物：在 `.gitignore` 忽略 `frontend/.next/`。

## 验证步骤
- 启动后端（加载 `dev` 配置）：
```
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```
- 校验迁移与表结构：
```
mysql -h 127.0.0.1 -P 3306 -u demouser -p12345678 -e "USE demo; DESCRIBE users;"
```
- API 验证：
```
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","age":30,"role":"admin","email":"alice@example.com"}'

curl http://localhost:8080/api/users
```
- 前端验证（开发模式，避免端口占用可用 3001）：
```
cd frontend
npm run dev -p 3001
# 打开 http://localhost:3001/
```
- 健康检查：`GET http://localhost:8080/actuator/health` 应返回 `{"status":"UP"}`。

## 回滚与修复
- 若 `V2` 执行失败：检查语法与版本兼容性；执行 `flyway.repair` 后重跑迁移。
- 需要恢复：新增 `V3` 迁移执行逆操作（删除列或约束），不要修改历史迁移文件。

## 最佳实践
- 迁移脚本只追加不修改历史版本，确保审计与可复现性。
- 先可空上线、批量填充，再改为非空或唯一约束，降低风险。
- 字段长度与校验统一（后端/数据库/前端一致）。
- 新字段加输入校验与错误处理，减少服务端异常与脏数据。
- 前后端契约同步，更新 Swagger/OpenAPI 文档。
- Git 提交仅包含源码与迁移脚本，排除构建产物。

## 示例提交内容
- `src/main/resources/db/migration/V2__add_<field>_to_<table>.sql`
- `src/main/java/.../entity/...`
- `src/main/java/.../dto/...`
- `src/main/java/.../mapper/...`
- `src/main/java/.../service/...`
- `src/main/java/.../controller/...`
- `frontend/pages/index.js`
- `.gitignore`

## 常见坑位
- 使用不兼容的 DDL 语法（如 `IF NOT EXISTS` 在部分 MySQL 不支持）。
- 未清理失败迁移导致 Flyway 校验失败。
- 直接改 `V1` 或历史脚本，破坏迁移序列与审计。
- 前端忘记更新显示或请求负载，导致接口入参不完整。
- 后端校验与数据库约束不一致（例如长度、唯一性、非空）。

---
如需将该手册扩展为你们团队模板，或生成对应的校验/Swagger示例，我可以继续补充与自动化脚本示例。