# UniApp框架接入与变更日志

本文件记录本仓库从「Spring Boot + Vite 单前端」扩展为「frontend（Web）+ uniapp（多端）」后的整体设计、依赖版本、配置约定、CI、以及常见问题处理。用于团队协作与后续扩展的统一参考。

## 1. 架构决策

- 独立构建 + 轻量共享：
  - frontend 与 uniapp 各自独立构建、独立依赖与锁文件，避免 Vite/插件版本耦合。
  - 共享最小工具链：环境守卫（Node/npm 版本）、ESLint 基线、CI 编排。
- 适用场景：
  - frontend：Web + Element Plus；偏 PC 管理后台。
  - uniapp：H5/小程序多端；团队熟悉 Vue，使用 UniApp 提升小程序交付效率。

## 2. 版本与环境

- Node：20.19.0（根 `.nvmrc` 与子项目 `.nvmrc` 均为 20.19.0）
- npm：>= 10
- 环境守卫：
  - 根脚本 `scripts/verify_env.js` 会在子项目 `preinstall` 执行，禁止在仓库根 `npm install`。
  - frontend 与 uniapp 的 `package.json` 已添加：
    - "preinstall": "node ../scripts/verify_env.js"
    - "env:check": "node ../scripts/verify_env.js"

## 3. 依赖与工具（关键版本）

- frontend（Web）：
  - vite `^5.4.21`、eslint `^9.39.x`、eslint-plugin-vue `^10.5.x`
  - Element Plus 按需导入（`unplugin-auto-import`、`unplugin-vue-components`）
- uniapp（多端）：
  - vite `5.2.8`（与 Uni 插件 peer 对齐）
  - @dcloudio 生态统一到 `3.0.0-4080520251106001`（示例号段，已验证匹配 vite 5.2.8）：
    - `@dcloudio/uni-app`、`@dcloudio/uni-h5`、`@dcloudio/uni-mp-weixin`、`@dcloudio/uni-cli-shared`、`@dcloudio/vite-plugin-uni`

## 4. ESLint 共享基线

- 根级共享片段：`eslint.config.base.js`（无依赖，只含忽略项、通用规则与 `<script setup>` 宏声明）。
- frontend/uniapp 侧组合：
  - 各自引入 `@eslint/js` 推荐、`eslint-plugin-vue` 推荐，再展开共享片段。
  - 浏览器代码中声明全局：`globals.browser`；Node 侧声明 `globals.node`。
  - uniapp 额外声明小程序全局为只读（避免 `no-undef`）：`uni`、`wx`、`getApp`、`getCurrentPages`、`App`、`Page`、`Component`。
- 运行命令：`npm run lint`、`npm run lint:fix`（在各自目录执行）。

## 5. UniApp 工程规范

- 入口：`src/main.js` 使用 `createSSRApp` 并导出 `createApp()` 工厂；`App.vue` 为应用壳（放生命周期与全局样式），不是页面。
- 路由：`src/pages.json` 管理页面与导航，第一项为入口页；示例已注册：
  - `pages/index/index`（首页）
  - `pages/details/details`（详情页）
- 页面：放置于 `src/pages/**/index.vue`，通过 `uni.navigateTo({ url: '/pages/xxx/xxx' })` 跳转。
- H5 代理 vs 小程序域名：
  - `vite.config.js` 的 `server.proxy` 仅对 H5 生效；小程序端需要配置可访问的后端域名或使用云函数，不走 Vite 代理。
- 组件与样式：全局样式可放 `src/uni.scss`；未使用的示例组件可删除或引入后再保留。

## 6. Vite 配置（uniapp）

- 使用官方 `@dcloudio/vite-plugin-uni`；为规避不同版本导出形态差异，添加兼容兜底：
  - 若默认导出不是函数，则尝试 `default` 上的函数；否则抛出错误。
