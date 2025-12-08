package cn.szu.app;

import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.TokenGenerator;
import cn.szu.app.mapper.AdminMapper;
import cn.szu.app.model.dto.AdminLoginRequestDTO;
import cn.szu.app.model.entity.AdminEntity;
import cn.szu.app.service.AdminServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static cn.szu.app.common.ErrorCode.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


/**
 * AdminServiceImpl 单元测试
 *
 * @author wxj
 * {@code @date} 2025/12/07
 */
@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

  @InjectMocks
  private AdminServiceImpl adminService;

  // 模拟依赖组件
  @Mock
  private AdminMapper adminMapper;
  @Mock
  private TokenManager tokenManager;
  @Mock
  private TokenGenerator tokenGenerator;
  @Mock
  private PasswordEncoder passwordEncoder;

  // 测试常量
  private static final String TEST_TOKEN = "test_token_123";
  private static final String BEARER_TOKEN = "Bearer " + TEST_TOKEN;
  private static final Long ADMIN_ID = 1001L;
  private static final String ADMIN_ACCOUNT = "admin_test";
  private static final String ADMIN_PASSWORD = "123456";
  private static final String ADMIN_PASSWORD_HASH = "$2a$10$2Kmqb5ZXLL7CjEP9qdUhTuzODniEAkIAUZYjVSftmtT97aHCROlBu";

  // 测试数据
  private AdminLoginRequestDTO loginDTO;
  private AdminEntity validAdmin; // 有效管理员
  private AdminEntity disabledAdmin; // 禁用管理员

  /**
   * 测试前初始化数据
   */
  @BeforeEach
  void setUp() {
    // 初始化登录请求DTO
    loginDTO = new AdminLoginRequestDTO();
    loginDTO.setLoginIdentifier(ADMIN_ACCOUNT);
    loginDTO.setPassword(ADMIN_PASSWORD);

    // 初始化有效管理员实体
    validAdmin = new AdminEntity();
    validAdmin.setAdminId(ADMIN_ID);
    validAdmin.setAccount(ADMIN_ACCOUNT);
    validAdmin.setPasswordHash(ADMIN_PASSWORD_HASH);
    validAdmin.setStatus(1); // 启用状态

    // 初始化禁用管理员实体
    disabledAdmin = new AdminEntity();
    disabledAdmin.setAdminId(ADMIN_ID);
    disabledAdmin.setAccount(ADMIN_ACCOUNT);
    disabledAdmin.setPasswordHash(ADMIN_PASSWORD_HASH);
    disabledAdmin.setStatus(0); // 禁用状态
  }

  /**
   * 测试登录成功场景
   * - 用户名存在、密码正确、账号启用
   * - 生成Token并存储
   */
  @Test
  void login_Success() {
    // 1. Mock依赖行为
    when(adminMapper.selectOne(ArgumentMatchers.any())).thenReturn(validAdmin);
    when(passwordEncoder.matches(eq(ADMIN_PASSWORD), eq(ADMIN_PASSWORD_HASH))).thenReturn(true);
    when(tokenGenerator.generateToken()).thenReturn(TEST_TOKEN);
    doNothing().when(tokenManager).storeAdminToken(eq(BEARER_TOKEN), eq(ADMIN_ID));

    // 2. 执行测试方法
    String resultToken = adminService.login(loginDTO);

    // 3. 验证结果
    assertNotNull(resultToken);
    assertEquals(BEARER_TOKEN, resultToken);
    // 验证依赖方法调用次数和参数
    verify(passwordEncoder, times(1)).matches(ADMIN_PASSWORD, ADMIN_PASSWORD_HASH);
    verify(adminMapper, times(1)).selectOne(ArgumentMatchers.any());
    verify(tokenGenerator, times(1)).generateToken();
    verify(tokenManager, times(1)).storeAdminToken(eq(BEARER_TOKEN), eq(ADMIN_ID));
  }

  /**
   * 测试登录失败 - 用户名不存在
   * - 抛出 BusinessException，错误码 ACCOUNT_NOT_FOUND
   */
  @Test
  void login_AccountNotFound() {
    // 1. Mock依赖行为：查询不到管理员
    when(adminMapper.selectOne(ArgumentMatchers.any())).thenReturn(null);

    // 2. 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.login(loginDTO));
    assertEquals(ACCOUNT_NOT_FOUND.getCode(), exception.getCode());
    assertEquals(ACCOUNT_NOT_FOUND.getCode(), exception.getCode());
    assertEquals(ACCOUNT_NOT_FOUND.getMsg(), exception.getMessage());

    // 3. 验证后续逻辑未执行
    verify(tokenGenerator, never()).generateToken();
    verify(tokenManager, never()).storeAdminToken(anyString(), anyLong());
  }

  /**
   * 测试登录失败 - 密码错误
   * - 抛出 BusinessException，错误码 ACCOUNT_PASSWORD_ERROR
   */
  @Test
  void login_PasswordError() {
    // 1. 构造错误密码的DTO
    AdminLoginRequestDTO errorPwdDTO = new AdminLoginRequestDTO();
    errorPwdDTO.setLoginIdentifier(ADMIN_ACCOUNT);
    errorPwdDTO.setPassword("wrong_password_654321");

    // 2. Mock依赖行为：查询到管理员，但密码不匹配
    when(adminMapper.selectOne(ArgumentMatchers.any())).thenReturn(validAdmin);

    // 3. 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.login(errorPwdDTO));
    assertEquals(ACCOUNT_PASSWORD_ERROR.getCode(), exception.getCode());

    // 4. 验证后续逻辑未执行
    verify(tokenGenerator, never()).generateToken();
    verify(tokenManager, never()).storeAdminToken(anyString(), anyLong());
  }

  /**
   * 测试登录失败 - 账号被禁用
   * - 抛出 BusinessException，错误码 ACCOUNT_DISABLED
   */
  @Test
  void login_AccountDisabled() {
    // 1. Mock依赖行为：查询到禁用的管理员
    when(adminMapper.selectOne(ArgumentMatchers.any())).thenReturn(disabledAdmin);

    // 2. 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.login(loginDTO));
    assertEquals(ACCOUNT_DISABLED.getCode(), exception.getCode());

    // 3. 验证后续逻辑未执行
    verify(tokenGenerator, never()).generateToken();
    verify(tokenManager, never()).storeAdminToken(anyString(), anyLong());
  }

  /**
   * 测试通过Token获取管理员ID - 正常场景
   * - Token有效，返回正确的adminId
   */
  @Test
  void getAdminIdByToken_Success() {
    // 1. Mock依赖行为
    when(tokenManager.checkToken(eq(BEARER_TOKEN))).thenReturn(true);
    SessionInfo sessionInfo = new SessionInfo();
    sessionInfo.setSubjectId(ADMIN_ID);
    when(tokenManager.getSession(eq(BEARER_TOKEN))).thenReturn(sessionInfo);

    // 2. 执行测试方法
    Long resultId = adminService.getAdminIdByToken(BEARER_TOKEN);

    // 3. 验证结果
    assertEquals(ADMIN_ID, resultId);
    verify(tokenManager, times(1)).checkToken(eq(BEARER_TOKEN));
    verify(tokenManager, times(1)).getSession(eq(BEARER_TOKEN));
  }

  /**
   * 测试通过Token获取管理员ID - Token无效
   * - 抛出 BusinessException，错误码 UNAUTHORIZED
   */
  @Test
  void getAdminIdByToken_InvalidToken() {
    // 1. Mock依赖行为：Token无效
    when(tokenManager.checkToken(eq(BEARER_TOKEN))).thenReturn(false);

    // 2. 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.getAdminIdByToken(BEARER_TOKEN));
    assertEquals(UNAUTHORIZED.getCode(), exception.getCode());
    assertEquals(UNAUTHORIZED.getCode(), exception.getCode());
    assertEquals(UNAUTHORIZED.getCode(), exception.getCode());

    // 3. 验证后续逻辑未执行
    verify(tokenManager, never()).getSession(anyString());
  }

  /**
   * 测试通过Token获取管理员账号 - 正常场景
   * - Token有效，返回正确的account
   */
  @Test
  void getAccountByToken_Success() {
    // 1. Mock依赖行为
    when(tokenManager.checkToken(eq(BEARER_TOKEN))).thenReturn(true);
    SessionInfo sessionInfo = new SessionInfo();
    sessionInfo.setSubjectId(ADMIN_ID);
    when(tokenManager.getSession(eq(BEARER_TOKEN))).thenReturn(sessionInfo);
    when(adminMapper.selectById(eq(ADMIN_ID))).thenReturn(validAdmin);

    // 2. 执行测试方法
    String resultAccount = adminService.getAccountByToken(BEARER_TOKEN);

    // 3. 验证结果
    assertEquals(ADMIN_ACCOUNT, resultAccount);
    verify(tokenManager, times(1)).checkToken(eq(BEARER_TOKEN));
    verify(tokenManager, times(1)).getSession(eq(BEARER_TOKEN));
    verify(adminMapper, times(1)).selectById(eq(ADMIN_ID));
  }

  /**
   * 测试通过Token获取管理员账号 - Token无效
   * - 抛出 BusinessException，错误码 UNAUTHORIZED
   */
  @Test
  void getAccountByToken_InvalidToken() {
    // 1. Mock依赖行为：Token无效
    when(tokenManager.checkToken(eq(BEARER_TOKEN))).thenReturn(false);

    // 2. 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.getAccountByToken(BEARER_TOKEN));
    assertEquals(UNAUTHORIZED.getCode(), exception.getCode());

    // 3. 验证后续逻辑未执行
    verify(tokenManager, never()).getSession(anyString());
    verify(adminMapper, never()).selectById(anyLong());
  }

  /**
   * 测试通过Token获取管理员账号 - 管理员ID不存在（扩展场景）
   * - Token有效，但数据库中无对应管理员，抛出NPE
   */
  @Test
  void getAccountByToken_AdminIdNotFound() {
    // 1. Mock依赖行为
    when(tokenManager.checkToken(eq(BEARER_TOKEN))).thenReturn(true);
    SessionInfo sessionInfo = new SessionInfo();
    sessionInfo.setSubjectId(ADMIN_ID);
    when(tokenManager.getSession(eq(BEARER_TOKEN))).thenReturn(sessionInfo);
    when(adminMapper.selectById(eq(ADMIN_ID))).thenReturn(null);

    // 2. 执行并验证异常（NPE，实际业务中建议封装为BusinessException）
    NullPointerException exception = assertThrows(NullPointerException.class, () -> adminService.getAccountByToken(BEARER_TOKEN));
    assertNotNull(exception);

    // 3. 验证依赖调用
    verify(tokenManager, times(1)).checkToken(eq(BEARER_TOKEN));
    verify(tokenManager, times(1)).getSession(eq(BEARER_TOKEN));
    verify(adminMapper, times(1)).selectById(eq(ADMIN_ID));
  }
}
