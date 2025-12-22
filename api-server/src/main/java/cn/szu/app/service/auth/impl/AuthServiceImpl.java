package cn.szu.app.service.auth.impl;

import cn.szu.app.common.utils.PasswordUtil;
import cn.szu.app.service.auth.AuthService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.TokenGenerator;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.converter.auth.AuthConverter;
import cn.szu.app.model.dto.auth.UserLoginRequestDTO;
import cn.szu.app.model.dto.auth.UserLoginResponseDTO;
import cn.szu.app.model.dto.auth.UserRegisterRequestDTO;
import cn.szu.app.model.dto.auth.UserRegisterResponseDTO;
import cn.szu.app.model.entity.UserEntity;

/**
 * 认证服务实现
 * 
 * 功能：
 * 1. 用户注册 - 使用bcrypt对密码进行加密后存储
 * 2. 用户登录 - 验证密码并生成token
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final TokenGenerator tokenGenerator;
    private final TokenManager tokenManager;

    public AuthServiceImpl(UserMapper userMapper, TokenGenerator tokenGenerator, TokenManager tokenManager) {
        this.userMapper = userMapper;
        this.tokenGenerator = tokenGenerator;
        this.tokenManager = tokenManager;
    }

    /**
     * 用户注册
     * 
     * 步骤：
     * 1. 检查账号和手机号是否已存在
     * 2. 使用bcrypt对密码进行加密
     * 3. 保存用户到数据库
     * 4. 返回用户信息（不包含密码）
     * 
     * @param req 注册请求DTO
     * @return 注册响应DTO
     * @throws IllegalArgumentException 账号或手机号已存在
     */
    @Override
@Transactional
public UserRegisterResponseDTO register(UserRegisterRequestDTO req) {
    // 1. 唯一性校验 - 检查账号是否已存在
    LambdaQueryWrapper<UserEntity> accountQueryWrapper = new LambdaQueryWrapper<>();
    accountQueryWrapper.eq(UserEntity::getAccount, req.getAccount());
    if (userMapper.selectCount(accountQueryWrapper) > 0) {
        throw new BusinessException(ErrorCode.ACCOUNT_EXISTS);
    }

    // 2. 唯一性校验 - 检查手机号是否已存在
    LambdaQueryWrapper<UserEntity> phoneQueryWrapper = new LambdaQueryWrapper<>();
    phoneQueryWrapper.eq(UserEntity::getPhoneNumber, req.getPhoneNumber());
    if (userMapper.selectCount(phoneQueryWrapper) > 0) {
        throw new BusinessException(ErrorCode.PHONE_EXISTS);
    }

    // 3. 使用转换器创建用户实体
    UserEntity userEntity = AuthConverter.toEntity(req);

    // 4. 使用bcrypt加密密码（保持不变，因为密码需要单独加密）
    String encodedPassword = PasswordUtil.hash(req.getPassword());
    userEntity.setPasswordHash(encodedPassword);

    // 5. 保存用户到数据库（保持不变）
    userMapper.insert(userEntity);

    // 6. 使用转换器组装响应数据（核心修改2）
    return AuthConverter.toRegisterDto(userEntity);
}

    /**
     * 用户登录
     * 
     * 步骤：
     * 1. 根据账号或手机号查询用户
     * 2. 验证密码是否正确（使用bcrypt的matches方法）
     * 3. 生成token并存储
     * 4. 返回token和用户信息
     * 
     * @param req 登录请求DTO
     * @return 登录响应DTO（包含token和用户信息）
     * @throws IllegalArgumentException 账号不存在或密码错误
     */
    @Override
    public UserLoginResponseDTO login(UserLoginRequestDTO req) {
        // 1. 查询用户（逻辑不变）
        LambdaQueryWrapper<UserEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserEntity::getAccount, req.getLoginIdentifier())
                .or()
                .eq(UserEntity::getPhoneNumber, req.getLoginIdentifier());
        UserEntity userEntity = userMapper.selectOne(queryWrapper);
        if (userEntity == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }

        // 2. 检查账号状态（逻辑不变）
        if (userEntity.getUserState() != null && userEntity.getUserState() == 0) {
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        }

        // 3. 验证密码（逻辑不变）
        if (!PasswordUtil.matches(req.getPassword(), userEntity.getPasswordHash())) {
            throw new BusinessException(ErrorCode.ACCOUNT_PASSWORD_ERROR);
        }

        // 4. 生成token并存储（逻辑不变）
        String token = tokenGenerator.generateToken();
        tokenManager.storeUserToken(token, userEntity.getUserId());

        // 5. 使用转换器生成响应DTO（核心修改）
        return AuthConverter.toLoginDto(userEntity, token);
    }

    /**
     * 用户登出
     * 
     * 步骤：
     * 1. 从TokenManager中移除用户的Token
     * 2. 等幂操作，即使Token已不存在也不会报错
     * 
     * @param token 用户的Token
     */
    @Override
    public void logout(String token) {
        tokenManager.removeUserToken(token);
    }
}
