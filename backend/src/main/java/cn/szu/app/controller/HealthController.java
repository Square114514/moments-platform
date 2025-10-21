package cn.szu.app.controller;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/health")
public class HealthController {
    // 连通 Ping 测试
    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("message", "pong");
    }

    // 演示 POST 回显
    @PostMapping("/echo")
    public Map<String, String> echo(@RequestBody Map<String, String> body) {
        return Map.of("youSaid", body.getOrDefault("text", ""));
    }
}
