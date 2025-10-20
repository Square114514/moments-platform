package cn.szu.app.controller;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("message", "pong");
    }

    // 可选：演示 POST 回显
    @PostMapping("/echo")
    public Map<String, String> echo(@RequestBody Map<String, String> body) {
        return Map.of("youSaid", body.getOrDefault("text", ""));
    }
}
