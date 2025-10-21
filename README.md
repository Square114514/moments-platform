# 框架说明

## 基本信息 & 文档说明

本项目为基于 **Vue + Vite** 与 **Spring Boot** 技术栈的快速开发框架，通过阅读框架内提供的 `README` 文档，可快速完成开发环境的搭建。

前端依赖版本由 `package.json` 与 `package-lock.json` 锁定，后端依赖版本由 Maven 的 `pom.xml` 管理。

相关说明文档如下：

- 前端环境配置：参阅 `frontend/readme-frontend`
- 后端环境配置：参阅 `backend/readme-backend`
- 更详细的环境说明：参阅 `/docs/ENV.md`
- 其他说明文档：参阅 `docs/`

## 注意点

下面将列举关于框架的要点，对应内容在 `frontend/readme-frontend` 和 `backend/readme-backend` 会提及，详情见 `/docs/ENV.md`：

- 前端代理 `/api`, 后端保持原始路径，避免重复前缀 `/api`。

> 注：最新文档更新在 `/docs/ENV.md` 与 `/README.md`(本文档)，请多加留心这两个文档！
