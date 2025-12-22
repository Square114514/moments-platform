package cn.szu.app.service.auth;

import cn.szu.app.model.dto.auth.UserLoginRequestDTO;
import cn.szu.app.model.dto.auth.UserLoginResponseDTO;
import cn.szu.app.model.dto.auth.UserRegisterRequestDTO;
import cn.szu.app.model.dto.auth.UserRegisterResponseDTO;

public interface AuthService {
    /**
     * 用户注册
     * @param requestDTO 注册请求数据
     * @return 注册成功返回的用户信息
     */
    UserRegisterResponseDTO register(UserRegisterRequestDTO requestDTO);

    /**
     * 用户登录
     * @param requestDTO 登录请求信息
     * @return 登录成功返回的信息
     */
    UserLoginResponseDTO login(UserLoginRequestDTO requestDTO);

    /**
     * 用户登出
     * @param token 用户的Token
     */
    void logout(String token);
}
