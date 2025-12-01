# 用户管理 DEMO 接口说明（临时）

本文件为临时文档，描述前端练手用的极简用户管理接口形态，已对齐当前后端 DTO/Entity 字段与项目规范；后续可能调整或删除。

## 概述

- 基础前缀：`/api`
- 资源路由：`/admin/users`
- 统一响应：`ApiResponse<T>` → `{"code":0,"msg":"OK","data":...}`
- 分页参数：`page`、`pageSize`、`keyword`（可选）
- 分页数据结构：`{ records, total, size, current, pages }`

## 数据模型（对齐后端）

- UserCreateDTO（创建入参）
  - 字段：`nickname`(必填，2-20)、`avatarUrl`(可选，≤255)
- UserUpdateDTO（更新入参）
  - 字段：`id`(必填)、`nickname`(可选，2-20)、`avatarUrl`(可选，≤255)
  - 说明：路径参数与 Body 中的 `id` 必须一致；若 Body 省略 `id`，前端假数据层以路径参数为准。
- UserRespDTO（响应项）
  - 字段：`id, nickname, avatarUrl, createdAt, updatedAt`

## 接口清单

### 列表查询

- 方法与路径：`GET /api/admin/users`
- 查询参数：
  - `page` 整数，起始 1
  - `pageSize` 整数
  - `keyword` 可选，按昵称/头像地址包含匹配
- 成功响应示例：
  
  ```json
  {
  "code": 0,
  "msg": "OK",
  "data": {
    "records": [
      {
        "id": 1,
        "nickname": "Tom",
        "avatarUrl": "https://example.com/avatar/tom.png",
        "createdAt": "2024-01-01T12:00:00Z",
        "updatedAt": "2024-01-02T12:00:00Z"
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  }
  }
  ```

### 获取详情

- 方法与路径：`GET /api/admin/users/{id}`
- 成功响应示例：
  
  ```json
  {
  "code": 0,
  "msg": "OK",
  "data": {
    "id": 1,
    "nickname": "Tom",
    "avatarUrl": "https://example.com/avatar/tom.png",
    "createdAt": "2024-01-01T12:00:00Z",
    "updatedAt": "2024-01-02T12:00:00Z"
  }
  }
  ```

### 新增用户

- 方法与路径：`POST /api/admin/users`
- 请求体（UserCreateDTO）：
  
  ```json
  {
  "nickname": "Tom",
  "avatarUrl": "https://example.com/avatar/tom.png"
  }
  ```
- 成功响应（返回新建主键 ID）：
  
  ```json
  { "code": 0, "msg": "OK", "data": 2 }
  ```

### 更新用户

- 方法与路径：`PUT /api/admin/users/{id}`
- 请求体（UserUpdateDTO）：
  
  ```json
  {
  "id": 1,
  "nickname": "Tommy",
  "avatarUrl": "https://example.com/avatar/tommy.png"
  }
  ```
- 约束：当 Body 携带 `id` 且与路径 `{id}` 不一致时，返回参数错误：`{ "code": 400, "msg": "ID_MISMATCH", "data": null }`
- 成功响应：
  
  ```json
  { "code": 0, "msg": "OK", "data": null }
  ```

### 删除用户

- 方法与路径：`DELETE /api/admin/users/{id}`
- 成功响应：
  
  ```json
  { "code": 0, "msg": "OK", "data": null }
  ```

## 错误与返回码

- 参数错误：`{ "code": 400, "msg": "BAD_REQUEST", "data": null }`
- 用户不存在：`{ "code": 1001, "msg": "USER_NOT_FOUND", "data": null }`
- 其他错误码：参考 `docs/dev-guidelines/后端开发规范.md` 的通用/业务码约定

## 说明与对齐

- 前端演示假数据层支持带/不带 `/api` 前缀；正式对接请统一使用 `/api`。
- 搜索范围当前覆盖 `nickname/avatarUrl`；若后端扩展字段，可同步扩展。
- 字段与后端文件对齐：
  - 创建入参：`backend/src/main/java/cn/szu/app/model/dto/UserCreateDTO.java`
  - 更新入参：`backend/src/main/java/cn/szu/app/model/dto/UserUpdateDTO.java`
  - 响应项：`backend/src/main/java/cn/szu/app/model/dto/UserRespDTO.java`
