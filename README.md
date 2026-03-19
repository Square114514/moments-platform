# Moments Platform

## 项目概览

本仓库包含三个子项目：

- `admin-web/`：Vue 3 + Vite + Element Plus 管理后台
- `api-server/`：Spring Boot 3.5 + MyBatis-Plus 后端服务
- `mp-wechat/`：UniApp 微信小程序 / H5 客户端

当前代码已覆盖的核心能力包括：

- 用户注册、登录、登出、资料更新
- 动态发布、删除、V1/V2 列表与详情
- 评论、子回复分页、点赞/取消点赞、点赞列表
- 用户统计、用户搜索、关注/取关、粉丝/关注列表
- 管理员登录、用户管理、动态审核与编辑

## 快速开始

建议先在仓库根目录执行环境校验：

```bash
npm run env:check
```

然后分别启动三个子项目。

### 后端

```bash
cd api-server
mvn spring-boot:run
```

- 默认端口：`8080`
- Swagger UI：`http://localhost:8080/docs`
- OpenAPI JSON：`http://localhost:8080/api-docs`

### 管理端

```bash
cd admin-web
npm ci
npm run dev
```

- 默认端口：`5173`
- 开发代理：`/api`、`/docs`、`/api-docs` 转发到后端 `8080`

### 小程序 / H5

```bash
cd mp-wechat
npm ci
npm run dev:h5
```

或：

```bash
cd mp-wechat
npm ci
npm run dev:wx
```

- H5 默认端口：`5174`
- H5 开发代理：`/api`、`/docs`、`/api-docs` 转发到后端 `8080`

## 文档索引

- 管理端说明：`admin-web/readme-frontend.md`
- 后端说明：`api-server/readme-backend.md`
- 小程序说明：`mp-wechat/readme-uniapp.md`
- API 总览：`docs/api/API.md`
- 环境约束：`docs/ENV.md`
- 开发规范：`docs/dev-guidelines/`

## 当前约定

- 管理端与小程序 H5 在开发态都通过 `/api` 访问后端。
- 后端当前实际对外业务接口主要挂在 `/api/**`，健康检查挂在 `/health/**`。
- 文档以各模块 README 与运行中的 SpringDoc 为准；接口细节优先以 Swagger/OpenAPI 实际输出为准。
