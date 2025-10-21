# # 环境搭建 & 环境速览

## 环境要求

确保你的开发环境已经统一到：
- Java/JDK 17+
- Maven 3.9及以上


## 开发 & 环境搭建

使用 `IDEA` 打开 `backend/`目录，`IDEA` 会为你生成合适的配置文件。


## 版本限制

- 配置目录：`backend/pom.xml`。
- 说明：宽松版本管理，要求Java 17+, Maven 3.9+。

## 跨域联调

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