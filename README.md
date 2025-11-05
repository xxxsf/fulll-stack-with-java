# 本地联调步骤

## 1、本地 mysql 启动：
我本地是手动官网 pkg 安装的（其他brew安装的话换一种方式启动本地mysql）：
```bash
 ~ sudo /usr/local/mysql/bin/mysqld_safe --user=mysql
 Password: xxxx(电脑开机密码)
```

```bash
 ~ mysql -h 127.0.0.1 -P 3306 -u root -p
 Enter password: xxxx(mysql数据库的密码)
```

## 2、后端启动：
```bash
./mvnw spring-boot:run
```

## 3、前端启动：
```bash
cd frontend && npm run dev
```

## 4、打开浏览器访问 `http://localhost:3000`，接口联调。


# 知识点学习
1、Maven /ˈmeɪvən/ 和 Gradle /ˈɡræd (ə) l/
Maven 和 Gradle 都是 Java 项目的构建工具，核心作用是帮你自动化管理项目的依赖（比如引入第三方库）、编译代码、打包（生成 jar/war 等文件）、运行测试等流程，避免手动操作的繁琐和错误。

2、形如：import org.springframework.boot.SpringApplication; 的包来自哪里？
这是 Spring Boot 提供的类，用于启动 Spring Boot 应用。pom.xml 已经声明了，不需要额外引入。构建工具（Maven）根据 pom.xml 下载依赖 JAR 到本地仓库。

3、根目录 pom.xml
Maven 读取 pom.xml ，根据 groupId/artifactId/version 下载对应 JAR 到本地仓库（ ~/.m2/repository ），并把它们加入类路径。

相当于前端的 package.json ，用于管理项目依赖（比如 Spring Boot 依赖）。

4、DAO（Data Access Object）层
DAO 层负责与数据库交互，执行 CRUD 操作。
这个项目已经有“DAO 职责”的层，只是用 Spring Data 的“Repository 模式”来实现，而不是传统命名为 dao

5、`DTO`（Data Transfer Object）层作用
面向接口契约，是“接口层的专用数据模型”，用来在请求和响应中传递数据。（有校验字段的功能，如 @NotBlank 、 @Email ）定义输入合法性。

6、Entity 面向数据库，是“数据库层的专用数据模型”，用来映射数据库表。

7、mapper 干嘛的？
把一种对象转换成另一种对象，充当“翻译官”。在你这个项目里， mapper 负责把接口用的 DTO 和数据库用的 Entity 互相转换。

# 数据流向
前端请求 -> 控制器（UserController） -> DTO 转换实体（使用 UserMapper） -> 业务处理（service） ->  数据访问（UserRepository调用JPA与数据库交互 增删改查）-> 返回结果（实体转DTO，Spring序列化为JSON给前端）

应用入口： DemoApplication 启动 Spring Boot，扫描 com.example.demo 及其子包，组件就绪。
异常与跨域：有异常时由 GlobalExceptionHandler 统一返回错误结构；
跨域由 WebConfig 放行；
数据库迁移由 FlywayConfig 管理启动时的修复与迁移。
构建与依赖： pom.xml


# 项目开发运行指南：

后端（Spring Boot）
- 开发环境启动：在项目根目录运行 `./mvnw spring-boot:run`（默认端口 `8080`）。
- 路由：用户接口改为 RESTful `/api/users`，支持分页与排序：
  - `GET /api/users?page=0&size=20&sort=id,asc`
  - `GET /api/users/{id}`
  - `POST /api/users`（201 Created）
  - `PUT /api/users/{id}`
  - `DELETE /api/users/{id}`（204 No Content）
- 校验：实体字段使用 `jakarta.validation` 注解，控制器 `@Valid` 强制校验。
- 异常处理：统一错误响应（如 `VALIDATION_ERROR`），便于前端消费。
- CORS：全局允许 `http://localhost:3000`，生产需按域名收紧。
- 环境：
  - `src/main/resources/application-dev.properties`（开发，`ddl-auto=update`）
  - `src/main/resources/application-prod.properties`（生产，`ddl-auto=validate`）
