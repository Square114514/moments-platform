package cn.szu.app.service.user.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
// 导入 Mockito 的静态方法，包括 when, verify, any, times, never 等
import static org.mockito.Mockito.*; 
// 导入 Mockito 的 ArgumentMatchers 静态方法，例如 anyString()
import static org.mockito.ArgumentMatchers.any; 
import static org.mockito.ArgumentMatchers.argThat; // 确保 argThat 被导入

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.dto.user.UserInfoDTO;
import cn.szu.app.model.dto.user.UserUpdateRequestDTO;
import cn.szu.app.model.dto.user.UserUpdateResponseDTO;
import cn.szu.app.model.entity.UserEntity;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserServiceImpl 单元测试")
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private final Long VALID_USER_ID = 100L;
    private UserEntity validUserEntity;

    @BeforeEach
    void setUp() {
        validUserEntity = new UserEntity();
        validUserEntity.setUserId(VALID_USER_ID);
        validUserEntity.setAccount("testuser");
        validUserEntity.setNickname("测试用户");
        validUserEntity.setPhoneNumber("13888888888");
    }

    // ============ getUserInfoById 测试 ============

    @Test
    @DisplayName("1. 根据用户ID获取用户信息 - 成功路径")
    void testGetUserInfoByIdSuccess() {
        when(userMapper.selectById(VALID_USER_ID)).thenReturn(validUserEntity);
        
        UserInfoDTO result = userService.getUserInfoById(VALID_USER_ID);

        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(VALID_USER_ID);
        assertThat(result.getAccount()).isEqualTo("testuser");

        verify(userMapper).selectById(VALID_USER_ID);
    }

    @Test
    @DisplayName("2. 根据用户ID获取用户信息 - 用户ID不存在/被删除")
    void testGetUserInfoByIdUserNotFound() {
        when(userMapper.selectById(VALID_USER_ID)).thenReturn(null);

        // 验证抛出 BusinessException 异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.getUserInfoById(VALID_USER_ID);
        });
        
        assertThat(exception.getCode()).isEqualTo(ErrorCode.ACCOUNT_NOT_FOUND.getCode());
        verify(userMapper).selectById(VALID_USER_ID);
    }

    // ============ updateUserInfoById 测试 ============
    
    @Test
    @DisplayName("3. 更新用户信息 - 成功路径 (部分字段)")
    void testUpdateUserInfoByIdSuccessPartialUpdate() {
        UserUpdateRequestDTO updateRequestDTO = new UserUpdateRequestDTO();
        updateRequestDTO.setNickname("新昵称");
        updateRequestDTO.setAvatar("new-avatar.jpg");
        
        when(userMapper.selectById(VALID_USER_ID)).thenReturn(validUserEntity);
        
        UserUpdateResponseDTO result = userService.updateUserInfoById(VALID_USER_ID, updateRequestDTO);

        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(VALID_USER_ID);
        assertThat(result.getNickname()).isEqualTo("新昵称");
        assertThat(result.getAvatar()).isEqualTo("new-avatar.jpg");
        assertThat(result.getPhoneNumber()).isEqualTo("13888888888");
        
        verify(userMapper).selectById(VALID_USER_ID);

        // 验证 updateById 方法被正确调用，并且更新了相应字段
        verify(userMapper).updateById(argThat((UserEntity entity) -> 
            entity.getNickname().equals("新昵称") && 
            entity.getAvatar().equals("new-avatar.jpg") && 
            entity.getPhoneNumber().equals("13888888888") 
        ));
    }
    
    @Test
    @DisplayName("4. 更新用户信息 - 用户ID不存在/被删除")
    void testUpdateUserInfoByIdUserNotFound() {
        UserUpdateRequestDTO updateRequestDTO = new UserUpdateRequestDTO();
        updateRequestDTO.setNickname("新昵称");

        when(userMapper.selectById(VALID_USER_ID)).thenReturn(null);

        // 验证抛出 BusinessException 异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.updateUserInfoById(VALID_USER_ID, updateRequestDTO);
        });
        
        assertThat(exception.getCode()).isEqualTo(ErrorCode.ACCOUNT_NOT_FOUND.getCode());
        verify(userMapper).selectById(VALID_USER_ID);
        verify(userMapper, never()).updateById(any(UserEntity.class));
    }
}
