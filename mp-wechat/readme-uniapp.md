# mp-wechat 小程序说明

## 环境要求

- Node.js `>=20.19.0 <21.0.0`
- npm `>=10.0.0`

版本约束以 `mp-wechat/package.json` 为准。

## 安装与启动

### H5 调试

```bash
cd mp-wechat
npm ci
npm run dev:h5
```

- 默认地址：`http://localhost:5174`

### 微信小程序调试

```bash
cd mp-wechat
npm ci
npm run dev:wx
```

## 常用命令

```bash
npm run env:check
npm run dev
npm run dev:h5
npm run dev:wx
npm run build:h5
npm run build:wx
npm run lint
npm run lint:fix
```

## 开发代理

配置文件：

- `mp-wechat/vite.config.js`

H5 开发态会将以下路径代理到后端 `http://localhost:8080`：

- `/api`
- `/docs`
- `/api-docs`
- `/swagger-ui`

因此在 H5 调试时，可以直接请求：

```js
get('/api/v2/blogs', { params: { page: 1, size: 10, sort: 'time' } });
```

## 当前页面能力

当前代码中已经落地的页面与能力包括：

- 首页瀑布流动态列表
- 动态详情、评论列表、子回复分页
- 点赞/取消点赞
- 发布动态、编辑动态、媒体上传、草稿恢复
- 登录、注册、资料编辑
- 我的主页、访客主页、关注/粉丝跳转
- 用户搜索页
- 关注/粉丝列表页
- 消息页占位

与当前实现一致的补充说明：

- 用户搜索页已接入用户搜索与关注/取关接口
- 个人主页已接入用户统计接口
- 详情页已接入真实点赞接口，不再是纯 Mock
- 搜索页中的“动态搜索结果”区域当前仍是预留
- 消息页当前仍是占位页

## 页面结构

当前 `pages.json` 中的重要页面包括：

```txt
pages/index/index
pages/details/details
pages/post/post
pages/message/message
pages/profile/profile
pages/profile/editProfile
pages/profile/login
pages/register/register
pages/search/search
pages/follow/list
```

## 依赖管理约定

- 使用 `npm` 作为包管理器
- 使用 `package-lock.json` 作为锁文件
- 团队成员本地安装优先使用 `npm ci`
- 不要在未评审的情况下随意升级依赖版本
