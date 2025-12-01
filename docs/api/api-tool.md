# API 请求工具说明

  
该工具封装了 axios 实例与常用请求方法（get/post/put/delete），统一处理以下内容：

- 统一 baseURL 配置（通过环境变量可切换本地 / 测试 / 线上）
- 所有请求统一设置超时时间
- 请求 / 响应阶段统一日志输出，便于排障
- 对业务代码透明：统一返回 `response.data`
- 支持开发环境走 Vite proxy（保留 `/api` 前缀）与生产环境把 `/api` 映射为后端实际前缀（如 `/wechat`）

### 环境变量示例

```text
# 开发时可不设置，默认走 /api/*（vite proxy）
VITE_API_BASE_URL=                # 生产时设置为后端地址，例如 https://api.example.com

# 全局请求超时（ms）
VITE_API_TIMEOUT=10000

```

### 核心文件

- **axiosInstance.js**：axios 实例、baseURL、timeout、请求/响应拦截器、日志、开发/生产下的 `/api` 重写逻辑
- **request.js**：get/post/put/delete 四个方法，内部统一调用 axiosInstance 并返回 response.data，统一错误抛出

### 使用示例

```js
import api from '@/api/request'; //引入request.js

// GET 示例
const data = await api.get('/api/wechat/hello');
// 或
const data2 = await get('/api/wechat/hello');

// POST 示例
const created = await api.post('/api/admin/items', { name: '测试' });
// 或
await post('/api/admin/items', { name: '测试' });
```

### 调试与排查

- 开发时先确认 vite dev server 有正确的 proxy（admin-web: `/api` -> rewrite `/admin` / `/wechat`）

- 在浏览器 Network 面板观察请求 URL：
  
  - 开发：应看到请求发到 `http://localhost:5173/api/...`，vite 终端会显示转发目标
  - 生产：请求发到 `https://api.example.com/admin/...` 或 `.../wechat/...`

- 当返回 HTML（index.html）时，说明代理没命中或后端没有对应路由

- 可选：本地 Mock（快速调试）
  
  - 在 `.env.development` 设置 `VITE_USE_MOCK=true`，并在 `request.js` 中添加简易 mock 分支，返回固定数据以脱离后端进行前端调试


