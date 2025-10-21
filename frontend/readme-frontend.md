# 环境搭建 & 环境速览

## 环境要求

确保你的开发环境已经统一到：
- Node.js 20.19.0  
- npm 10+

若`Node`版本版本不匹配，建议使用`nvm`进行`Node`版本管理与安装

## 开发 & 环境搭建

在`frontend/`目录下：

```bash
nvm use 20.19.0 # 若node版本正确，则无需运行此命令
npm ci
npm run dev
```

## 跨域联调

- 配置目录：`frontend/vite.config.js`
- 说明：已将后端地址 `localhost:8080` 映射到 `/api`，所有请求请走 `/api`。