package cn.szu.app.service;

import org.springframework.stereotype.Service;

import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.converter.UserConverter;
import cn.szu.app.model.dto.UserInfoDTO;
import cn.szu.app.model.entity.UserEntity;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final TokenManager tokenManager;
    public UserServiceImpl(UserMapper userMapper, TokenManager tokenManager) {
        this.userMapper = userMapper;
        this.tokenManager = tokenManager;
    }
    /**
     * 获取用户信息
     * 
     * 功能：
     * 通过用户的Token获取对应的用户信息
     * 方法：
     * getUserInfoByToken(String token): 根据Token获取用户信息DTO
     */
    @Override
    public UserInfoDTO getUserInfoByToken(String token) {
        // 1. 通过TokenManager获取SessionInfo
        SessionInfo sessionInfo = tokenManager.getSession(token);
        if (sessionInfo == null) {
            return null; // token无效或已过期
        }
        // 2. 通过SessionInfo获取用户ID
        Long userId = sessionInfo.getSubjectId();
        // 3. 根据userId从数据库中查询用户信息
        UserEntity userEntity = userMapper.selectById(userId);
        if (userEntity == null) {
            return null; // 用户不存在
        }
        // 4. 将UserEntity转换为UserInfoDTO并返回
        UserInfoDTO userInfoDTO = UserConverter.toDto(userEntity);
        return userInfoDTO;
    }
}
