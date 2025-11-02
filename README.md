# 框架说明

## 基本信息 & 文档说明

本项目为基于 **Vue + Vite** 与 **Spring Boot** 技术栈的快速开发框架，通过阅读框架内提供的 `README` 文档，可快速完成开发环境的搭建。

前端依赖版本由 `package.json` 与 `package-lock.json` 锁定，后端依赖版本由 Maven 的 `pom.xml` 管理。

相关说明文档如下：

- 前端环境配置快速开始：参阅 [frontend/readme-frontend.md](frontend/readme-frontend.md)
- 前端工具与依赖：[前端依与工具配置说明](docs/dev-guidelines/前端依与工具配置说明.md)
- 后端环境配置快速开始：参阅 [backend/readme-backend.md](backend/readme-backend.md)
- 环境约束说明：参阅 [/docs/ENV.md](./docs/ENV.md)
- 其他说明文档：参阅 `docs/`

## 注意点

下面将列举关于框架的要点，对应内容在 `frontend/readme-frontend` 和 `backend/readme-backend` 会提及，详情见 `/docs/ENV.md`：

- 前端代理 `/api`, 后端保持原始路径，避免重复前缀 `/api`。
- 前后端开发的同学，开发中若发现依赖缺失，不要自主安装，而是在群内讨论提出，或者提出Issue，后续统一更新
- 提交PR，所有开发人员务必参阅[PR提交指南](docs/dev-guidelines/PR提交指南.md)

> 注：最新文档更新在 `/README.md`(本文档)，其它文档可能已经过时。
