package cn.szu.app.service.auth.impl;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.PasswordUtil;
import cn.szu.app.common.utils.TokenGenerator;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.dto.auth.UserLoginRequestDTO;
import cn.szu.app.model.dto.auth.UserRegisterRequestDTO;
import cn.szu.app.model.entity.UserEntity;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthServiceImpl 单元测试（无警告版本？)")
class AuthServiceImplTest {
  @Mock
  private UserMapper userMapper;

  @Mock
  private TokenGenerator tokenGenerator;

  @Mock
  private TokenManager tokenManager;

  @InjectMocks
  private AuthServiceImpl authService;

  private UserRegisterRequestDTO registerRequest;
  private UserLoginRequestDTO loginRequest;

  @BeforeEach
  void init() {
    registerRequest = new UserRegisterRequestDTO();
    registerRequest.setAccount("newuser");
    registerRequest.setPassword("password123");
    registerRequest.setNickname("新用户");
    registerRequest.setPhoneNumber("13900139000");

    loginRequest = new UserLoginRequestDTO();
    loginRequest.setLoginIdentifier("newuser");
    loginRequest.setPassword("password123");
  }

  // ============ 注册测试 ============

  @Test
  @DisplayName("注册成功")
  void testRegisterSuccess() {

    // 使用 ArgumentMatchers.<Wrapper<UserEntity>>any()
    when(userMapper.selectCount(ArgumentMatchers.<Wrapper<UserEntity>>any()))
        .thenReturn(0L, 0L);

    // insert 使用 doAnswer 避免重载歧义
    doAnswer((Answer<Integer>) invocation -> {
      UserEntity entity = invocation.getArgument(0);
      entity.setUserId(1L); // 模拟插入数据库后返回主键
      // 验证密码已被加密并可匹配原始值
      assertThat(PasswordUtil.matches(registerRequest.getPassword(), entity.getPasswordHash())).isTrue();
      return 1;
    }).when(userMapper).insert(any(UserEntity.class));

    var resp = authService.register(registerRequest);

    assertThat(resp).isNotNull();
    assertThat(resp.getUserId()).isEqualTo(1L);

    verify(userMapper, times(2)).selectCount(ArgumentMatchers.<Wrapper<UserEntity>>any());
    verify(userMapper).insert(any(UserEntity.class));
  }

  @Test
  @DisplayName("注册 - 账号已存在")
  void testRegisterAccountExists() {
    when(userMapper.selectCount(ArgumentMatchers.<Wrapper<UserEntity>>any()))
        .thenReturn(1L);

    assertThatThrownBy(() -> authService.register(registerRequest))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining(ErrorCode.ACCOUNT_EXISTS.getMsg());
  }

  @Test
  @DisplayName("注册 - 手机号已存在")
  void testRegisterPhoneExists() {
    when(userMapper.selectCount(ArgumentMatchers.<Wrapper<UserEntity>>any()))
        .thenReturn(0L, 1L);

    assertThatThrownBy(() -> authService.register(registerRequest))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining(ErrorCode.PHONE_EXISTS.getMsg());
  }

  // ============ 登录测试 ============

  @Test
  @DisplayName("登录成功")
  void testLoginSuccess() {

    UserEntity user = new UserEntity();
    user.setUserId(1L);
    user.setAccount("newuser");
    user.setUserState(1);
    user.setPasswordHash(PasswordUtil.hash("password123"));

    when(userMapper.selectOne(ArgumentMatchers.<Wrapper<UserEntity>>any()))
        .thenReturn(user);

    when(tokenGenerator.generateToken()).thenReturn("token123");

    var resp = authService.login(loginRequest);

    assertThat(resp).isNotNull();
    assertThat(resp.getToken()).isEqualTo("token123");
    assertThat(resp.getUser().getAccount()).isEqualTo("newuser");

    verify(tokenManager).storeUserToken("token123", 1L);
  }

  @Test
  @DisplayName("登录 - 手机号登录成功")
  void testLoginByPhone() {

    UserEntity user = new UserEntity();
    user.setUserId(2L);
    user.setPhoneNumber("13900139000");
    user.setAccount("newuser");
    user.setUserState(1);
    user.setPasswordHash(PasswordUtil.hash("password123"));

    when(userMapper.selectOne(ArgumentMatchers.<Wrapper<UserEntity>>any()))
        .thenReturn(user);

    when(tokenGenerator.generateToken()).thenReturn("xyz");

    loginRequest.setLoginIdentifier("13900139000");

    var resp = authService.login(loginRequest);

    assertThat(resp.getUser().getPhoneNumber()).isEqualTo("13900139000");
    verify(tokenManager).storeUserToken("xyz", 2L);
  }

  @Test
  @DisplayName("登录 - 账号不存在")
  void testLoginAccountNotFound() {
    when(userMapper.selectOne(ArgumentMatchers.<Wrapper<UserEntity>>any()))
        .thenReturn(null);

    assertThatThrownBy(() -> authService.login(loginRequest))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining(ErrorCode.ACCOUNT_NOT_FOUND.getMsg());
  }

  @Test
  @DisplayName("登录 - 账号禁用")
  void testLoginDisabled() {

    UserEntity user = new UserEntity();
    user.setUserState(0);
    // 登录逻辑会在检查密码前检查状态，但为了完整性，仍需设置一个有效的密码哈希
    user.setPasswordHash(PasswordUtil.hash("password123"));

    when(userMapper.selectOne(ArgumentMatchers.<Wrapper<UserEntity>>any()))
        .thenReturn(user);

    assertThatThrownBy(() -> authService.login(loginRequest))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining(ErrorCode.ACCOUNT_DISABLED.getMsg());
  }

  @Test
  @DisplayName("登录 - 密码错误")
  void testLoginWrongPassword() {

    UserEntity user = new UserEntity();
    user.setUserState(1);
    user.setPasswordHash(PasswordUtil.hash("wrongPassword"));

    when(userMapper.selectOne(ArgumentMatchers.<Wrapper<UserEntity>>any()))
        .thenReturn(user);

    assertThatThrownBy(() -> authService.login(loginRequest))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining(ErrorCode.ACCOUNT_PASSWORD_ERROR.getMsg());
  }

  // ============ 登出测试 ============

  @Test
  @DisplayName("登出成功")
  void testLogoutSuccess() {
    final String testToken = "testTokenToRemove";

    // 登出方法期望调用 TokenManager 的移除方法
    authService.logout(testToken);

    // 验证 tokenManager.removeUserToken(token) 被调用了一次
    verify(tokenManager, times(1)).removeUserToken(testToken);
  }

  @Test
  @DisplayName("登出不存在的 Token")
  void testLogoutNonExistentToken() {
    final String nonExistentToken = "invalidToken";
    
    // 即使 TokenManager 移除一个不存在的 key，也不会抛出异常，因此验证调用即可
    authService.logout(nonExistentToken);

    verify(tokenManager, times(1)).removeUserToken(nonExistentToken);
    // 期望不抛出异常
    assertThatNoException().isThrownBy(() -> authService.logout(nonExistentToken));
  }
}
