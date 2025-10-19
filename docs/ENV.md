# 开发环境统一与校验

本仓库提供统一的版本约束与校验脚本，目标是让每位同学在任意系统（Windows/macOS/Linux）获得一致的本地开发体验。

## 版本要求（统一约束）
- Node.js: 20.19.x（npm 10+）
- JDK: 17+
- Maven: 3.9+（统一使用各自电脑上的系统 Maven）

根目录与 `frontend/` 下的 `.nvmrc` 均固定了 Node 版本，`.editorconfig`/`.gitattributes` 统一了换行与缩进，避免跨平台差异。

## 安装建议
- Windows：
  - Node 管理：使用 nvm-windows（https://github.com/coreybutler/nvm-windows）安装 20.19.0。
  - JDK：安装 Temurin 17（https://adoptium.net/）。
  - Maven：安装系统 Maven 3.9+ 并确保 `mvn -v` 可用。
- macOS / Linux：
  - Node 管理：使用 `nvm`，执行：`nvm install 20.19.0 && nvm use`。
  - JDK：采用 Temurin 17 或使用 `sdkman` 安装 `java 17`。
  - Maven：系统 Maven 3.9+。

## 一键环境校验
你可以在任意目录下运行：

```bash
npm run env:check
```

或在 `frontend/` 中运行：

```bash
cd frontend
npm run env:check
```

脚本将检查 Node/npm、JDK、以及系统 `mvn`（要求 3.9+）。

## 前端框架版本（Vue 3.3）
- 依赖固定：`frontend/package.json` 将 `vue` 与 `@vue/compiler-sfc` 锁定为 `~3.3.0`，并通过 `overrides` 统一整个依赖树的次版本。
- 安装方式：在 `frontend/` 目录执行 `npm ci`（严格按锁文件安装）。
- 版本校验：在 `frontend/` 目录执行 `npm run vue:check`，确保安装版本均为 `3.3.x`。

## 构建工具版本（Vite 5.x）
- 依赖固定：`frontend/package.json` 在 `devDependencies` 与 `overrides` 中声明 `vite: ^5.0.0`，统一大版本为 5。
- 安装方式：在 `frontend/` 目录执行 `npm ci`。
- 版本校验：在 `frontend/` 目录执行 `npm run vite:check`，确保安装版本为 5.x。

## 后端框架版本（Springboot 3.5.6）
- 在 `backend/` 目录下已搭建好基本框架，直接使用即可。 


## 常见问题
- 不使用 `mvnw`：团队统一使用系统 Maven 3.9+，请每位同学按本机环境安装并配置 PATH。
- Node 版本不匹配：执行 `nvm use` 以切到 `.nvmrc` 版本；如未安装对应版本，先 `nvm install`。
- 行尾换行问题（Windows）：已通过 `.gitattributes` 规范化；如仍遇到脚本执行异常，确保 Git 未强制覆盖行尾：`git config core.autocrlf false`。
