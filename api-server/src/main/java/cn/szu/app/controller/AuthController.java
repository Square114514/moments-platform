package cn.szu.app.controller;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.common.auth.PublicApi;
import cn.szu.app.common.utils.TokenUtils;
import cn.szu.app.model.dto.auth.UserLoginRequestDTO;
import cn.szu.app.model.dto.auth.UserLoginResponseDTO;
import cn.szu.app.model.dto.auth.UserRegisterRequestDTO;
import cn.szu.app.model.dto.auth.UserRegisterResponseDTO;
import cn.szu.app.service.auth.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 
 * 处理用户注册和登录请求
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 用户注册
     * 
     * @param req 注册请求DTO
     * @return 统一响应格式，包含注册成功的用户信息
     */
    @PublicApi
    @PostMapping("/register")
    public ApiResponse<UserRegisterResponseDTO> register(
            @Valid @RequestBody UserRegisterRequestDTO req) {
        UserRegisterResponseDTO result = authService.register(req);
        return ApiResponse.ok(result);
    }

    /**
     * 用户登录
     * 
     * @param req 登录请求DTO
     * @return 统一响应格式，包含token和用户信息
     */
    @PublicApi
    @PostMapping("/login")
    public ApiResponse<UserLoginResponseDTO> login(
            @Valid @RequestBody UserLoginRequestDTO req) {

        UserLoginResponseDTO result = authService.login(req);
        return ApiResponse.ok(result);
    }

    /**
     * 用户登出
     * 
     * @param authHeader 用户的请求头中的Authorization字段
     * @return 统一响应格式，表示登出成功
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader("Authorization") String authHeader) {
        // 使用TokenUtils解析Bearer Token
        String token = TokenUtils.resolveBearerToken(authHeader);
        if(token != null) {
            authService.logout(token);
        }
        return ApiResponse.ok();
    }
}
