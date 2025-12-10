package cn.szu.app.service;

import static org.assertj.core.api.Assertions.assertThat;
// 导入 Mockito 的静态方法，包括 when, verify, any, times, never 等
import static org.mockito.Mockito.*; 
// 导入 Mockito 的 ArgumentMatchers 静态方法，例如 anyString()
import static org.mockito.ArgumentMatchers.anyString; 

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.SessionType; // 需要导入 SessionType
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.dto.UserInfoDTO;
import cn.szu.app.model.entity.UserEntity;

/**
 * 注意：此测试假设 cn.szu.app.model.converter.UserConverter 是一个工具类或通过 Mockito
 * 转换器正确地将 UserEntity 转换为 UserInfoDTO。
 * 如果它是一个静态方法且没有 Mock，您需要确保它在测试环境中可用。
 * * 由于无法访问 SessionType 的定义，这里假设它是一个有效的枚举类型。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserServiceImpl 单元测试")
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private TokenManager tokenManager;

    // 假设 UserConverter 是一个工具类，并且 toDto(UserEntity) 是可用的静态方法。
    // 在这个测试环境中，我们不直接 Mock UserConverter，而是依赖其行为（或者说，UserEntity 到 UserInfoDTO 的转换）。
    // 在实际 Springboot 测试中，UserConverter 通常是 Spring Component，但此处为简单单元测试，我们直接依赖其功能。
    
    @InjectMocks
    private UserServiceImpl userService;

    private final String VALID_TOKEN = "valid-token";
    private final Long VALID_USER_ID = 100L;
    private SessionInfo validSessionInfo;
    private UserEntity validUserEntity;

    @BeforeEach
    void setUp() {
        // 核心修复点 1：使用 SessionInfo(Long, SessionType) 构造函数
        validSessionInfo = new SessionInfo(VALID_USER_ID, SessionType.USER); 

        // 模拟有效的 UserEntity
        validUserEntity = new UserEntity();
        validUserEntity.setUserId(VALID_USER_ID);
        validUserEntity.setAccount("testuser");
        validUserEntity.setNickname("测试用户");
        validUserEntity.setPhoneNumber("13888888888");
    }

    // ============ getUserInfoByToken 测试 ============

    @Test
    @DisplayName("1. 根据Token获取用户信息 - 成功路径")
    void testGetUserInfoByTokenSuccess() {
        // 1. Mock TokenManager 返回有效的 SessionInfo
        when(tokenManager.getSession(VALID_TOKEN)).thenReturn(validSessionInfo);
        
        // 2. Mock UserMapper 返回有效的 UserEntity
        when(userMapper.selectById(VALID_USER_ID)).thenReturn(validUserEntity);

        // 由于 UserConverter 是不可 Mock 的静态/工具方法，我们不能直接 Mock UserConverter.toDto(any()).
        // 为了使测试在没有实际 UserConverter 实现的情况下通过，我们通常会创建实际对象并验证字段。
        // 或者，我们需要确保在测试环境中 UserConverter.toDto 能够将 validUserEntity 转换为 UserInfoDTO。
        
        // 执行测试
        UserInfoDTO result = userService.getUserInfoByToken(VALID_TOKEN);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(VALID_USER_ID);
        assertThat(result.getAccount()).isEqualTo("testuser");

        // 验证 Mock 调用
        verify(tokenManager).getSession(VALID_TOKEN);
        verify(userMapper).selectById(VALID_USER_ID);
    }

    @Test
    @DisplayName("2. 根据Token获取用户信息 - Token无效/已过期")
    void testGetUserInfoByTokenInvalid() {
        // 1. Mock TokenManager 返回 null
        when(tokenManager.getSession(anyString())).thenReturn(null); 

        // 执行测试
        UserInfoDTO result = userService.getUserInfoByToken(VALID_TOKEN);

        // 验证结果
        assertThat(result).isNull();

        // 验证 Mock 调用: 只调用了 getSession
        verify(tokenManager).getSession(VALID_TOKEN);
        verify(userMapper, never()).selectById(any()); 
    }

    @Test
    @DisplayName("3. 根据Token获取用户信息 - 用户ID不存在/被删除")
    void testGetUserInfoByTokenUserNotFound() {
        // 1. Mock TokenManager 返回有效的 SessionInfo
        when(tokenManager.getSession(VALID_TOKEN)).thenReturn(validSessionInfo);
        
        // 2. Mock UserMapper 返回 null，模拟用户不存在
        when(userMapper.selectById(VALID_USER_ID)).thenReturn(null);

        // 执行测试
        UserInfoDTO result = userService.getUserInfoByToken(VALID_TOKEN);

        // 验证结果
        assertThat(result).isNull();

        // 验证 Mock 调用
        verify(tokenManager).getSession(VALID_TOKEN);
        verify(userMapper).selectById(VALID_USER_ID);
    }
}