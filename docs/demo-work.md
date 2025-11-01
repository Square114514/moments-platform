# demo-work 分工

## 注意点

### 配置与接口对接

完成开发任务前，请仔细阅览：[user-demo-temp.md](./api/user-demo-temp.md)

前后端**数据传输对象(DTO)** 请对齐，否则一律不给通过

另外，配置可能有所更新，请注意安装依赖：

```bash
# 前端
# 在 frontend/ 目录
npm ci

# 后端
# 使用 IDEA 打开 pom.xml，更新一下依赖
```

### 新增工具依赖说明

前端新增使用：

- vuex
- router

后端新增使用：

- MyBatis Plus
- Lombok

## 前端

前端同学，模仿：[Element Plus Admin](https://element-plus-admin.cn/)，完成三个内容：

- 用户管理：`frontend\src\views\authorization\User.vue`
- 分析页：`frontend\src\views\home\Analysis.vue`
- 工作台：`frontend\src\views\home\Workplace.vue`

具体要求在文档：[frontend-ui-reference.md](./frontend-ui-reference.md) 中已经写明，请至少达到70%的还原度。所有数据可硬编码进去，也可以使用`frontend\src\api\fakeApi.js`中提供的`GET/POST`等工具，模拟向后端发送请求。

> 注1：`fakeApi.js` 暂未测试，使用时若出现问题请及时在群里反馈；
> 注2：已提供一个极简导航栏，由 @陈思宇 完成，开发只需要完成对应的VUE占位符即可；

## 后端

后端同学，完成三个模块(TODO注释已注明任务)：

- controller层：完成`cn.szu.app.controller.UserController`
- service层：完成`cn.szu.app.service.UserServiceImpl`
- mapper、数据库与handler：
  - 完成建表sql语句：`cn/szu/app/sql/createUserTable.sql`
  - 完成全局异常捕获：`cn.szu.app.handler.GlobalExceptionHandler`
  - 完成mapper(BaseMapper已经够用，一帮无需编写这个mapper，若serivce层要求新增，根据需求添加):`cn.szu.app.mapper.AppUserMapper`

> 注：后端暂定使用 MySQL 数据库
