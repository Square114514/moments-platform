# api-server 后端说明

## 环境要求

- Java 17+
- Maven 3.9+
- MySQL 8.x
- `ffmpeg` / `ffprobe` 可执行文件已加入系统 `PATH`，或按需改为绝对路径

实际版本约束位于：

- `api-server/pom.xml`
- `api-server/src/main/resources/application.yml`

## 快速运行

在仓库根目录下：

```bash
cd api-server
mvn spring-boot:run
```

默认配置：

- 服务端口：`8080`
- 数据库：`moments_app`
- OpenAPI：`/api-docs`
- Swagger UI：`/docs`
- 上传目录：`./data/uploads`
- 日志文件：`logs/app.log`

## 运行前准备

### 数据库

默认连接配置写在 `api-server/src/main/resources/application.yml`：

- URL：`jdbc:mysql://localhost:3306/moments_app`
- 用户名：`${DB_USERNAME:root}`
- 密码：`${DB_PASSWORD:123456}`

如需使用其他账号，推荐通过环境变量覆盖：

```bash
set DB_USERNAME=your_user
set DB_PASSWORD=your_password
```

### 建表脚本

当前仓库内的建表脚本位于：

- `api-server/src/main/java/cn/szu/app/sql/createTables.sql`

该脚本已包含当前实际使用的社交能力相关表：

- `user_stats`
- `follow`
- `blog_stats`
- `like_record`

### 媒体处理

视频上传依赖 `ffmpeg` 与 `ffprobe`。默认配置如下：

```yaml
ffmpeg:
  task-path: ffmpeg
  probe-path: ffprobe
```

如果命令不可直接调用，请改成绝对路径。

## 当前接口分组

后端当前实际路由约定如下：

- 健康检查：`/health/**`
- 用户认证：`/api/auth/**`
- 用户信息与社交：`/api/user/**`
- 动态与评论：`/api/**`
- 管理端：`/api/admin/**`
- 上传：`/api/upload/**`

已经落地的主要接口能力包括：

- 用户注册、登录、登出
- 用户资料查询与更新
- 用户统计、用户搜索、关注/取关、粉丝/关注列表
- 动态列表、详情、发布、删除、V2 编辑
- 评论列表、发表评论、回复分页、删除评论
- 点赞/取消点赞、点赞用户列表
- 管理员登录、用户管理、动态管理

接口详情请直接查看运行中的 SpringDoc：

- Swagger UI: [http://localhost:8080/docs](http://localhost:8080/docs)
- OpenAPI JSON: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

## 项目结构

```txt
cn.szu.app
├── BackendApplication
├── common
│   ├── auth
│   ├── enums
│   ├── exception
│   ├── interceptor
│   └── utils
├── config
├── controller
├── handler
├── mapper
├── model
│   ├── converter
│   ├── dto
│   └── entity
├── service
│   ├── admin
│   ├── auth
│   ├── blog
│   ├── comment
│   ├── ffmpeg
│   ├── upload
│   └── user
└── sql
```

## 开发联调

- 管理端开发服务运行在 `5173`，会把 `/api`、`/docs`、`/api-docs` 代理到本服务。
- 小程序 H5 开发服务运行在 `5174`，同样会把 `/api`、`/docs`、`/api-docs` 代理到本服务。
- 当前实际代码已经直接使用 `/api` 作为业务接口前缀；不要再沿用“后端避免使用 `/api` 前缀”的旧说明。

## 常用命令

```bash
mvn spring-boot:run
mvn test
```

## 主要依赖

- `spring-boot-starter-web`
- `springdoc-openapi-starter-webmvc-ui`
- `mybatis-plus-spring-boot3-starter`
- `mybatis-plus-jsqlparser`
- `mysql-connector-j`
- `spring-security-crypto`
- `lombok`
