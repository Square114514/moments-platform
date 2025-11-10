# CI 工作流总览（Backend + Frontend + UniApp）

本说明覆盖仓库当前 CI 的整体设计与使用方式，适用目录：

- `backend/`（Spring Boot + Maven）
- `frontend/`（Vue 3 + Vite + Element Plus）
- `uniapp/`（UniApp 多端 + Vite 插件）

工作流文件：`.github/workflows/ci.yml`

## 触发与权限

- 触发事件：`pull_request`（opened/synchronize/reopened/labeled/unlabeled）
- 权限最小化：`contents: read`、`pull-requests: read`

## 受保护文件策略（Guard）

- 任务：`guard-protected-files`（先行执行）
- 受保护路径：
  - 根：`package.json`、`package-lock.json`、`.github/workflows/**`
  - 后端：`backend/pom.xml`
  - 前端：`frontend/package.json`、`frontend/package-lock.json`
  - UniApp：`uniapp/package.json`、`uniapp/package-lock.json`
- 放行方式（二选一）：
  - 任一提交信息包含标记：`[allow-protected-change]`
  - 为 PR 添加标签：`allow-protected-change`

> 目的：明确“环境/构建关键文件”的修改意图，防止误改；如需在 CI 中继续，应显式打标或加标签。

## 变更检测（按目录触发）

- 任务：`changes`
- 使用 `dorny/paths-filter` 匹配变更路径并输出：`backend`、`frontend`、`uniapp`
- 下游任务通过 `needs.changes.outputs.<name> == 'true'` 决定是否运行

## 环境与安装策略

Node（`frontend`/`uniapp` 任务）：

- Node 版本优先顺序：子项目 `.nvmrc` → 仓库根 `.nvmrc` → 默认 `20.19.0`
- 包缓存：`actions/setup-node@v4` 启用 `npm` 缓存，`cache-dependency-path` 指向对应 `package-lock.json`
- 安装命令：存在 `package-lock.json` 则用 `npm ci`，否则 `npm install`

Java（`backend` 任务）：

- JDK：`temurin-17`（`actions/setup-java@v4`），使用 Maven 缓存
- 构建命令：`mvn -B -ntp clean verify`

## 任务详情

Backend（Maven）：

- 工作目录：`backend`
- 步骤：设置 JDK → Maven 缓存 → `mvn clean verify`
- 失败常见原因：本地与 CI JDK 不一致、测试端口占用、缺失私库凭据（当前未配置私库，默认走中央仓库）

Frontend（Node）：

- 工作目录：`frontend`
- 步骤：解析 Node 版本 → 安装依赖 → `npm run lint` → `npm run test`（如存在）→ `npm run build`
- 说明：Vite 代理仅用于开发，构建不依赖代理

UniApp（Node）：

- 工作目录：`uniapp`
- 步骤：解析 Node 版本 → 安装依赖 → `npm run lint` → `npm run test`（如存在）→ `npm run build`
- 说明：`build` 实际执行 `uni build`；如需按平台构建，可在 PR 中临时改跑 `build:h5`/`build:wx` 或新增并行 Job

## Lint 基线与差异化

- 共享文件：`eslint.config.base.js`（无依赖片段）
- 组合方式：
  - 两端各自引入：`@eslint/js` 推荐、`eslint-plugin-vue` 推荐
  - 合并共享片段
  - 注入全局：浏览器端 `globals.browser`、Node 端 `globals.node`
  - `uniapp` 额外声明：`uni: 'readonly'`

## 与本地开发的一致性

- Node 版本统一：`nvm use 20.19.0`（根 `.nvmrc`）
- 安装守卫：`scripts/verify_env.js` 在子项目 `preinstall` 执行，禁止在仓库根直接 `npm install`
  - 如需临时绕过（不推荐）：`SKIP_ROOT_GUARD=1 npm install`（仅限 root）
- 本地复现 CI：
  - 后端：`cd backend && mvn -B -ntp clean verify`
  - 前端：`cd frontend && npm ci && npm run lint && npm run build`
  - UniApp：`cd uniapp && npm ci && npm run lint && npm run build`

## 缓存与加速

- Node：按 `package-lock.json` 键控制 npm 缓存
- Maven：`actions/setup-java` 内置依赖缓存（`~/.m2`），可加速后续构建
- 如需工件产出（Artifact），可在各 Job 末尾追加 `actions/upload-artifact`（例如上传打包产物或测试报告）

## 常见问题排查

- 受保护文件修改被拒：为 PR 加 `allow-protected-change` 标签或在提交信息加入 `[allow-protected-change]`
- Lint 找不到包：在子项目下安装依赖（`npm ci`）且确保未以生产模式安装（`npm config get production` 为 `false`）
- Uni 构建差异：H5 可复用 Vite 代理；小程序端不走代理，需配置后端域名白名单或使用云函数
- 后端构建失败：检查 JDK 版本（当前 JDK17）、测试端口冲突、Maven 私库配置（如引入私有依赖需在 CI 加入凭据）

> 请在修改 `.github/workflows/ci.yml` 后同步更新本文档。
