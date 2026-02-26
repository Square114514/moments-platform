package cn.szu.app.service.auth.impl; // 按你实际包名改

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.PasswordUtil;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.dto.user.UserLoginRequestDTO;
import cn.szu.app.model.entity.UserEntity;
import cn.szu.app.service.auth.TokenGenerator;
import cn.szu.app.common.auth.TokenManager;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAuthServiceLoginTest {

  @Mock private UserMapper userMapper;
  @Mock private TokenGenerator tokenGenerator;
  @Mock private TokenManager tokenManager;

  // 你的 login 所在的 Service 类，按实际类名改
  @InjectMocks private UserAuthServiceImpl userAuthService;

  // -------- Path1: userEntity == null -> ACCOUNT_NOT_FOUND --------
  @Test
  void login_shouldThrowAccountNotFound_whenUserNotExist() {
    // given
    UserLoginRequestDTO req = new UserLoginRequestDTO();
    req.setLoginIdentifier("no_such_user");
    req.setPassword("any");

    when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

    // when
    BusinessException ex = assertThrows(BusinessException.class,
      () -> userAuthService.login(req));

    // then
    assertEquals(ErrorCode.ACCOUNT_NOT_FOUND, ex.getErrorCode());

    verify(userMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
    verifyNoInteractions(tokenGenerator);
    verifyNoInteractions(tokenManager);
  }

  // -------- Path2: userState != null && userState == 0 -> ACCOUNT_DISABLED --------
  @Test
  void login_shouldThrowAccountDisabled_whenUserStateIsZero() {
    // given
    UserLoginRequestDTO req = new UserLoginRequestDTO();
    req.setLoginIdentifier("disabled_user");
    req.setPassword("any");

    UserEntity user = mock(UserEntity.class);
    when(user.getUserState()).thenReturn(0); // 注意：按你代码的判断，0 会被视为禁用
    when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(user);

    // when
    BusinessException ex = assertThrows(BusinessException.class,
      () -> userAuthService.login(req));

    // then
    assertEquals(ErrorCode.ACCOUNT_DISABLED, ex.getErrorCode());

    verify(userMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
    verifyNoInteractions(tokenGenerator);
    verifyNoInteractions(tokenManager);
  }

  // -------- Path3: PasswordUtil.matches == false -> ACCOUNT_PASSWORD_ERROR --------
  @Test
  void login_shouldThrowPasswordError_whenPasswordNotMatch() {
    // given
    UserLoginRequestDTO req = new UserLoginRequestDTO();
    req.setLoginIdentifier("normal_user");
    req.setPassword("wrong_password");

    UserEntity user = mock(UserEntity.class);
    when(user.getUserState()).thenReturn(1); // 非 0 才能绕过“禁用”判断（按你当前代码）
    when(user.getPasswordHash()).thenReturn("$2a$10$fakeHash...");
    when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(user);

    try (MockedStatic<PasswordUtil> mocked = Mockito.mockStatic(PasswordUtil.class)) {
      mocked.when(() -> PasswordUtil.matches("wrong_password", "$2a$10$fakeHash..."))
        .thenReturn(false);

      // when
      BusinessException ex = assertThrows(BusinessException.class,
        () -> userAuthService.login(req));

      // then
      assertEquals(ErrorCode.ACCOUNT_PASSWORD_ERROR, ex.getErrorCode());

      mocked.verify(() -> PasswordUtil.matches("wrong_password", "$2a$10$fakeHash..."), times(1));
    }

    verifyNoInteractions(tokenGenerator);
    verifyNoInteractions(tokenManager);
  }
}
