package cn.szu.app.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.common.ErrorCode;
import cn.szu.app.common.utils.TokenUtils;
import cn.szu.app.model.dto.UserInfoDTO;
import cn.szu.app.service.UserService;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 获取用户信息
     * 
     * @param authHeader 用户的请求头中的Authorization字段
     * @return 统一响应格式，包含用户信息
     */
    @GetMapping("me")
    public ApiResponse<UserInfoDTO> getUserInfo(@RequestHeader("Authorization") String authHeader) {
        // 使用TokenUtils解析Bearer Token
        String token = TokenUtils.resolveBearerToken(authHeader);
        // 1.检查token是否能解析出来
        if (token == null) {
            // token解析失败，返回未授权错误
            return ApiResponse.fail(ErrorCode.UNAUTHORIZED);
        }
        // 2.通过token获取用户信息
        UserInfoDTO userInfo = userService.getUserInfoByToken(token);
        // 3. 检查Service层返回的用户信息是否为空
        if (userInfo != null) {
            return ApiResponse.ok(userInfo);
        }
        return ApiResponse.fail(ErrorCode.UNAUTHORIZED);
    }
}
