# 后台管理系统任务

## 概述
参考：[Element Plus Admin](https://element-plus-admin.cn/)

我们参考该后台管理系统，完成一个简易管理系统。暂不实现夜间模式，但需保留后续扩展能力。

### 目标功能
- 首页 / 数据页
  - 数据文字呈现区域
  - 数据饼状图
  - 数据条形图
  - 数据折线图
- 首页/工作台
- 用户管理页面

---

## 具体要求

### 0. 页面框架（已准备了一个极简版）

#### 总览

关注蓝色矩形部分，红色矩形部分我们不做。

![image-20251027112148551](./assets/frontend-ui-reference/image-20251027112148551.png)

#### 侧边栏

**概览：**  
![image](./assets/frontend-ui-reference/image-20251027105559455.png)

**组件一：**  
![image](./assets/frontend-ui-reference/image-20251027105626195.png)
- 可自定义文字
- 支持多项展开/折叠
- 列目可链接到路由

**组件二：**  
![image](./assets/frontend-ui-reference/image-20251027105730173.png)
- 自定义 Logo、标题文字
- 点击跳转首页

#### 导航栏

**概览：**  
<img src="./assets/frontend-ui-reference/image-20251027105833450.png" alt="image" style="zoom: 50%;" />

**组件一（侧边栏开关）：**  
![image](./assets/frontend-ui-reference/image-20251027105848563.png)

- 与侧边栏联动，点击可展开/收起侧边栏

**组件二：**  
![image](./assets/frontend-ui-reference/image-20251027105920562.png)

- 显示当前导航位置（依据 URL）
- 非当前页可点击跳转
- 可点击文字悬浮蓝色高亮

**组件三（用户区）：**  
![image](./assets/frontend-ui-reference/image-20251027110114047.png)
- 忽略红色方块内的内容（不实现）
- 显示头像与昵称（均可自定义）

#### 内容区

- 内容区域根据链接加载特定内容，可根据侧边栏位置做弹性变化

---

### 1. 首页 / 数据页

**概览：**  
![image](./assets/frontend-ui-reference/image-20251027103508342.png)  

> 注：红色矩形部分为“历史记录”，不做。

**整体布局（首页开发同学关注此区域）：**  
![image](./assets/frontend-ui-reference/image-20251027103628610.png)

**组件一（统计卡片）：**  
![image](./assets/frontend-ui-reference/image-20251027103659193.png)
- 图标、文字、数据均由外部传入可配置
- 背景色可自定义，默认白色
- 悬浮出现阴影；图标可选替换（下图为参考，与上图对比）：  
  ![image](./assets/frontend-ui-reference/image-20251027105006820.png)

**组件二（饼图）：**  
![image](./assets/frontend-ui-reference/image-20251027103724497.png)
- 后端返回数据驱动渲染
- 悬浮出现阴影

**组件三（柱状图）：**  
![image](./assets/frontend-ui-reference/image-20251027103740118.png)
- 后端返回数据驱动渲染
- 悬浮出现阴影

**组件四（折线图）：**  
![image](./assets/frontend-ui-reference/image-20251027103754753.png)
- 后端返回数据驱动渲染
- 悬浮出现阴影

---

### 2. 用户管理系统（以“部门管理”替代）

**概览：**  
![image](./assets/frontend-ui-reference/image-20251027103925999.png)

**开发关注区域：**  
![image](./assets/frontend-ui-reference/image-20251027104023172.png)

**组件一（筛选标签/入口卡）：**  
![image](./assets/frontend-ui-reference/image-20251027104100697.png)
- 可自定义背景、文字与文字颜色
- 悬浮出现白色高亮  
  ![image](./assets/frontend-ui-reference/image-20251027105213512.png)
- 点击出现黑色阴影高亮  
  ![image](./assets/frontend-ui-reference/image-20251027105237805.png)

**组件二（查询区）：**  
![image](./assets/frontend-ui-reference/image-20251027104646266.png)
- 点击“查询”按钮提交请求

**组件三（数据表格）：**  
![image](./assets/frontend-ui-reference/image-20251027104133419.png)
- 表格呈现数据
- 支持分页；分页数据向后端请求



### 3. 首页/工作台

根据参考网页，自由发挥
