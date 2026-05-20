# Study Blog Backend

一个面向“个人学习日记 / 学习博客 / 项目展示”场景的后端项目，基于 `Java 17 + Spring Boot 3 + MyBatis-Plus + MySQL 8 + Redis + JWT` 实现，适合作为前后端分离博客站的后端 MVP。

## 1. 功能概览

- 管理员登录、获取当前管理员信息、退出登录
- 文章管理：分类、标签、搜索、归档、公开列表与详情
- 学习日记：公开/私有、列表、详情、归档
- 项目展示：项目列表、详情、推荐项目
- 资源分享：资源分组、资源项、聚合返回
- 友链管理：后台审核与公开展示
- 站点配置：首页与关于页基础信息
- 文件上传：支持本地存储和阿里云 OSS
- 首页聚合：站点信息 + 最新内容 + 推荐项目 + 资源分组 + 友链

## 2. 技术栈

- Java 17
- Spring Boot 3.3.x
- Maven
- MySQL 8
- Redis
- MyBatis-Plus
- JWT
- Knife4j / OpenAPI 3
- Lombok
- Jakarta Validation

## 3. 目录结构

```text
src/main/java/com/example/studyblog
├── common
├── controller
│   ├── admin
│   └── publicapi
├── dto
├── entity
├── mapper
├── service
│   └── impl
└── vo
```

## 4. 快速启动

### 4.1 准备运行环境

请先在本机或云服务器上手动安装并启动以下环境：

- Java 17
- Maven 3.9+
- MySQL 8
- Redis 6/7

建议确认以下服务可访问：

- MySQL：`127.0.0.1:3306`
- Redis：`127.0.0.1:6379`

### 4.2 初始化数据库

1. 在 MySQL 中执行建库建表脚本：
   - [schema.sql](/D:/study_blog/sql/schema.sql)
2. 再执行初始化数据脚本：
   - [data.sql](/D:/study_blog/sql/data.sql)

如果数据库已经初始化过，并且你想把 `uploaded_file.file_path` 的字段注释改成更准确的 OSS 语义，再执行一次：

- [alter_uploaded_file_file_path_comment.sql](/D:/study_blog/sql/alter_uploaded_file_file_path_comment.sql)

### 4.3 修改配置

配置文件位置：

- [application.yml](/D:/study_blog/src/main/resources/application.yml)

请按你的环境调整：

- MySQL 地址、用户名、密码
- Redis 地址、端口
- JWT 密钥
- 文件上传存储模式
- OSS Bucket / Endpoint / 公网访问域名

### 4.4 OSS 环境变量

如果上传模式使用 `oss`，请通过环境变量注入 AccessKey，不要把密钥直接写进仓库。

Windows PowerShell：

```powershell
$env:ALIYUN_OSS_ACCESS_KEY_ID="你的AccessKeyId"
$env:ALIYUN_OSS_ACCESS_KEY_SECRET="你的AccessKeySecret"
```

Linux / macOS：

```bash
export ALIYUN_OSS_ACCESS_KEY_ID="你的AccessKeyId"
export ALIYUN_OSS_ACCESS_KEY_SECRET="你的AccessKeySecret"
```

### 4.5 启动项目

开发调试可以直接运行：

```bash
mvn spring-boot:run
```

或者在 IDEA 中直接运行 `StudyBlogApplication`。

生产部署更推荐：

```bash
mvn clean package -DskipTests
java -jar target/study-blog-1.0.0.jar
```

### 4.6 默认访问地址

- 服务地址：`http://localhost:8080`
- Knife4j：`http://localhost:8080/doc.html`
- Swagger UI：`http://localhost:8080/swagger-ui.html`

### 4.7 默认管理员账号

- 用户名：`admin`
- 密码：`Admin123!`

说明：

- `sql/data.sql` 已内置该账号
- 即便你只执行了建表脚本，项目启动时也会自动兜底创建默认管理员

## 5. 上传与 OSS 说明

### 5.1 存储模式

当前项目支持两种上传模式：

- `local`：文件保存到本地 `uploads/`
- `oss`：文件上传到阿里云 OSS

配置项位于 [application.yml](/D:/study_blog/src/main/resources/application.yml)：

```yaml
study-blog:
  upload:
    storage-type: oss
```

### 5.2 香港地域推荐配置

如果你的 Bucket 和 ECS 都在中国香港，建议这样使用：

- 本地开发：`use-internal-endpoint: false`
- 香港 ECS 部署：`use-internal-endpoint: true`

原因是：

- 本地电脑无法访问 OSS 内网地址
- 同地域 ECS 走 OSS 内网地址更合适

### 5.3 uploaded_file 表字段说明

`uploaded_file` 表中的两个字段现在这样理解：

- `file_path`
  - 本地模式：本地存储路径
  - OSS 模式：OSS Object Key，例如 `blog/upload/2026/04/15/abc123.png`
- `file_url`
  - 对外访问地址，例如 `https://myblogbucket.oss-cn-hongkong.aliyuncs.com/blog/upload/2026/04/15/abc123.png`

这也是为什么接入 OSS 后仍然保留数据库落库：

- OSS 负责保存文件本体
- MySQL 负责保存文件元信息、访问地址和后续业务关联

## 6. 接口前缀

公开接口：

- `/api/public/**`

后台接口：

- `/api/admin/**`

## 7. 已实现的核心设计

- 统一返回结构：`code / message / data`
- 统一分页结构：`total / pageNum / pageSize / list`
- 全局异常处理
- 参数校验
- JWT 登录鉴权
- Redis token 黑名单
- MyBatis-Plus 分页与逻辑删除
- CORS 允许本地前端联调
- 支持本地上传与阿里云 OSS 上传
- 首页聚合接口，便于前端一次请求拿首页所需数据

## 8. 本地或服务器验证建议

启动后可以优先验证这些流程：

1. 访问 `doc.html`，确认接口文档可打开
2. 调用 `POST /api/admin/auth/login` 获取 token
3. 使用 token 调用 `GET /api/admin/auth/me`
4. 调用 `GET /api/public/home` 查看首页聚合数据
5. 调用 `POST /api/admin/upload` 测试文件上传

## 9. 已删除的 Docker 相关内容

本项目已移除 Docker 运行方式，删除内容如下：

- 根目录文件 `docker-compose.yml`
- README 中关于 `docker-compose up -d` 的启动说明
- README 中“通过 Docker 自动启动 MySQL / Redis”的描述

说明：

- 项目代码本身没有依赖 Docker 才能运行
- 现在默认采用“手动安装 MySQL 和 Redis”的运行方式
- 更适合直接部署到云服务器并自行管理环境

## 10. 当前版本说明

这是第一版 MVP，重点已经放在：

- 数据库设计
- 后端接口
- 鉴权
- 后台管理
- 本地和 OSS 双存储支持

适合你下一步直接接前端，或者继续往评论、统计、SEO、缓存和发布流程上扩展。
