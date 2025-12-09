package cn.szu.app.model.converter;

import org.springframework.beans.BeanUtils;

import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.model.dto.UserLoginResponseDTO; // 修正：Respoense → Response
import cn.szu.app.model.dto.UserRegisterRequestDTO;
import cn.szu.app.model.dto.UserRegisterResponseDTO;
import cn.szu.app.model.entity.UserEntity;

/**
 * User对象转换器，实现DTO与Entity之间的转换
 */
public class AuthConverter {

    /**
     * 将注册请求DTO转换为User实体
     *
     * @param registerDto 注册请求DTO
     * @return User实体
     */
    public static UserEntity toEntity(UserRegisterRequestDTO registerDto) {
        if (registerDto == null) {
            return null;
        }
        UserEntity userEntity = new UserEntity();
        // 基本属性映射（注意字段名对应关系）
        userEntity.setAccount(registerDto.getAccount()); // DTO的account对应Entity的account
        userEntity.setNickname(registerDto.getNickname());
        userEntity.setPhoneNumber(registerDto.getPhoneNumber());
        // 注意：passwordHash字段需要在Service层单独处理（加密后赋值），这里不直接转换
        return userEntity;
    }

    /**
     * 将User实体转换为注册响应DTO
     *
     * @param userEntity User实体
     * @return 注册响应DTO
     */
    public static UserRegisterResponseDTO toRegisterDto(UserEntity userEntity) {
        if (userEntity == null) {
            return null;
        }
        UserRegisterResponseDTO responseDto = new UserRegisterResponseDTO();
        // 使用BeanUtils复制同名属性（注意字段名对应关系）
        BeanUtils.copyProperties(userEntity, responseDto);
        // 特殊字段处理：Entity的account对应DTO的account
        responseDto.setAccount(userEntity.getAccount());
        return responseDto;
    }

    /**
     * 将User实体转换为登录响应DTO
     *
     * @param userEntity User实体
     * @param token      生成的认证令牌
     * @return 登录响应DTO
     */
    public static UserLoginResponseDTO toLoginDto(UserEntity userEntity, String token) {
        if (userEntity == null) {
            return null;
        }
        UserLoginResponseDTO responseDto = new UserLoginResponseDTO();
        // 设置token
        responseDto.setToken(token);

        // 创建并填充UserObj
        UserLoginResponseDTO.UserObj userObj = new UserLoginResponseDTO.UserObj();
        userObj.setUserId(userEntity.getUserId());
        userObj.setAccount(userEntity.getAccount()); // Entity的account对应DTO的account
        userObj.setNickname(userEntity.getNickname());
        userObj.setPhoneNumber(userEntity.getPhoneNumber());
        userObj.setAvatar(userEntity.getAvatar());
        userObj.setStatus(userEntity.getUserState() != null ? userEntity.getUserState() : 0);

        // 格式化注册时间
        userObj.setRegistrationDate(DateFormatUtils.formatLocalDateTime(userEntity.getRegistrationDate()));

        // 将UserObj设置到响应DTO中
        responseDto.setUserObj(userObj);
        return responseDto;
    }
}