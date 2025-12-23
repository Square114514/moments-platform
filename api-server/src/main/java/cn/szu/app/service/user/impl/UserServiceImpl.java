package cn.szu.app.service.user.impl;

import cn.szu.app.service.user.UserService;
import org.springframework.stereotype.Service;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.converter.user.UserConverter;
import cn.szu.app.model.dto.user.UserInfoDTO;
import cn.szu.app.model.dto.user.UserUpdateRequestDTO;
import cn.szu.app.model.dto.user.UserUpdateResponseDTO;
import cn.szu.app.model.entity.UserEntity;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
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
    public UserInfoDTO getUserInfoById(Long userId) {
        UserEntity userEntity = userMapper.selectById(userId);
        if (userEntity == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        return UserConverter.toInfoDto(userEntity);
    }

    /**
     * 更新用户信息
     * 
     * 功能：
     * 通过用户的Token更新对应的用户信息
     * 方法：
     * 根据Token和更新请求DTO更新用户信息并返回更新后的用户信息DTO
     */
    @Override
    public UserUpdateResponseDTO updateUserInfoById(Long userId, UserUpdateRequestDTO userUpdateRequestDTO) {
        UserEntity userEntity = userMapper.selectById(userId);
        if (userEntity == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }

        // 更新用户信息
        if (userUpdateRequestDTO.getNickname() != null) {
            userEntity.setNickname(userUpdateRequestDTO.getNickname());
        }
        if(userUpdateRequestDTO.getGender() != null) {
            userEntity.setGender(userUpdateRequestDTO.getGender());
        }
        if(userUpdateRequestDTO.getBirthday() != null) {
            userEntity.setBirthday(userUpdateRequestDTO.getBirthday());
        }
        if (userUpdateRequestDTO.getAvatar() != null) {
            userEntity.setAvatar(userUpdateRequestDTO.getAvatar());
        }
        if(userUpdateRequestDTO.getPhoneNumber() != null) {
            userEntity.setPhoneNumber(userUpdateRequestDTO.getPhoneNumber());
        }
        if(userUpdateRequestDTO.getBio() != null) {
            userEntity.setBio(userUpdateRequestDTO.getBio());
        }

        userMapper.updateById(userEntity);
        return UserConverter.toUpdateResponseDto(userEntity);
    }
}
