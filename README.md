# Study Blog Backend

`study_blog` 是个人学习博客的后端服务，面向文章、学习日记、项目展示、资源导航和后台管理场景。当前后端基于 `Java 17 + Spring Boot 3 + MyBatis-Plus + MySQL 8 + Redis + JWT`，前端项目放在 [frontend](frontend) 目录中。

## 功能概览

- 公开站点接口：首页聚合、文章、学习日记、项目、资源、站点信息。
- 后台管理接口：文章、分类、标签、日记、项目、资源分组、资源项、站点配置、首页音乐和媒体库。
- 管理员鉴权：短期 access token + HttpOnly refresh cookie，刷新状态持久化到 `sys_user_refresh_token`。
- 文件上传：支持本地 `uploads/` 和阿里云 OSS 两种存储模式。
- 接口基础设施：统一响应、统一分页、参数校验、全局异常、逻辑删除、Knife4j/OpenAPI 文档。

## 运行环境

- Java 17
- Maven 3.9+
- MySQL 8
- Redis 6/7

默认服务端口是 `8080`。本地开发通常需要先确认 MySQL `127.0.0.1:3306` 和 Redis `127.0.0.1:6379` 可访问。

## 目录结构

```text
.
├── frontend/                       # Next.js 前端项目
├── sql/
│   ├── schema.sql                  # 建表脚本
│   ├── data.sql                    # 本地演示/初始化数据
│   └── data.example.sql            # 示例数据备份
├── src/main/java/com/example/studyblog/
│   ├── common/                     # 配置、拦截器、统一响应、工具类
│   ├── controller/                 # publicapi 与 admin 接口
│   ├── dto/
│   ├── entity/
│   ├── mapper/
│   ├── service/
│   └── vo/
└── src/main/resources/
    ├── application.yml             # 默认配置
    └── application-dev.yml         # 本地开发配置
```

`CLAUDE.md` 和 `.claude/` 是 Claude 相关上下文，本次文档整理不维护它们。

## 快速启动

1. 初始化数据库：

```sql
source sql/schema.sql;
source sql/data.sql;
```

2. 使用开发配置启动：

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

3. 访问接口文档：

- Knife4j: `http://localhost:8080/doc.html`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

4. 打包运行：

```bash
mvn clean package -DskipTests
java -jar target/study-blog-1.0.0.jar
```

## 配置说明

默认配置位于 [src/main/resources/application.yml](src/main/resources/application.yml)，本地开发配置位于 [src/main/resources/application-dev.yml](src/main/resources/application-dev.yml)。生产环境建议使用环境变量覆盖敏感项和环境差异项。

常用变量：

```bash
DB_URL=jdbc:mysql://127.0.0.1:3306/study_blog?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=your-password
REDIS_HOST=127.0.0.1
REDIS_PORT=6379
JWT_SECRET=replace-with-a-long-random-secret
JWT_ACCESS_EXPIRE_SECONDS=900
JWT_REFRESH_EXPIRE_SECONDS=604800
JWT_REFRESH_COOKIE_SECURE=true
JWT_REFRESH_COOKIE_SAME_SITE=Lax
UPLOAD_STORAGE_TYPE=local
```

如果使用 OSS 上传，还需要配置：

```bash
UPLOAD_STORAGE_TYPE=oss
OSS_ENDPOINT=https://oss-cn-hongkong.aliyuncs.com
OSS_INTERNAL_ENDPOINT=https://oss-cn-hongkong-internal.aliyuncs.com
OSS_BUCKET_NAME=your-bucket
OSS_PUBLIC_BASE_URL=https://your-bucket.oss-cn-hongkong.aliyuncs.com
ALIYUN_OSS_ACCESS_KEY_ID=your-access-key-id
ALIYUN_OSS_ACCESS_KEY_SECRET=your-access-key-secret
```

本地开发建议使用 `application-dev.yml`，它默认走本地上传；默认 `application.yml` 更接近线上 OSS 配置。

## 管理员账号与鉴权

[sql/data.sql](sql/data.sql) 内置了本地演示管理员账号：

- 用户名：`admin`
- 密码：`Admin123!`

也可以不导入演示数据，改用启动时自动创建管理员：

```bash
BOOTSTRAP_ADMIN_ENABLED=true
BOOTSTRAP_ADMIN_USERNAME=admin
BOOTSTRAP_ADMIN_PASSWORD=ChangeMe123!
BOOTSTRAP_ADMIN_NICKNAME=Administrator
```

鉴权流程：

1. 前端调用 `POST /api/admin/auth/login` 提交用户名和密码。
2. 后端校验 `sys_user`，返回短期 access token，并写入 HttpOnly refresh cookie。
3. 后台接口使用 `Authorization: Bearer {token}`。
4. access token 过期后，前端调用 `POST /api/admin/auth/refresh`，后端轮换 refresh token 并返回新的 access token。
5. `POST /api/admin/auth/logout` 会撤销当前 refresh token family 并清理 cookie。

refresh token 表已经包含在 [sql/schema.sql](sql/schema.sql) 中，不再需要单独执行旧的鉴权升级脚本。

## 接口入口

- 公开接口：`/api/public/**`
- 后台接口：`/api/admin/**`
- 后台登录：`POST /api/admin/auth/login`
- 后台刷新：`POST /api/admin/auth/refresh`
- 文件上传：`POST /api/admin/upload`

更完整的前后端对接说明维护在 [frontend/docs/backend-api.md](frontend/docs/backend-api.md)。

## 上传与媒体库

`uploaded_file` 表保存文件元信息：

- `file_path`：本地存储路径或 OSS Object Key。
- `file_url`：对外访问 URL，前端展示图片时优先使用这个字段。

本地模式会把文件保存到 `uploads/` 并通过配置的 `url-prefix` 暴露；OSS 模式会把文件上传到 bucket，数据库仍只保存元信息和访问地址。

## 前端与部署文档

- 前端项目说明：[frontend/README.md](frontend/README.md)
- 低 IO 前端部署：[frontend/docs/frontend-low-io-deploy.md](frontend/docs/frontend-low-io-deploy.md)
- 接口对接文档：[frontend/docs/backend-api.md](frontend/docs/backend-api.md)

线上部署时，如果前端和后端共用同一个域名，建议在 Nginx 中把 `/api/` 代理到后端，把其他路径代理到 Next.js 前端。

## 验证建议

启动后优先验证这几个路径：

1. `GET /api/public/home`
2. `POST /api/admin/auth/login`
3. `GET /api/admin/auth/me`
4. `POST /api/admin/auth/refresh`
5. `POST /api/admin/upload`
6. `GET /doc.html`
