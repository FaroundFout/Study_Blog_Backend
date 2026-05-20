# CLAUDE.md

本文件为 Claude Code（claude.ai/code）在本仓库中工作时提供项目指引。

## 项目简介

个人学习博客平台：Spring Boot 3 后端（Java 17、MyBatis-Plus、MySQL 8、Redis、JWT） + Next.js 14 前端（TypeScript、App Router、Tailwind CSS）。前端已有独立的 `frontend/CLAUDE.md`，内含详细约定 —— 在修改前端代码之前请先阅读。

## 常用命令

```bash
# 后端
mvn spring-boot:run              # 启动开发服务器（端口 8080）
mvn clean package -DskipTests    # 生产构建 → target/study-blog-1.0.0.jar
java -jar target/study-blog-1.0.0.jar

# 前端
cd frontend && npm run dev       # 启动 Next.js 开发服务器（端口 3000）
cd frontend && npm run build     # 生产构建（standalone 输出）
cd frontend && npm run lint      # ESLint（next/core-web-vitals + next/typescript）
```

目前前后端均无测试套件。

## 数据库初始化

1. 执行 `sql/schema.sql` 创建所有表
2. 执行 `sql/data.sql` 写入种子数据（含默认管理员账号）
3. 如需升级认证模块：`sql/alter_auth_refresh_tokens.sql`

所有表均使用 MyBatis-Plus 逻辑删除（`is_deleted` 字段）。

## 架构

### 后端分层

```
controller → service/impl → mapper
     ↓
   dto/vo/entity（数据对象）
```

- **Controller** 分为 `controller/admin`（受 `AuthInterceptor` 拦截保护）和 `controller/publicapi`（公开接口）。
- **Service** 定义业务逻辑；**Mapper** 为 MyBatis-Plus 的 `BaseMapper` 接口。
- **DTO**（`dto/`）承载请求参数；**VO**（`vo/`）构造响应体；**Entity**（`entity/`）映射数据库表。
- 统一返回体：`Result<T>` = `{code, message, data}`；分页返回使用 `PageResult<T>` = `{total, pageNum, pageSize, list}`。

### 认证流程

- 登录（`POST /api/admin/auth/login`）：校验 `sys_user` 中的 BCrypt 密码哈希，在 JSON body 中返回 JWT access token，同时在 HttpOnly cookie 中写入 refresh token。
- `AuthInterceptor` 对所有 `/api/admin/**` 路径（排除 `/api/admin/auth/login`、`/refresh`、`/logout` 及 API 文档）从 `Authorization` 请求头中提取 Bearer token，验证 token 有效性，检查用户是否启用，并确认 refresh-token family 未被撤销。
- Refresh token 轮转：每次刷新会在 `sys_user_refresh_token` 中创建新 token，撤销旧 token，并写入新的 cookie。若已轮转的 token 被重用，则整个 token family 将被撤销。
- 修改密码（`POST /api/admin/auth/change-password`）：需同时提供当前 access token 和 refresh token，修改后清除会话。

### 关键配置模式

- `application.yml`：所有配置均使用 `${环境变量:默认值}` 占位符 —— 必须覆盖的变量：`DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET`，以及使用 `oss` 存储时所需的 OSS 凭证。
- `DataInitializer`（CommandLineRunner）：当 `BOOTSTRAP_ADMIN_ENABLED=true` 时自动创建管理员账号（如用户已存在则跳过），并在 `site_config` 表为空时写入默认站点配置。
- `WebMvcConfig`：注册 `AuthInterceptor`、配置 CORS（`allowedOriginPatterns: *`，允许携带凭证）、将本地上传目录映射为静态资源。
- MyBatis-Plus：启用逻辑删除、下划线转驼峰自动映射、通过 `StdOutImpl` 输出 SQL 日志。

### 文件存储

由 `study-blog.upload.storage-type` 控制两种模式：
- `local`：文件保存到 `./uploads/`，通过 `WebMvcConfig.addResourceHandlers` 对外提供访问
- `oss`：文件上传至阿里云 OSS；`uploaded_file.file_path` 存储 OSS Object Key，`file_url` 存储公网访问地址

OSS 凭证通过环境变量 `ALIYUN_OSS_ACCESS_KEY_ID` / `ALIYUN_OSS_ACCESS_KEY_SECRET` 注入，禁止硬编码到仓库中。

### 前端对接说明

- 前端期望 `{ code: 200, data: T }` 的响应格式，后端不可用时通过 `requestWithFallback` 回退到本地 mock 数据（`NEXT_PUBLIC_ENABLE_MOCK=true`）。
- API 前缀：`/api/public/**` 为公开只读接口，`/api/admin/**` 为需认证的 CRUD 接口。
