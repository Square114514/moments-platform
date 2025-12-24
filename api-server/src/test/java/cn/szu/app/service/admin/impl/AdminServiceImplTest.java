package cn.szu.app.service.admin.impl;

import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.enums.AdminStatus;
import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.PasswordUtil;
import cn.szu.app.common.utils.TokenGenerator;
import cn.szu.app.mapper.AdminMapper;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.dto.admin.AdminBlogPageResponseDTO;
import cn.szu.app.model.dto.admin.AdminLoginRequestDTO;
import cn.szu.app.model.dto.admin.AdminUserDetailDTO;
import cn.szu.app.model.dto.admin.AdminUserListResponseDTO;
import cn.szu.app.model.dto.admin.AdminUserStatusUpdateRequestDTO;
import cn.szu.app.model.dto.admin.AdminUserStatusUpdateResponseDTO;
import cn.szu.app.model.entity.AdminEntity;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.UserEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static cn.szu.app.common.enums.ErrorCode.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AdminServiceImpl 单元测试
 *
 * @author wxj
 *         {@code @date} 2025/12/07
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
  private BlogMapper blogMapper;
  @Mock
  private UserMapper userMapper;
  @Mock
  private CommentMapper commentMapper;
  @Mock
  private HttpServletRequest request;

  // 测试常量
  private static final String TEST_TOKEN = "test_token_123";
  private static final String BEARER_TOKEN = TEST_TOKEN;
  private static final Long ADMIN_ID = 1001L;
  private static final String ADMIN_ACCOUNT = "admin_test";
  private static final String ADMIN_PASSWORD = "123456";

  // 测试数据
  private AdminLoginRequestDTO loginDTO;
  private AdminEntity validAdmin; // 有效管理员
  private AdminEntity disabledAdmin; // 禁用管理员
  private String adminPasswordHash;

  // 测试用例数据
  private List<BlogEntity> mockBlogList;
  private List<UserEntity> mockUserList;
  private Page<BlogEntity> mockPageResult;
  private Page<UserEntity> mockUserPageResult;
  
  // 用户详情测试数据
  private UserEntity validUser; // 有效用户
  private UserEntity deletedUser; // 已删除用户
  private UserEntity userWithPhone; // 有手机号的用户
  private UserEntity userWithoutPhone; // 无手机号的用户
  private UserEntity userWithNullState; // 状态为null的用户
  
  // 用户状态更新测试数据
  private AdminUserStatusUpdateRequestDTO banRequest; // 封禁请求
  private AdminUserStatusUpdateRequestDTO unbanRequest; // 取消封禁请求

  /**
   * 测试前初始化数据
   */
  @BeforeEach
  void setUp() {
    // 初始化登录请求DTO
    loginDTO = new AdminLoginRequestDTO();
    loginDTO.setLoginIdentifier(ADMIN_ACCOUNT);
    loginDTO.setPassword(ADMIN_PASSWORD);

    adminPasswordHash = PasswordUtil.hash(ADMIN_PASSWORD);

    // 初始化有效管理员实体
    validAdmin = new AdminEntity();
    validAdmin.setAdminId(ADMIN_ID);
    validAdmin.setAccount(ADMIN_ACCOUNT);
    validAdmin.setPasswordHash(adminPasswordHash);
    validAdmin.setStatus(AdminStatus.ENABLED); // 启用状态

    // 初始化禁用管理员实体
    disabledAdmin = new AdminEntity();
    disabledAdmin.setAdminId(ADMIN_ID);
    disabledAdmin.setAccount(ADMIN_ACCOUNT);
    disabledAdmin.setPasswordHash(adminPasswordHash);
    disabledAdmin.setStatus(AdminStatus.DISABLED);// 禁用状态



    // 1. 模拟用户数据
    UserEntity user1 = new UserEntity();
    user1.setUserId(1L);
    user1.setNickname("测试用户1");
    user1.setAccount("test1");

    UserEntity user2 = new UserEntity();
    user2.setUserId(2L);
    user2.setNickname("测试用户2");
    user2.setAccount("test2");
    mockUserList = Arrays.asList(user1, user2);

    // 2. 模拟博客数据
    BlogEntity blog1 = new BlogEntity();
    blog1.setBlogId(1001L);
    blog1.setUserId(1L);
    blog1.setContent("这是一篇测试博客的完整内容，超过50个字的话会被截取前50个字符作为摘要展示12345678901234567890");
    blog1.setPublishTime(LocalDateTime.of(2025, 1, 10, 12, 0));
    blog1.setStatus(BlogStatus.PUBLISHED);

    BlogEntity blog2 = new BlogEntity();
    blog2.setBlogId(1002L);
    blog2.setUserId(2L);
    blog2.setContent("短内容");
    blog2.setPublishTime(LocalDateTime.of(2025, 1, 11, 12, 0));
    blog2.setStatus(BlogStatus.PUBLISHED);
    mockBlogList = Arrays.asList(blog1, blog2);

    // 3. 模拟分页查询结果
    mockPageResult = new Page<>(1, 10);
    mockPageResult.setRecords(mockBlogList);
    mockPageResult.setTotal(2); // 总条数

    // 4. 模拟用户分页查询结果
    mockUserPageResult = new Page<>(1, 15);
    mockUserPageResult.setRecords(mockUserList);
    mockUserPageResult.setTotal(2); // 总条数
    
    // 4. 初始化用户详情测试数据
    validUser = new UserEntity();
    validUser.setUserId(1001L);
    validUser.setAccount("test_user");
    validUser.setNickname("测试用户");
    validUser.setPhoneNumber(null);
    validUser.setUserState(1); // 正常状态
    validUser.setRegistrationDate(LocalDateTime.now());
    validUser.setIsDeleted(DeleteFlag.NOT_DELETED.getCode()); // 未删除
    
    deletedUser = new UserEntity();
    deletedUser.setUserId(1002L);
    deletedUser.setIsDeleted(DeleteFlag.DELETED.getCode()); // 已删除
    
    userWithPhone = new UserEntity();
    userWithPhone.setUserId(1003L);
    userWithPhone.setAccount("phone_user");
    userWithPhone.setNickname("手机号用户");
    userWithPhone.setPhoneNumber("13800138000");
    userWithPhone.setUserState(1);
    userWithPhone.setRegistrationDate(LocalDateTime.now());
    userWithPhone.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    
    userWithoutPhone = new UserEntity();
    userWithoutPhone.setUserId(1004L);
    userWithoutPhone.setAccount("no_phone_user");
    userWithoutPhone.setNickname("无手机号用户");
    userWithoutPhone.setPhoneNumber(null);
    userWithoutPhone.setUserState(1);
    userWithoutPhone.setRegistrationDate(LocalDateTime.now());
    userWithoutPhone.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    
    userWithNullState = new UserEntity();
    userWithNullState.setUserId(1005L);
    userWithNullState.setAccount("null_state_user");
    userWithNullState.setNickname("状态为null用户");
    userWithNullState.setPhoneNumber("13900139000");
    userWithNullState.setUserState(null);
    userWithNullState.setRegistrationDate(LocalDateTime.now());
    userWithNullState.setIsDeleted(DeleteFlag.NOT_DELETED.getCode()); // 未删除
    
    // 5. 初始化用户状态更新测试数据
    banRequest = new AdminUserStatusUpdateRequestDTO();
    banRequest.setIsDisabled(true); // 封禁
    
    unbanRequest = new AdminUserStatusUpdateRequestDTO();
    unbanRequest.setIsDisabled(false); // 取消封禁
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
    when(tokenGenerator.generateToken()).thenReturn(TEST_TOKEN);
    doNothing().when(tokenManager).storeAdminToken(eq(BEARER_TOKEN), eq(ADMIN_ID));

    // 2. 执行测试方法
    String resultToken = adminService.login(loginDTO);

    // 3. 验证结果
    assertNotNull(resultToken);
    assertEquals(BEARER_TOKEN, resultToken);
    // 验证依赖方法调用次数和参数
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
    BusinessException exception = assertThrows(BusinessException.class,
        () -> adminService.getAdminIdByToken(BEARER_TOKEN));
    assertEquals(UNAUTHORIZED.getCode(), exception.getCode());
    assertEquals(UNAUTHORIZED.getCode(), exception.getCode());
    assertEquals(UNAUTHORIZED.getCode(), exception.getCode());

    // 3. 验证后续逻辑未执行
    verify(tokenManager, never()).getSession(anyString());
  }

  /**
   * 测试通过Token获取管理员账号- 正常场景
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
   * 测试通过Token获取管理员账号- Token无效
   * - 抛出 BusinessException，错误码 UNAUTHORIZED
   */
  @Test
  void getAccountByToken_InvalidToken() {
    // 1. Mock依赖行为：Token无效
    when(tokenManager.checkToken(eq(BEARER_TOKEN))).thenReturn(false);

    // 2. 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class,
        () -> adminService.getAccountByToken(BEARER_TOKEN));
    assertEquals(UNAUTHORIZED.getCode(), exception.getCode());

    // 3. 验证后续逻辑未执行
    verify(tokenManager, never()).getSession(anyString());
    verify(adminMapper, never()).selectById(anyLong());
  }

  /**
   * 测试通过Token获取管理员账号- 管理员ID不存在（扩展场景）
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
    NullPointerException exception = assertThrows(NullPointerException.class,
        () -> adminService.getAccountByToken(BEARER_TOKEN));
    assertNotNull(exception);

    // 3. 验证依赖调用
    verify(tokenManager, times(1)).checkToken(eq(BEARER_TOKEN));
    verify(tokenManager, times(1)).getSession(eq(BEARER_TOKEN));
    verify(adminMapper, times(1)).selectById(eq(ADMIN_ID));
  }

  /**
   * 测试1：正常分页查询（无筛选条件）
   */
  @Test
  void getBlogPage_normalQuery_success() {
    // 1. Mock 外部调用
    when(blogMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPageResult);
    when(userMapper.selectBatchIds(anySet())).thenReturn(mockUserList);

    // 模拟评论数查询结果
    List<Map<String, Object>> commentCountMaps = new ArrayList<>();
    Map<String, Object> commentMap1 = new HashMap<>();
    commentMap1.put("blogId", 1001L);
    commentMap1.put("cnt", 5);
    Map<String, Object> commentMap2 = new HashMap<>();
    commentMap2.put("blogId", 1002L);
    commentMap2.put("cnt", 3);
    commentCountMaps.add(commentMap1);
    commentCountMaps.add(commentMap2);
    when(commentMapper.selectMaps(any(QueryWrapper.class))).thenReturn(commentCountMaps);

    // 2. 执行测试方法
    AdminBlogPageResponseDTO result = adminService.getBlogPage(
      request, 1, 10, null, null, null, "time", null);

    // 3. 验证结果
    assertNotNull(result);
    assertEquals(1, result.getPage()); // 页码正确
    assertEquals(10, result.getSize()); // 每页条数正确
    assertEquals(2, result.getTotal()); // 总条数正确
    assertEquals(2, result.getBlogList().size()); // 数据列表条数正确

    // 验证第一条博客数据
    AdminBlogPageResponseDTO.BlogItem item1 = result.getBlogList().get(0);
    assertEquals(1001L, item1.getBlogId());
    assertEquals("这是一篇测试博客的完整内容，超过50个字的话会被截取前50个字符作为摘要展示123456789012", item1.getContentPreview()); // 截取50字
    assertEquals("PUBLISHED", item1.getStatus());
    assertEquals(0, item1.getLikeCount()); // 预留字段默认0
    assertEquals(5, item1.getCommentCount()); // 评论数正确
    assertEquals(1L, item1.getPublisher().getUserId());
    assertEquals("测试用户1", item1.getPublisher().getNickname());

    // 验证第二条博客数据
    AdminBlogPageResponseDTO.BlogItem item2 = result.getBlogList().get(1);
    assertEquals(1002L, item2.getBlogId());
    assertEquals("短内容", item2.getContentPreview()); // 未截取
    assertEquals(3, item2.getCommentCount());
  }

  /**
   * 测试2：非法分页参数（page<1、size>100），验证参数自动修正
   */
  @Test
  void getBlogPage_invalidPageParam_autoFix() {
    // 1. Mock 外部调用
    when(blogMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPageResult);
    when(userMapper.selectBatchIds(anySet())).thenReturn(mockUserList);
    when(commentMapper.selectMaps(any(QueryWrapper.class))).thenReturn(new ArrayList<>());

    // 2. 执行测试方法（传入非法参数：page=0，size=200）
    AdminBlogPageResponseDTO result = adminService.getBlogPage(
      request, 0, 200, null, null, null, "time", null);

    // 3. 验证参数被修正
    assertEquals(1, result.getPage()); // page<1 被修正为1
    assertEquals(10, result.getSize()); // size>100 被修正为10
  }

  /**
   * 测试3：按发布者关键字筛选（无匹配用户），返回空结果
   */
  @Test
  void getBlogPage_publisherKeyword_noMatch_returnEmpty() {
    // 1. Mock 外部调用（查询用户返回空列表）
    when(userMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

    // 2. 执行测试方法
    AdminBlogPageResponseDTO result = adminService.getBlogPage(
      request, 1, 10, null, null, null, "time", "不存在的用户");

    // 3. 验证空结果
    assertNotNull(result);
    assertEquals(1, result.getPage());
    assertEquals(10, result.getSize());
    assertEquals(0, result.getTotal());
    assertTrue(result.getBlogList().isEmpty());
  }

  /**
   * 测试4：按时间范围筛选
   */
  @Test
  void getBlogPage_timeRangeFilter_verifyCondition() {
    // 1. Mock 依赖返回值
    when(blogMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPageResult);
    when(userMapper.selectBatchIds(anySet())).thenReturn(mockUserList);
    when(commentMapper.selectMaps(any(QueryWrapper.class))).thenReturn(new ArrayList<>());

    // 2. 执行方法
    AdminBlogPageResponseDTO result = adminService.getBlogPage(
      request, 1, 10, null, "2025-01-01", "2025-01-15", "time", null);

    // 3. 仅验证核心业务结果
    assertNotNull(result);
    // 验证 blogMapper.selectPage 被调用
    verify(blogMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
  }

  /**
   * 测试5：博客列表为空，返回空响应
   */
  @Test
  void getBlogPage_emptyBlogList_returnEmpty() {
    // 1. Mock 分页查询返回空列表
    Page<BlogEntity> emptyPage = new Page<>(1, 10);
    emptyPage.setRecords(new ArrayList<>());
    emptyPage.setTotal(0);
    when(blogMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(emptyPage);

    // 2. 执行测试方法
    AdminBlogPageResponseDTO result = adminService.getBlogPage(
      request, 1, 10, "PUBLISHED", null, null, "time", null);

    // 3. 验证空响应
    assertEquals(0, result.getTotal());
    assertTrue(result.getBlogList().isEmpty());
  }

  /**
   * 测试获取用户列表 - 正常场景
   * - 无搜索条件，默认排序
   */
  @Test
  void getUserList_Success() {
    // 1. Mock依赖行为
    when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockUserPageResult);
    
    // 2. 执行测试方法
    AdminUserListResponseDTO result = adminService.getUserList(1, 15, null, "time");
    
    // 3. 验证结果
    assertNotNull(result);
    assertEquals(1, result.getPage());
    assertEquals(15, result.getSize());
    assertEquals(2, result.getTotal());
    assertEquals(2, result.getUserList().size());
    verify(userMapper, times(1)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
  }
  
  /**
   * 测试获取用户列表 - 带关键字搜索
   * - 按账号或昵称搜索
   */
  @Test
  void getUserList_WithKeyword() {
    // 1. Mock依赖行为
    when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockUserPageResult);
    
    // 2. 执行测试方法
    String keyword = "test1";
    AdminUserListResponseDTO result = adminService.getUserList(1, 15, keyword, "time");
    
    // 3. 验证结果
    assertNotNull(result);
    verify(userMapper, times(1)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
  }
  
  /**
   * 测试获取用户列表 - 空数据返回
   * - 当没有匹配数据时返回空列表
   */
  @Test
  void getUserList_EmptyData() {
    // 1. Mock依赖行为
    Page<UserEntity> emptyPage = new Page<>(1, 15);
    emptyPage.setRecords(Collections.emptyList());
    emptyPage.setTotal(0);
    when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(emptyPage);
    
    // 2. 执行测试方法
    AdminUserListResponseDTO result = adminService.getUserList(1, 15, "non_existent", "time");
    
    // 3. 验证结果
    assertNotNull(result);
    assertEquals(0, result.getTotal());
    assertTrue(result.getUserList().isEmpty());
    verify(userMapper, times(1)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
  }
  
  /**
  * 测试获取用户列表 - 分页参数自动修正
   * - 当page<1或size<1/ >100时自动修正
   */
  @Test
  void getUserList_InvalidPageParams() {
    // 1. Mock依赖行为
    when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockUserPageResult);
    
    // 2. 执行测试方法 - 测试page<1的情况
    AdminUserListResponseDTO result1 = adminService.getUserList(0, 15, null, "time");
    
    // 3. 验证结果
    assertNotNull(result1);
    assertEquals(1, result1.getPage());
    
    // 4. 执行测试方法 - 测试size<1的情况
    AdminUserListResponseDTO result2 = adminService.getUserList(1, 0, null, "time");
    
    // 5. 验证结果
    assertNotNull(result2);
    assertEquals(15, result2.getSize());
    
    // 6. 执行测试方法 - 测试size>100的情况
    AdminUserListResponseDTO result3 = adminService.getUserList(1, 200, null, "time");
    
    // 7. 验证结果
    assertNotNull(result3);
    assertEquals(15, result3.getSize());
    
    verify(userMapper, times(3)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
  }
  /**
   * 测试6：正常获取用户详情（成功场景）
   */
  @Test
  void getUserDetail_Success() {
    // 1. Mock依赖行为
    when(userMapper.selectById(eq(1001L))).thenReturn(validUser);
    
    // 2. 执行测试方法
    AdminUserDetailDTO result = adminService.getUserDetail(1001L);
    
    // 3. 验证结果
    assertNotNull(result);
    assertEquals(1001L, result.getUserId());
    assertEquals("test_user", result.getAccount());
    assertEquals("测试用户", result.getNickname());
    assertFalse(result.getIsDisabled());
    assertNotNull(result.getRegisterTime());
    
    // 验证依赖方法调用
    verify(userMapper, times(1)).selectById(eq(1001L));
  }
  
  /**
   * 测试7：获取用户详情 - 用户不存在
   */
  @Test
  void getUserDetail_UserNotFound() {
    // 1. Mock依赖行为：查询不到用户
    when(userMapper.selectById(eq(9999L))).thenReturn(null);
    
    // 2. 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.getUserDetail(9999L));
    assertEquals(ACCOUNT_NOT_FOUND.getCode(), exception.getCode());
    
    // 3. 验证依赖方法调用
    verify(userMapper, times(1)).selectById(eq(9999L));
  }
  
  /**
   * 测试8：获取用户详情 - 用户ID不合法
   */
  @Test
  void getUserDetail_InvalidUserId() {
    // 1. 执行并验证异常 - userId为null
    BusinessException exception1 = assertThrows(BusinessException.class, () -> adminService.getUserDetail(null));
    assertEquals(PARAM_INVALID.getCode(), exception1.getCode());
    
    // 2. 执行并验证异常 - userId小于等于0
    BusinessException exception2 = assertThrows(BusinessException.class, () -> adminService.getUserDetail(0L));
    assertEquals(PARAM_INVALID.getCode(), exception2.getCode());
    
    BusinessException exception3 = assertThrows(BusinessException.class, () -> adminService.getUserDetail(-1L));
    assertEquals(PARAM_INVALID.getCode(), exception3.getCode());
  }
  
  /**
   * 测试9：获取用户详情 - 用户已被逻辑删除
   */
  @Test
  void getUserDetail_UserDeleted() {
    // 1. Mock依赖行为：查询到已删除用户
    when(userMapper.selectById(eq(1002L))).thenReturn(deletedUser);
    
    // 2. 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.getUserDetail(1002L));
    assertEquals(ACCOUNT_NOT_FOUND.getCode(), exception.getCode());
    
    // 3. 验证依赖方法调用
    verify(userMapper, times(1)).selectById(eq(1002L));
  }
  
  /**
   * 测试10：获取用户详情 - 手机号加密处理
   */
  @Test
  void getUserDetail_PhoneMasked() {
    // 1. Mock依赖行为：查询到有手机号的用户
    when(userMapper.selectById(eq(1003L))).thenReturn(userWithPhone);
    
    // 2. 执行测试方法
    AdminUserDetailDTO result = adminService.getUserDetail(1003L);
    
    // 3. 验证手机号被加密（中间4位被*代替）
    assertNotNull(result);
    assertEquals("138****8000", result.getPhoneMasked());
  }
  
  /**
   * 测试11：获取用户详情 - 无手机号处理
   */
  @Test
  void getUserDetail_NoPhone() {
    // 1. Mock依赖行为：查询到无手机号的用户
    when(userMapper.selectById(eq(1004L))).thenReturn(userWithoutPhone);
    
    // 2. 执行测试方法
    AdminUserDetailDTO result = adminService.getUserDetail(1004L);
    
    // 3. 验证结果
    assertNotNull(result);
    assertNull(result.getPhoneMasked());
  }
  
  /**
   * 测试12：获取用户详情 - 用户状态为null
   */
  @Test
  void getUserDetail_NullUserState() {
    // 1. Mock依赖行为：查询到状态为null的用户
    when(userMapper.selectById(eq(1005L))).thenReturn(userWithNullState);
    
    // 2. 执行测试方法
    AdminUserDetailDTO result = adminService.getUserDetail(1005L);
    
    // 3. 验证结果：状态为null时默认为正常
    assertNotNull(result);
    assertFalse(result.getIsDisabled());
  }
  
  /**
   * 测试13：用户状态更新 - 封禁用户成功
   */
  @Test
  void updateUserStatus_BanUserSuccess() {
    // 1. Mock依赖行为
    when(userMapper.selectById(eq(1001L))).thenReturn(validUser);
    when(userMapper.updateById(any(UserEntity.class))).thenReturn(1);
    
    // 2. 执行测试方法
    AdminUserStatusUpdateResponseDTO result = adminService.updateUserStatus(1001L, banRequest);
    
    // 3. 验证结果
    assertNotNull(result);
    assertEquals(1001L, result.getUserId());
    assertTrue(result.getIsDisabled());
    assertNotNull(result.getUpdateTime());
    
    // 4. 验证用户状态是否被正确更新
    ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
    verify(userMapper, times(1)).updateById(userCaptor.capture());
    assertEquals(0, userCaptor.getValue().getUserState()); // 0表示禁用
    
    // 5. 验证依赖方法调用
    verify(userMapper, times(1)).selectById(eq(1001L));
  }
  
  /**
   * 测试14：用户状态更新 - 取消封禁用户成功
   */
  @Test
  void updateUserStatus_UnbanUserSuccess() {
    // 1. Mock依赖行为
    validUser.setUserState(0); // 设置用户为禁用状态
    when(userMapper.selectById(eq(1001L))).thenReturn(validUser);
    when(userMapper.updateById(any(UserEntity.class))).thenReturn(1);
    
    // 2. 执行测试方法
    AdminUserStatusUpdateResponseDTO result = adminService.updateUserStatus(1001L, unbanRequest);
    
    // 3. 验证结果
    assertNotNull(result);
    assertEquals(1001L, result.getUserId());
    assertFalse(result.getIsDisabled());
    assertNotNull(result.getUpdateTime());
    
    // 4. 验证用户状态是否被正确更新
    ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
    verify(userMapper, times(1)).updateById(userCaptor.capture());
    assertEquals(1, userCaptor.getValue().getUserState()); // 1表示正常
    
    // 5. 验证依赖方法调用
    verify(userMapper, times(1)).selectById(eq(1001L));
  }
  
  /**
   * 测试15：用户状态更新 - 用户不存在
   */
  @Test
  void updateUserStatus_UserNotFound() {
    // 1. Mock依赖行为：查询不到用户
    when(userMapper.selectById(eq(9999L))).thenReturn(null);
    
    // 2. 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> 
      adminService.updateUserStatus(9999L, banRequest));
    assertEquals(ACCOUNT_NOT_FOUND.getCode(), exception.getCode());
    
    // 3. 验证依赖方法调用
    verify(userMapper, times(1)).selectById(eq(9999L));
    verify(userMapper, never()).updateById(any(UserEntity.class));
  }
  
  /**
   * 测试16：用户状态更新 - 用户已被删除
   */
  @Test
  void updateUserStatus_UserDeleted() {
    // 1. Mock依赖行为：查询到已删除用户
    when(userMapper.selectById(eq(1002L))).thenReturn(deletedUser);
    
    // 2. 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> 
      adminService.updateUserStatus(1002L, banRequest));
    assertEquals(ACCOUNT_NOT_FOUND.getCode(), exception.getCode());
    
    // 3. 验证依赖方法调用
    verify(userMapper, times(1)).selectById(eq(1002L));
    verify(userMapper, never()).updateById(any(UserEntity.class));
  }
  
  /**
   * 测试17：用户状态更新 - 参数不合法
   */
  @Test
  void updateUserStatus_InvalidParams() {
    // 1. 执行并验证异常 - userId为null
    BusinessException exception1 = assertThrows(BusinessException.class, () -> 
      adminService.updateUserStatus(null, banRequest));
    assertEquals(PARAM_INVALID.getCode(), exception1.getCode());
    
    // 2. 执行并验证异常 - userId小于等于0
    BusinessException exception2 = assertThrows(BusinessException.class, () -> 
      adminService.updateUserStatus(0L, banRequest));
    assertEquals(PARAM_INVALID.getCode(), exception2.getCode());
    
    BusinessException exception3 = assertThrows(BusinessException.class, () -> 
      adminService.updateUserStatus(-1L, banRequest));
    assertEquals(PARAM_INVALID.getCode(), exception3.getCode());
    
    // 3. 执行并验证异常 - requestDTO为null
    BusinessException exception4 = assertThrows(BusinessException.class, () -> 
      adminService.updateUserStatus(1001L, null));
    assertEquals(PARAM_INVALID.getCode(), exception4.getCode());
    
    // 4. 执行并验证异常 - isDisabled为null
    AdminUserStatusUpdateRequestDTO invalidRequest = new AdminUserStatusUpdateRequestDTO();
    BusinessException exception5 = assertThrows(BusinessException.class, () -> 
      adminService.updateUserStatus(1001L, invalidRequest));
    assertEquals(PARAM_INVALID.getCode(), exception5.getCode());
  }
  
  /**
   * 测试18：用户状态更新 - 更新失败
   */
  @Test
  void updateUserStatus_UpdateFailed() {
    // 1. Mock依赖行为：更新失败
    when(userMapper.selectById(eq(1001L))).thenReturn(validUser);
    when(userMapper.updateById(any(UserEntity.class))).thenReturn(0); // 更新影响行数为0
    
    // 2. 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> 
      adminService.updateUserStatus(1001L, banRequest));
    assertEquals(SERVER_ERROR.getCode(), exception.getCode());
    
    // 3. 验证依赖方法调用
    verify(userMapper, times(1)).selectById(eq(1001L));
    verify(userMapper, times(1)).updateById(any(UserEntity.class));
  }


}
