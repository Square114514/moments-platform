package cn.szu.app.model.converter;

import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.model.dto.UserInfoDTO;
import cn.szu.app.model.entity.UserEntity;

public class UserConverter {

    /**
     * 将User实体转换为用户信息DTO
     * @param userEntity User实体
     * @return 用户信息DTO
     */
    public static UserInfoDTO toDto(UserEntity userEntity) {
        if (userEntity == null) {
            return null;
        }
        UserInfoDTO userInfoDto = new UserInfoDTO();
        userInfoDto.setUserId(userEntity.getUserId());
        userInfoDto.setAccount(userEntity.getAccount());
        userInfoDto.setNickname(userEntity.getNickname());
        userInfoDto.setAvatar(userEntity.getAvatar());
        userInfoDto.setPhoneNumber(userEntity.getPhoneNumber());
        if(userEntity.getRegistrationDate() != null) {
            userInfoDto.setRegistrationDate(DateFormatUtils.formatLocalDateTime(userEntity.getRegistrationDate()));
        }
        return userInfoDto;
    }

}
