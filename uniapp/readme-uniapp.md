# Uniapp — 框架与依赖说明

此文档说明本 `uniapp` 项目如何约束依赖版本、维护者如何更新依赖、队员如何在本地按项目规范更新依赖。

> 注：本仓库当前以 `npm` 为包管理器（请以 `package.json` 与 `package-lock.json` 为准）

---

## 项目重要文件

- `package.json`：声明依赖与脚本
- `package-lock.json`：精确记录最终安装的依赖树，保证可复现安装；必须提交并随 `package.json` 一起变更
- `.npmrc`：项目级 npm 配置，例如 `save-exact=true(保存行为)`、`registry(下载源)`
- `.nvmrc`：用于约束 Node 版本，便于使用 nvm 切换
- `vite.config.js`：用于配置 dev server、预打包（`optimizeDeps.include`）与入口 `rollupOptions.input` 等

## 如何约束依赖版本

1. `package.json`：记录直接依赖的版本范围或精确版本,维护者修改此文件来升级/添加/移除依赖

2. `package-lock.json`：记录每次安装解析出的具体版本。团队成员与 CI 应以此为唯一真实来源。合并依赖变更时必须包含此文件

3. `.npmrc`：可以强制 `save-exact=true`（在 `npm install --save` 时保存精确版本），还可指定 `registry`下载源

4. `.nvmrc`：约束 Node 版本，防止不同 Node 导致安装或构建差异。
- 维护者通过 `package.json` 声明意图并用 `npm install` 生成 `package-lock.json`

- 队员通过 `npm ci` 严格按 `package-lock.json` 恢复依赖

---

## 维护者（如何安全更新依赖）

维护者负责修改 `package.json` 并提交与之对应的 `package-lock.json`

1. 新分支与检查：

```powershell
cd uniapp
git switch -c chore/update-deps-YYYYMMDD    #创建新分支
npx npm-check-updates    # 查看可更新项（可选）
```

2. 更新依赖并生成 lockfile（两种常用做法）：
   
   A. 修改单个依赖（推荐，风险小）
   
   例如：

```powershell
npm install lodash@4.17.21 --save
# 或 dev 依赖
npm install jest@29.0.0 --save-dev
```

    B. 将 `package.json` 中多项一次性升级（谨慎）

```powershell
npx npm-check-updates -u
npm install
```

3. 验证：

```powershell
npm run lint
npm run build:h5
```

4. 提交并创建 PR（必须包含 lockfile）：

```powershell
git switch -c chore/更新uniapp依赖  #创建分支
git add package.json package-lock.json
git commit -m "chore: update dependencies"
git push origin 
```

在 PR 描述中列清要点与风险，CI 必须通过（lint/tests/build）后方可合并。

---

## 队员（如何在本地更新/还原依赖）

当维护者合并了依赖更新 PR 后，队员在本地应按下列步骤严格还原：

```powershell
cd uniapp
git switch main
git pull origin main 
# 使用 lockfile 精确安装（强烈推荐）
npm ci
# 启动开发并验证
npm run dev
npm run lint
```

说明：`npm ci` 会删除现有 `node_modules` 并精确安装 `package-lock.json` 中定义的版本，保证与维护者一致。



---

## 初次环境搭建

1. 切换到nodejs 20.19.0

```powershell
nvm use 20.19.0
```

2.进入uniapp/ 目录并更新

```powershell
cd uniapp
npm ci
```

3. 启动开发

```powershell
npm run dev
# 或按平台： npm run dev:h5 / npm run dev:wx
```

---

## 常用 npm scripts 命令

| 命令                 | 功能        | 说明                           |
| ------------------ |:---------:| ---------------------------- |
| `npm run dev`      | 启动开发模式    | 启动 UniApp 默认平台的开发模式，便于调试项目   |
| `npm run dev:h5`   | H5 开发模式   | 启动 UniApp H5 平台开发模式，在浏览器中预览  |
| `npm run dev:wx`   | 微信小程序开发模式 | 启动 UniApp 微信小程序平台开发模式        |
| `npm run build`    | 构建项目      | 构建默认平台的发布版本                  |
| `npm run build:h5` | 构建 H5 平台  | 构建 H5 平台的发布版本                |
| `npm run build:wx` | 构建微信小程序   | 构建微信小程序平台的发布版本               |
| `npm run lint`     | 代码检查      | 使用 ESLint 检查项目代码规范，发现语法或风格问题 |

## 常见问题与排查

- ERESOLVE（peer dependency 冲突）：
  - 优先由维护者调整冲突的版本；临时可用 `npm install --legacy-peer-deps`（不推荐长期使用）。
- E404（找不到包）：
  - 检查包名是否正确（例如 Uniapp 包通常在 `@dcloudio/*` 命名空间），并检查 `.npmrc` 的 `registry` 是否正确指向公共或私有源。
- 缺少 `package-lock.json`：
  - 维护者应运行 `npm install` 或 `npm install --package-lock-only` 生成并提交锁文件。
- Dev server 可访问性（localhost 找不到页面）：
  - 确认 dev 服务监听地址（ipv4/ipv6）。可在 `vite.config.js` 中设置 `server.host = '0.0.0.0'` 或使用 `npm run dev -- --host 0.0.0.0`，并检查防火墙/代理设置。

---

## 重要准则 & 团队约定

1. 只保留一种锁文件策略（本项目使用 `package-lock.json`）
2. 维护者负责变更和提交 `package.json` 和 `package-lock.json`，在 PR 描述中列出关键的版本升级与兼容性注意点
3. 队员只在合并后用 `npm ci` 恢复依赖，禁止随意运行 `npm install` 生成不同的 lock 状态