- 数据库迁移：使用 Flyway（迁移脚本位于 `src/main/resources/db/migration/`）。

前端（Next.js）
- 开发环境启动：进入 `frontend` 目录运行 `npm run dev`（默认端口 `3000`）。
- 代理：`frontend/next.config.js` 将 `/api/*` 代理到 `http://localhost:8080/api/*`，前端可直接请求相对路径 `/api/users`，避免 CORS。
- 环境变量：可在 `.env.local` 中设置 `NEXT_PUBLIC_API_BASE_URL`（默认使用相对路径）。




生产部署建议
- 数据库：使用托管 MySQL（RDS），Flyway 管理版本；配置通过环境变量注入。
- 后端：构建 JAR 或容器镜像部署，开启 `prod` 配置；日志按 JSON 格式输出，`INFO/WARN` 等级。
- 前端：构建静态资源后部署到静态托管（如 Vercel/Netlify/Nginx）。



数据流与调用路径

- 前端 Next.js 通过 fetch 调用后端，例如 GET http://localhost:8080/api/users?page=0&size=20&sort=id,asc 。
- UserController 接收请求，将分页参数交给 UserService 。
- UserService 通过 UserRepository 查询数据库表 users ，将 User 实体映射成 UserDto 返回。
- 返回数据以 JSON 响应给前端；日志以 JSON 打印；API 文档自动更新 /v3/api-docs 。





项目概览

- 后端：Spring Boot 3 + Spring Data JPA + MySQL，本地端口 8080 ， /api/user 提供基本 CRUD（目前仅 GET/POST），直接在控制器里调用 JpaRepository 。
- 前端：Next.js 13（pages 路由），本地端口 3000 ，通过 fetch('http://localhost:8080/api/user') 与后端交互。
- 构建：Maven（Java 17），无测试代码与 CI/CD；配置仅 application.properties ，没有区分环境。


后端优化

- 路由规范化与返回值
  - 使用复数与更 RESTful 的路径： GET /api/users 、 GET /api/users/{id} 、 POST /api/users 、 PUT /api/users/{id} 、 DELETE /api/users/{id} 。
  - 用 ResponseEntity 明确状态码； findById 未找到返回 404 ，创建返回 201 。

- 分层与校验
  - 增加 Service 层，控制器只处理 HTTP 交互，业务逻辑放 Service。
  - 引入 Bean Validation：在 User 上加 @NotBlank name 、 @Min/@Max age 、 @Pattern role ，在 @RequestBody 参数上使用 @Valid 。

- 错误处理与统一异常
  - 通过 @ControllerAdvice + @ExceptionHandler 统一异常和错误响应结构（含 code 、 message 、 traceId ）。

- 分页与排序
  - GET /api/users?page=0&size=20&sort=age,desc 支持 Pageable ，避免列表过大。

- CORS 与环境配置
  - 移除控制器上的 @CrossOrigin ，改为全局 CORS 配置，禁止在生产放开所有来源。
  - 区分环境： application-dev.properties 、 application-prod.properties ；生产禁用 spring.jpa.show-sql ， ddl-auto 用 validate 或交给迁移。

- 数据库与迁移
  - 使用 Flyway 管理 schema 版本，替代生产环境的 ddl-auto=update 。
  - 连接串与凭证用环境变量，避免硬编码。







安全与规范

- 认证授权
  - 接入 Spring Security + JWT，实现登录注册与角色控制；前端存储 token（httpOnly cookie 更安全）。
- 输入输出安全
  - 后端校验与前端表单校验双保险；避免将 JPA 实体直接作为响应，使用 DTO。
- 日志与审计
  - 统一日志格式（JSON），在关键操作点加审计记录；生产环境 log level 调整为 INFO/WARN。