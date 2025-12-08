package cn.szu.app.service;

import cn.szu.app.common.ErrorCode;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.TokenGenerator;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.dto.UserLoginRequestDTO;
import cn.szu.app.model.dto.UserRegisterRequestDTO;
import cn.szu.app.model.entity.UserEntity;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
// 导入 @Spy
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
// 导入 PasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthServiceImpl 单元测试（无警告版本）")
class AuthServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private TokenGenerator tokenGenerator;

    @Mock
    private TokenManager tokenManager;

    // 🌟 关键修改 1: 声明一个 @Spy 字段来满足 AuthServiceImpl 构造函数对 PasswordEncoder 的依赖
    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @InjectMocks
    private AuthServiceImpl authService;

    // ⚠️ 移除：不需要这个局部变量了，使用 @Spy 注入的 passwordEncoder
    // private BCryptPasswordEncoder encoder; 

    private UserRegisterRequestDTO registerRequest;
    private UserLoginRequestDTO loginRequest;

    @BeforeEach
    void init() {
        // ⚠️ 移除：不需要手动初始化 encoder
        // encoder = new BCryptPasswordEncoder();

        registerRequest = new UserRegisterRequestDTO();
        registerRequest.setUsername("newuser");
        registerRequest.setPassword("password123");
        registerRequest.setNickName("新用户");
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
            // 💡 注册逻辑中，AuthServiceImpl 会调用 passwordEncoder.encode()
            // 因为 passwordEncoder 是 @Spy，这里会自动执行真实的加密，不需要 Mock.
            // 验证密码已被加密 (可选，但推荐)
            assertThat(entity.getPasswordHash()).isNotBlank().startsWith("$2a$"); 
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
        user.setUserState(0);
        // 🌟 关键修改 2: 使用 @Spy 注入的 passwordEncoder 进行加密
        user.setPasswordHash(passwordEncoder.encode("password123"));

        when(userMapper.selectOne(ArgumentMatchers.<Wrapper<UserEntity>>any()))
                .thenReturn(user);

        when(tokenGenerator.generateToken()).thenReturn("token123");

        var resp = authService.login(loginRequest);

        assertThat(resp).isNotNull();
        assertThat(resp.getToken()).isEqualTo("token123");
        assertThat(resp.getUserObj().getUsername()).isEqualTo("newuser");

        verify(tokenManager).storeUserToken("token123", 1L);
    }

    @Test
    @DisplayName("登录 - 手机号登录成功")
    void testLoginByPhone() {

        UserEntity user = new UserEntity();
        user.setUserId(2L);
        user.setPhoneNumber("13900139000");
        user.setAccount("newuser");
        user.setUserState(0);
        // 🌟 关键修改 3: 使用 @Spy 注入的 passwordEncoder 进行加密
        user.setPasswordHash(passwordEncoder.encode("password123"));

        when(userMapper.selectOne(ArgumentMatchers.<Wrapper<UserEntity>>any()))
                .thenReturn(user);

        when(tokenGenerator.generateToken()).thenReturn("xyz");

        loginRequest.setLoginIdentifier("13900139000");

        var resp = authService.login(loginRequest);

        assertThat(resp.getUserObj().getPhoneNumber()).isEqualTo("13900139000");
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
        user.setUserState(1);
        // 登录逻辑会在检查密码前检查状态，但为了完整性，仍需设置一个有效的密码哈希（使用 @Spy）
        user.setPasswordHash(passwordEncoder.encode("password123")); 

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
        user.setUserState(0);
        // 🌟 关键修改 4: 使用 @Spy 注入的 passwordEncoder 进行加密
        user.setPasswordHash(passwordEncoder.encode("wrongPassword"));

        when(userMapper.selectOne(ArgumentMatchers.<Wrapper<UserEntity>>any()))
                .thenReturn(user);

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.ACCOUNT_PASSWORD_ERROR.getMsg());
    }
}