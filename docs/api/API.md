# API 总览

## 权威入口

本项目接口文档以运行中的 SpringDoc 为准：

- 后端 Swagger UI：`http://localhost:8080/docs`
- 后端 OpenAPI JSON：`http://localhost:8080/api-docs`

开发联调时也可以通过前端代理访问：

- 管理端代理：`http://localhost:5173/docs`
- 管理端代理：`http://localhost:5173/api-docs`
- 小程序 H5 代理：`http://localhost:5174/docs`
- 小程序 H5 代理：`http://localhost:5174/api-docs`

## 当前接口分组

### 健康检查

- `GET /health/ping`
- `POST /health/echo`

### 用户认证

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/logout`

### 用户资料与社交

- `GET /api/user/me`
- `PUT /api/user/me`
- `GET /api/user/statistics`
- `POST /api/user/follow/operate`
- `GET /api/user/user-search`
- `GET /api/user/follow/fans`
- `GET /api/user/follow/following`

### 上传

- `POST /api/upload/image`
- `POST /api/upload/video`

### 动态

- `GET /api/blogs`
- `GET /api/v2/blogs`
- `GET /api/blogs/{blogId}`
- `GET /api/v2/blogs/{blogId}`
- `GET /api/my/blogs`
- `GET /api/v2/my/blogs`
- `POST /api/blogs`
- `POST /api/v2/blogs`
- `PATCH /api/v2/blog/{blogId}`
- `DELETE /api/blogs/{blogId}`
- `GET /api/blogs-search`

### 评论与回复

- `POST /api/blogs/{blogId}/comments`
- `GET /api/blogs/{blogId}/comments`
- `GET /api/comments/{rootCommentId}/replies`
- `DELETE /api/comments/{commentId}`

### 点赞

- `POST /api/blog/like-operate`
- `GET /api/blog/like-list`

### 管理端

- `POST /api/admin/login`
- `GET /api/admin/blogs`
- `GET /api/admin/blogs/{blogId}`
- `PATCH /api/admin/blogs/{blogId}`
- `DELETE /api/admin/blogs/{blogId}`
- `POST /api/admin/blogs/batch-delete`
- `GET /api/admin/users`
- `GET /api/admin/users/{userId}`
- `PATCH /api/admin/users/{userId}/status`
- `POST /api/admin/users/batch-status`

## 说明

- 接口细节、请求体、响应结构、鉴权要求，请直接查看 Swagger/OpenAPI。
- 当前代码中的业务接口已经实际使用 `/api` 前缀，不应再按旧文档假设“后端不带 `/api` 前缀”。
