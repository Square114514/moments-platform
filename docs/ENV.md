# 开发环境统一与校验

本仓库提供统一的版本约束与校验脚本，目标是在 Windows / macOS / Linux 获得一致的本地开发体验。适用于前端（Vue + Vite）与后端（Spring Boot）。

## 版本要求（统一约束）

- Node.js：20.19.x（npm 10+）
- JDK：17+
- Maven：3.9+（使用系统 Maven）

## 约束来源

- Node 版本：根目录 `.nvmrc` 固定为 `20.19.0`；根 `package.json` 中 `engines` 要求 `>=20.19 <21` 且 `npm >=10`；`.npmrc` 设置 `engine-strict=true`；安装前由 `scripts/verify_env.js` 进行校验。
- JDK / Maven：`backend/pom.xml` 使用 `maven-enforcer-plugin` 要求 Java 17+、Maven 3.9+。
- 行尾 / 缩进：`.editorconfig` 与 `.gitattributes` 已统一（大多数文本文件 LF；Windows 的 .bat/.cmd 使用 CRLF）。

## 安装建议

- Windows：
  - Node：使用 nvm-windows 安装并切换到 `20.19.0`（https://github.com/coreybutler/nvm-windows）。
  - JDK：安装 Temurin 17（https://adoptium.net/），确保 `java -version` 可用。
  - Maven：安装 Maven 3.9+ 并确保 `mvn -v` 可用。
- macOS / Linux：
  - Node：使用 `nvm` 安装并切到 `20.19.0`（`nvm install 20.19.0 && nvm use`）。
  - JDK：Temurin 17 或使用 `sdkman` 安装 Java 17。
  - Maven：系统 Maven 3.9+。

## 一键环境校验

在仓库根目录执行：

```bash
npm run env:check
```

说明：安装依赖时也会通过根 `package.json` 的 `preinstall` 自动执行同一校验，检查 Node/npm 版本并探测 Java/Maven 可用性。

## 前端开发

在 `frontend/` 目录：

```bash
nvm use 20.19.0 # 若 Node 版本已匹配可忽略
npm ci
npm run dev
```

- 代理联调：`/api` 代理到 `http://localhost:8080`（见 `frontend/vite.config.js`）。
  - 调用示例：`fetch('/api/health/ping')` → 实际转发到 `http://localhost:8080/health/ping`。
- 版本约束：`frontend/package.json` 同样设置了 `engines` 和 `preinstall` 预检，需满足 Node 20.19.x 与 npm 10+。

## 后端开发

在 `backend/` 目录：

```bash
mvn spring-boot:run
```

- 健康检查：访问 `GET http://localhost:8080/health/ping` 应返回 `{"message":"pong"}`。
- 代理联调：配合前端做代理联调，使用纯路径，避免使用 `/api/ping` 等带 `/api` 前缀的路径。
- 版本约束：`backend/pom.xml` 中 `maven-enforcer-plugin` 要求 Java 17+ 与 Maven 3.9+。

## 常见问题排查

- Node 版本不匹配：使用 nvm（或 nvm-windows）切换到 `20.19.0`。
- npm 版本低于 10：执行 `npm i -g npm@10` 升级。
- 未安装 Java / Maven：安装后确保 `java -version`、`mvn -v` 正常输出，并检查环境变量（PATH、JAVA_HOME）。
- 端口占用：
  - 前端可调整 Vite 端口或关闭占用进程。
  - 后端可调整 Spring Boot 端口或关闭占用进程。