- 端口：uniapp 使用 5174，避免与 frontend（5173）冲突。
- 代理：开发期为 H5 提供 `/api`、`/api-docs`、`/swagger-ui`、`/docs` 的代理；小程序端不受影响。

## 7. CI 工作流

- 文件：`.github/workflows/ci.yml`
- 受保护文件守卫：修改根/子项目的 `package.json`、`package-lock.json`、工作流等需在 commit message 含 `[allow-protected-change]` 或给 PR 打标签 `allow-protected-change`。
- 按目录触发：`backend/**`、`frontend/**`、`uniapp/**` 分别触发对应 Job。
- Node 版本策略：优先子项目 `.nvmrc` → 根 `.nvmrc` → 默认 `20.19.0`。
- 前后端任务：
  - frontend/uniapp：安装（锁文件时 `npm ci`）、`lint`、`test`（如有）、`build`
  - backend：JDK 17 + Maven `clean verify`
- 详见：《docs/dev-guidelines/CI与前端双项目说明.md》

## 8. 冗余与目录清理

- 建议删除 `uniapp/index.html`（纯 Vite 项目才需要），并移除 `vite.config.js` 的 `build.rollupOptions.input`。
- 永远不要提交 `node_modules` 下的任何文件；曾清理 `uniapp/node_modules/.package-lock.json`。
- 仅保留有用的示例组件；未引用的组件建议删除。

## 9. 锁文件与安装策略

- 子项目内安装：优先 `npm ci`（有锁文件），否则 `npm install`。
- 当 `package.json` 改动后，需要同步更新 `package-lock.json`：
  - 快速生成锁：`npm install --package-lock-only --ignore-scripts`
  - 碰到 ERESOLVE：请先删除 `node_modules`，再生成锁或执行完整安装以解冲突。
- CI 始终使用 `npm ci` 以保证可复现安装。

## 10. 常见问题与处理

- Uni 插件报错 `uni is not a function`：
  - 原因：插件导出形态不一致或 `node_modules` 与锁/版本不一致。
  - 处理：统一 @dcloudio 版本到同一 vue3 号段；`vite.config.js` 添加导出形态兜底；删除 `node_modules` 后完整安装。
- Lint 提示小程序全局未定义：
  - 已在 `uniapp/eslint.config.js` 声明 `uni`/`wx`/`getApp`/`getCurrentPages`/`App`/`Page`/`Component` 为只读。
- 代理仅 H5 生效：
  - 小程序端访问后端请配置域名白名单或使用云函数；不要依赖 Vite 代理。

## 11. 开发与验证速记

- frontend：
  - `cd frontend && npm ci && npm run lint && npm run dev && npm run build`
- uniapp：
  - `cd uniapp && npm ci && npm run lint && npm run dev`（H5）
  - `npm run dev:wx`（小程序）
- backend：
  - `cd backend && mvn -B -ntp clean verify`

## 12. 变更清单（本轮关键修改）

- 共享工具链：新增 `eslint.config.base.js` 并在两端组合使用。
- uniapp 构建链：`vite.config.js` 切换至 `@dcloudio/vite-plugin-uni`，加导出兜底；端口 5174；H5 代理。
- uniapp 目录规范：`src/main.js` 使用 `createSSRApp`；新增 `src/App.vue` 应用壳；更新 `src/pages.json`；新增 `pages/details/details.vue`；修正导航；移除测试残留。
- DCloud 版本对齐：`@dcloudio/*` 统一到 `3.0.0-4080520251106001`（与 vite 5.2.8 匹配）。
- CI：新增 `uniapp` Job；默认 Node 20.19；受保护文件守卫；路径过滤。

## 13. 后续可选项

- 抽请求适配层：封装 `request`，H5 用 axios，小程序用 `uni.request`，通过条件编译或运行时判断切换。
- 提交前检查：引入 `husky` + `lint-staged`，仅 lint/修复变更文件。
- 工作区模式：若未来需要共享内部库，可引入 npm workspaces，但仍建议保持 frontend/uniapp 构建独立。
