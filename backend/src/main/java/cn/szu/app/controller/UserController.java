package cn.szu.app.controller;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.model.dto.UserCreateDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/users")
public class UserController {

  // TODO: 注入 UserService，并在方法内调用服务层
  // private final UserService userService;
  // public UserController(UserService userService) { this.userService = userService; }

  @PostMapping
  public <T> ApiResponse<T> create(@Valid @RequestBody UserCreateDTO dto) {
    // TODO: 调用 userService.create(dto) -> 返回主键 ID
    // TODO: 返回统一响应：return ApiResponse.ok(id);
    return null; // 占位返回
  }

  @GetMapping
  public <T> ApiResponse<T> getUserList(@Valid @RequestHeader int page, @Valid @RequestHeader int size) {
    // TODO: 返回用户列表
    return null;
  }

  @GetMapping("/{id}")
  public <T> ApiResponse<T> getUserById(@Valid @PathVariable Long id) {
    // TODO: 调用 userService.getById(id) -> 返回 UserRespDTO
    // TODO: 返回统一响应：return ApiResponse.ok(dto);
    return null; // 占位返回
  }
}
