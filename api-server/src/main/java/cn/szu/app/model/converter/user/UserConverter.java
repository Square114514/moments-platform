package cn.szu.app.model.converter.user;

import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.model.dto.user.UserInfoDTO;
import cn.szu.app.model.dto.user.UserUpdateResponseDTO;
import cn.szu.app.model.entity.UserEntity;

public class UserConverter {

    /**
     * 将User实体转换为用户信息DTO
     * @param userEntity User实体
     * @return 用户信息DTO
     */
    public static UserInfoDTO toInfoDto(UserEntity userEntity) {
        if (userEntity == null) {
            return null;
        }
        UserInfoDTO userInfoDto = new UserInfoDTO();
        userInfoDto.setUserId(userEntity.getUserId());
        userInfoDto.setAccount(userEntity.getAccount());
        userInfoDto.setNickname(userEntity.getNickname());
        userInfoDto.setGender(userEntity.getGender());
        userInfoDto.setBio(userEntity.getBio());
        userInfoDto.setBirthday(userEntity.getBirthday());
        userInfoDto.setAvatar(userEntity.getAvatar());
        userInfoDto.setPhoneNumber(userEntity.getPhoneNumber());
        if(userEntity.getRegistrationDate() != null) {
            userInfoDto.setRegistrationDate(DateFormatUtils.formatLocalDateTime(userEntity.getRegistrationDate()));
        }
        return userInfoDto;
    }

    /**
     * 将User实体转换为用户更新响应DTO
     * @param userEntity
     * @return
     */
    public static UserUpdateResponseDTO toUpdateResponseDto(UserEntity userEntity) {
        if (userEntity == null) {
            return null;
        }
        UserUpdateResponseDTO responseDTO = new UserUpdateResponseDTO();
        responseDTO.setUserId(userEntity.getUserId());
        responseDTO.setNickname(userEntity.getNickname());
        responseDTO.setGender(userEntity.getGender());
        responseDTO.setBirthday(userEntity.getBirthday());
        responseDTO.setBio(userEntity.getBio());
        responseDTO.setAvatar(userEntity.getAvatar());
        responseDTO.setPhoneNumber(userEntity.getPhoneNumber());
        if(userEntity.getRegistrationDate() != null) {
            responseDTO.setRegistrationDate(DateFormatUtils.formatLocalDateTime(userEntity.getRegistrationDate()));
        }
        if(userEntity.getUpdateTime() != null) {
            responseDTO.setUpdateTime(DateFormatUtils.formatLocalDateTime(userEntity.getUpdateTime()));
        }
        return responseDTO;
    }

}
