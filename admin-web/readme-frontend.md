# admin-web 管理端说明

## 环境要求

- Node.js `>=20.19 <21`
- npm `>=10`

版本约束以 `admin-web/package.json` 为准。

## 安装与启动

在仓库根目录下：

```bash
cd admin-web
npm ci
npm run dev
```

默认访问地址：

- 管理端：`http://localhost:5173`
- 代理后的 Swagger UI：`http://localhost:5173/docs`
- 代理后的 OpenAPI JSON：`http://localhost:5173/api-docs`

## 常用命令

```bash
npm run env:check
npm run dev
npm run build
npm run lint
npm run lint:fix
```

## 开发代理

配置文件：

- `admin-web/vite.config.js`

开发态会将以下路径转发到后端 `http://localhost:8080`：

- `/api`
- `/docs`
- `/api-docs`
- `/swagger-ui`

因此前端请求统一应走相对路径，例如：

```js
get('/api/admin/users', { params: { page: 1, size: 10 } });
```

## 当前页面能力

当前管理端已接入并可见的页面包括：

- 登录页
- 首页分析页
- 首页工作台占位页
- 用户管理
- 动态管理

其中：

- 分析页当前仍是静态演示数据
- 工作台当前仍是占位页
- 动态管理已包含详情、删除、批量删除、编辑弹窗与保存请求

## 路由结构

```txt
/login
/
└── /home
    ├── /home/analysis
    └── /home/workplace

/authorization
├── /authorization/user
└── /authorization/blog
```

## 联调说明

- 后端默认端口为 `8080`
- 若后端未启动，管理端中的列表、登录、编辑等接口将无法工作
- 当前管理端依赖后端的管理员接口与 SpringDoc 文档代理
