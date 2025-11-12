# 框架说明

## 基本信息 & 文档说明

本项目包含微信小程序与后台管理系统：

- 管理后台：admin-web（Vue + Vite + Element Plus）
- 后端服务：api-server（Spring Boot）
- 微信小程序：mp-wechat（UniApp）

阅读各模块的 `README` 可快速完成搭建。根目录提供环境校验脚本，建议先执行：`npm run env:check`。更多环境约束见 `docs/ENV.md`。

相关说明文档如下：

- 管理后台环境配置快速开始：参阅 [admin-web/readme-frontend.md](./admin-web/readme-frontend.md)
- 小程序环境配置快速开始：参阅 [mp-wechat/readme-uniapp.md](./mp-wechat/readme-uniapp.md)
- 后端环境配置快速开始：参阅 [api-server/readme-backend.md](./api-server/readme-backend.md)

- 环境约束说明：参阅 `docs/ENV.md`
- 前端依赖与工具配置说明：参阅 `docs/dev-guidelines/前端依赖与工具配置说明.md`
- 其他说明文档：参阅 `docs/`

## 注意

请重点关注以下约定：

- 代理与路由约定：管理后台通过 `/api` 代理到后端（详见 `admin-web/vite.config.js`），后端 Controller 路由避免使用 `/api` 前缀，防止与代理前缀重复。
- 依赖管理与升级：
  - 前端依赖由 `package.json` + `package-lock.json` 锁定，本地优先使用 `npm ci`，不要自行安装变更依赖；如需升级请在群内讨论或提交 Issue/PR 统一处理。
  - 后端依赖由 Maven 与 `api-server/pom.xml` 管理，遵循 Java 17+、Maven 3.9+ 约束。
- 提交规范：提交 PR 前请参阅 `docs/dev-guidelines/PR提交指南.md`。
- 分支命名：避免以 `backup/` 开头，该模式会被保护规则匹配。

> 注：最新说明以本文件与各模块下的 README 为准。
