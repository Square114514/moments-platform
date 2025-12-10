package cn.szu.app.service;

import cn.szu.app.model.dto.UserInfoDTO;

public interface UserService {
    /**
     * 获取用户信息
     * @param token 用户的Token
     * @return 用户信息DTO
     */
    UserInfoDTO getUserInfoByToken(String token);
}
