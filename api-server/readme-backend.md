# 环境搭建/说明 & 架构说明 & 依赖工具

## 环境搭建/说明

### 环境要求

确保你的开发环境已经统一到：

- Java/JDK 17+
- Maven 3.9及以上

### 开发 & 环境搭建

使用 `IDEA` 打开 `backend/`目录，`IDEA` 会为你生成合适的配置文件。

### 版本限制

- 配置目录：`backend/pom.xml`。
- 说明：宽松版本管理，要求Java 17+, Maven 3.9+。

### 快速运行

`IEAD` 提供了运行的可视化操作，可直接直接点击三角形按钮运行。

或者切换到 `backend/` 目录下，使用：

```bash
mvn spring-boot:run
```

### 跨域联调

为配合前端做跨域联调，`Controller` 映射避免使用前缀 `/api`。

示例代码：

```java
@RestController
@RequestMapping("/health") // 避免使用 "/api"
public class HealthController {
    // 连通 Ping 测试
    @GetMapping("/ping") // 避免使用 "/api/ping"
    public Map<String, String> ping() {
        return Map.of("message", "pong");
    }
}
```

### API 与 文档

我们使用 `Springdoc` 管理`API`，访问：

- `localhost:8080/docs`: 可视化`UI`界面
- `localhost:8080/api-docs`: 返回`API`的`JSON`数据

## 后端架构

### 架构总览

```txt
cn.szu.app
├── controller      # HTTP 接口层
├── service         # 用例编排 & 事务边界
│   └── impl
├── mapper          # MP 的 Mapper 接口（继承 BaseMapper）
├── model
│   ├── entity      # 与表对应的实体
│   ├── dto         # 对外的请求/响应数据模型
│   └── convert     # 可选：对象转换（手写/MapStruct）
├── common          # 异常、错误码、统一返回模型、分页模型、工具
├── config          # MyBatis-Plus 配置（分页、逻辑删、自动填充等）
└── Application     # 启动类

```

### 层级说明

#### Controller

Controller应做：

- 路由定义、参数绑定、数据校验
- 调用Service执行业务用例
- 最终应统一返回模型封装
- 通常情况，接收的请求体应是DTO而非Entity

Controller不应：

- 不做业务逻辑
- 不访问数据库
- 不管事务（失败回滚由 Service 负责）

#### Service

Service应做：

- 安排业务流程（先做什么后做什么）
- 定义事务边界（如果出错就回滚）
- 做业务规则判断

Service不应：

- 直接返回数据库对象（不要暴露内部结构，应返回DTO）
- 直接响应 HTTP（Controller 负责）
- 拼写 SQL（Mapper 负责）

#### Mapper

- 调用数据库
- 做简单查询、分页
- 不参与业务逻辑
- 不接触 Controller 或 HTTP 参数

#### DTO

该层定义模型，这些模型：

- 表示外部请求的数据格式
- 帮助 Controller 接收参数

#### Convert

负责对象之间的转化

#### Common

该层定义通用工具、返回模型：

- 定义通用响应体
- 定义异常、错误码、工具类

#### Application

启动类，整个程序入口

## 依赖 & 工具

### Spring Boot Web (`spring-boot-starter-web`)

提供内嵌 Web 容器与 MVC 能力，支持 RESTful 接口、JSON 序列化等。

### Springdoc OpenAPI (`springdoc-openapi-starter-webmvc-ui`)

自动生成 API 文档，可直接通过浏览器访问：

- Swagger UI: [http://localhost:8080/docs](http://localhost:8080/docs)
- OpenAPI JSON: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

**最小样例：**

```java
// 只需在 Controller 上使用标准注解即可被自动识别
@RestController
@RequestMapping("/api")
public class ExampleController {
  @GetMapping("/hello")
  public Map<String, String> hello() {
    return Map.of("message", "Hi from OpenAPI!");
  }
}
```

### MyBatis-Plus（Starter、JSQLParser、拦截器）

简化 CRUD、分页与乐观锁实现。

**最小样例：**

```java
// 实体类
@Data
@TableName("user")
public class User {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String name;
}

// Mapper 接口
@Mapper
public interface UserMapper extends BaseMapper<User> {}

// 分页查询
Page<User> page = new Page<>(1, 10);
Page<User> result = userMapper.selectPage(page, null);
```

**分页插件配置：**

```java
@Configuration
public class MybatisPlusConfig {
  @Bean
  public MybatisPlusInterceptor interceptor() {
    MybatisPlusInterceptor i = new MybatisPlusInterceptor();
    i.addInnerInterceptor(new PaginationInnerInterceptor());
    return i;
  }
}
```

### Lombok (`lombok`)

简化样板代码（自动生成 getter/setter、构造函数、toString 等）。

> 注意：IDE 需安装 Lombok 插件并启用注解处理。

**最小样例：**

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Book {
  private String title;
  private String author;
}
```

### MySQL Connector/J (`mysql-connector-j`)

JDBC 驱动，用于连接 MySQL 数据库。

## Jakarta Validation（随 Spring Boot Web 提供）

用于 DTO 参数校验（`@Valid`、`@NotBlank`、`@Size` 等）。

**最小样例：**

```java
@Data
public class UserDTO {
  @NotBlank @Size(min = 2, max = 20)
  private String nickname;
}

@PostMapping("/user")
public ApiResponse<?> create(@Valid @RequestBody UserDTO dto) {
  return ApiResponse.ok("Valid nickname: " + dto.getNickname());
}
```

当参数无效时，Spring 会自动返回 400 错误。
