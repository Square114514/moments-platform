# 开发环境统一与校验

本仓库提供统一的版本约束与校验脚本，目标是让每位同学在任意系统（Windows/macOS/Linux）获得一致的本地开发体验。

## 版本要求（统一约束）
- Node.js: 20.19.x（npm 10+）
- JDK: 17+
- Maven: 3.9+（统一使用各自电脑上的系统 Maven）

## 约束来源
- Node 版本：根目录 `.nvmrc` 固定为 20.19.0；`package.json` 的 `engines` 要求 `>=20.19 <21`；`scripts/verify_env.js` 会在安装前校验。
- JDK/Maven版本：`backend\pom.xml`约束了与`JDK`与`MVN`版本。
- 行尾/缩进：`.editorconfig` 与 `.gitattributes` 已统一（大多数文本文件 LF；Windows 脚本 .bat/.cmd 使用 CRLF）。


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
### 前端
在仓库根目录执行：

```bash
npm run env:check
```

脚本将检查 Node/npm版本、检测Java/Maven可用性。

### 后端
只需要成功运行起`HealthController`。

