package cn.szu.app.controller;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.model.dto.UserCreateDTO;
import cn.szu.app.model.dto.UserRespDTO;
import cn.szu.app.model.dto.UserUpdateDTO;
import cn.szu.app.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 所有返回体，使用 cn.szu.app.common 包下的ApiResponse 与 ErrorCode
 */

@RestController
@RequestMapping("/admin/users")
public class UserController {

  // TODO: 注入 UserService，并在方法内调用服务层
  private final UserService userService;
  public UserController(UserService userService) { this.userService = userService; }

  @GetMapping
  public ApiResponse<IPage<UserRespDTO>> getUserList(@RequestParam int page, @RequestParam int pageSize, @RequestParam(required = false) String keyword) {
    // 返回用户列表(分页数据)

    if (page <= 0) page = 1;
    if (pageSize <= 0) pageSize = 10;
    if (pageSize > 100) pageSize = 100;

    IPage<UserRespDTO> resultPage = userService.page(page, pageSize, keyword);

    return ApiResponse.ok(resultPage);
  }

  @GetMapping("/{id}")
  public ApiResponse<UserRespDTO> getUserById(@Valid @PathVariable Long id) {
    // TODO: 调用 userService.getById(id) -> 返回 UserRespDTO

    UserRespDTO resultUser = userService.getById(id);

    // TODO: 返回统一响应：return ApiResponse.ok(dto);

    if (resultUser == null) {
        return ApiResponse.fail(1001, "用户不存在");
    }
    return ApiResponse.ok(resultUser);
  }

  @PostMapping
  public ApiResponse<Long> create(@Valid @RequestBody UserCreateDTO dto) {
    // TODO: 调用 userService.create(dto) -> 返回主键 ID

    Long resultId = userService.create(dto);

    // TODO: 返回统一响应：return ApiResponse.ok(id);

    return ApiResponse.ok(resultId);
  }

  @PutMapping("/{id}")
  public ApiResponse<UserRespDTO> update(@Valid @PathVariable Long id, @Valid @RequestBody UserUpdateDTO dto) {
    // TODO: 补全更新用户数据方法

    if (id.equals(dto.getId())){
      userService.update(dto);
      return ApiResponse.ok();
    } else {
      return ApiResponse.fail(400, "参数错误");
    }
  }

  @DeleteMapping("/{id}")
  public ApiResponse<UserRespDTO> delete(@Valid @PathVariable Long id) {
    // TODO: 补全删除用户数据方法

    userService.deleteLogical(id);
    return ApiResponse.ok();
  }

}
