# 环境搭建 & 环境速览

## 环境要求

确保你的开发环境已经统一到：

- Node.js 20.19.0  
- npm 10+

若`Node`版本版本不匹配，建议使用`nvm`进行`Node`版本管理与安装

## 开发 & 环境搭建

在`frontend/`目录下：

```bash
nvm use 20.19.0 # 若node版本匹配则忽略
npm ci
npm run dev
```

## 快速运行

在环境搭建好后，切换到 `frontend/` 目录，使用如下命令运行：

```bash
npm run dev
```

## 跨域联调

- 配置目录：`frontend/vite.config.js`
- 说明：已将后端地址 `localhost:8080` 代理到 `/api`，所有请求请走 `/api`。
  - 示例：`/api/health/ping` 会被代理为 `http//:localhost:8080/health/ping`。
  - 示例：请求时，使用 `fetch('/api/health/ping').then(...)`。

## API 与 文档

我们使用 `Springdoc` 管理`API`，若后端进程启动，访问：

- `localhost:5173/docs`: 可视化`UI`界面
- `localhost:5173/api-docs`: 返回`API`的`JSON`数据