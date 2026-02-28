package cn.szu.app.service.user.impl;

import cn.szu.app.model.dto.user.AuthorInfoDTO;
import cn.szu.app.model.dto.user.UserGetFansOrFollowingResponseDTO;
import cn.szu.app.model.entity.FollowEntity;
import cn.szu.app.model.entity.UserEntity;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.FollowMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.service.user.impl.UserServiceImpl;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * UserService 中 getFans / getFollowing 方法测试类
 */
@ExtendWith(MockitoExtension.class) // 启用Mockito扩展
class GetFansOrFollowingTest {

  private static final Logger log = LoggerFactory.getLogger(UserServiceImplTest.class);

  // 待测试的服务类（自动注入Mock依赖）
  @InjectMocks
  private UserServiceImpl userService;

  // 模拟Mapper依赖
  @Mock
  private FollowMapper followMapper;

  @Mock
  private UserMapper userMapper;

  // 测试用常量
  private static final Long TEST_USER_ID = 10086L;
  private static final int TEST_PAGE = 1;
  private static final int TEST_SIZE = 10;

  // 模拟数据：关注关系实体
  private FollowEntity mockFollowEntity;
  // 模拟数据：用户实体
  private UserEntity mockUserEntity;

  /**
   * 每个测试方法执行前初始化模拟数据
   */
  @BeforeEach
  void setUp() {
    // 1. 初始化模拟关注关系
    mockFollowEntity = new FollowEntity();
    mockFollowEntity.setFollowerId(10086L); // 粉丝/关注者ID
    mockFollowEntity.setFollowingId(10010L); // 被关注者ID

    // 2. 初始化模拟用户信息
    mockUserEntity = new UserEntity();
    mockUserEntity.setUserId(10010L);
    mockUserEntity.setNickname("测试用户");
    mockUserEntity.setAvatar("https://test.com/avatar.jpg");
  }

  // ====================== getFans 方法测试 ======================

  /**
   * 测试场景1：getFans - 分页参数不合法（page<1、size>100），验证参数自动修正
   */
  @Test
  void getFans_InvalidPageParam_ShouldCorrectParam() {
    // 准备：传入不合法参数
    int invalidPage = 0;
    int invalidSize = 200;
    Long userId = TEST_USER_ID;

    // 模拟：followMapper.selectPage 返回空分页结果
    Page<FollowEntity> emptyPage = new Page<>(1, 10);
    emptyPage.setTotal(0L);
    when(followMapper.selectPage(any(Page.class), any())).thenReturn(emptyPage);

    // 执行
    UserGetFansOrFollowingResponseDTO result = userService.getFans(invalidPage, invalidSize, userId);

    // 验证：参数是否被修正
    assertEquals(1, result.getPage()); // page修正为1
    assertEquals(10, result.getSize()); // size修正为10
    assertEquals(0L, result.getTotal());
    assertTrue(result.getUserList().isEmpty());
  }

  /**
   * 测试场景2：getFans - 用户ID为空，验证抛出BusinessException
   */
  @Test
  void getFans_NullUserId_ShouldThrowBusinessException() {
    // 准备：userId=null
    Long nullUserId = null;

    // 执行 & 验证：抛出异常，且异常信息/错误码正确
    BusinessException exception = assertThrows(BusinessException.class,
      () -> userService.getFans(TEST_PAGE, TEST_SIZE, nullUserId));
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("用户id不能为空", exception.getMessage());
  }

  /**
   * 测试场景3：getFans - 无粉丝数据，验证返回空列表+正确分页参数
   */
  @Test
  void getFans_NoFansData_ShouldReturnEmptyList() {
    // 准备：构建空分页结果
    Page<FollowEntity> emptyPage = new Page<>(TEST_PAGE, TEST_SIZE);
    emptyPage.setRecords(Collections.emptyList());
    emptyPage.setTotal(0L);

    // 模拟：followMapper查询返回空数据
    when(followMapper.selectPage(any(Page.class), any())).thenReturn(emptyPage);

    // 执行
    UserGetFansOrFollowingResponseDTO result = userService.getFans(TEST_PAGE, TEST_SIZE, TEST_USER_ID);

    // 验证
    assertTrue(result.getUserList().isEmpty());
    assertEquals(TEST_PAGE, result.getPage());
    assertEquals(TEST_SIZE, result.getSize());
    assertEquals(0L, result.getTotal());
  }

  /**
   * 测试场景4：getFans - 有粉丝数据，验证返回数据正确
   */
  @Test
  void getFans_HasFansData_ShouldReturnCorrectData() {
    // 准备：构建有数据的分页结果
    List<FollowEntity> followList = Collections.singletonList(mockFollowEntity);
    Page<FollowEntity> dataPage = new Page<>(TEST_PAGE, TEST_SIZE);
    dataPage.setRecords(followList);
    dataPage.setTotal(1L);

    // 模拟：followMapper查询返回粉丝数据
    when(followMapper.selectPage(any(Page.class), any())).thenReturn(dataPage);
    // 模拟：userMapper批量查询返回用户信息
    List<UserEntity> userList = Collections.singletonList(mockUserEntity);
    when(userMapper.selectBatchIds(anySet())).thenReturn(userList);

    // 执行
    UserGetFansOrFollowingResponseDTO result = userService.getFans(TEST_PAGE, TEST_SIZE, TEST_USER_ID);

    // 验证：分页参数正确
    assertEquals(TEST_PAGE, result.getPage());
    assertEquals(TEST_SIZE, result.getSize());
    assertEquals(1L, result.getTotal());
    // 验证：返回的粉丝数据正确
    List<AuthorInfoDTO> authorList = result.getUserList();
    assertEquals(1, authorList.size());
    AuthorInfoDTO author = authorList.get(0);
    assertEquals(mockFollowEntity.getFollowerId(), author.getUserId());
    assertEquals(mockUserEntity.getNickname(), "测试用户");
    assertEquals(mockUserEntity.getAvatar(), "https://test.com/avatar.jpg");

    // 验证：Mapper方法被正确调用
    verify(followMapper, times(1)).selectPage(any(Page.class), any());
    verify(userMapper, times(1)).selectBatchIds(anySet());
  }

  // ====================== getFollowing 方法测试 ======================

  /**
   * 测试场景1：getFollowing - 分页参数不合法，验证参数自动修正
   */
  @Test
  void getFollowing_InvalidPageParam_ShouldCorrectParam() {
    // 准备：传入不合法参数
    int invalidPage = -1;
    int invalidSize = 0;
    Long userId = TEST_USER_ID;

    // 模拟：followMapper返回空分页
    Page<FollowEntity> emptyPage = new Page<>(1, 10);
    emptyPage.setTotal(0L);
    when(followMapper.selectPage(any(Page.class), any())).thenReturn(emptyPage);

    // 执行
    UserGetFansOrFollowingResponseDTO result = userService.getFollowing(invalidPage, invalidSize, userId);

    // 验证
    assertEquals(1, result.getPage());
    assertEquals(10, result.getSize());
  }

  /**
   * 测试场景2：getFollowing - 用户ID为空，验证抛出异常
   */
  @Test
  void getFollowing_NullUserId_ShouldThrowBusinessException() {
    // 执行 & 验证
    BusinessException exception = assertThrows(BusinessException.class,
      () -> userService.getFollowing(TEST_PAGE, TEST_SIZE, null));
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("用户id不能为空", exception.getMessage());
  }

  /**
   * 测试场景3：getFollowing - 无关注数据，验证返回空列表
   */
  @Test
  void getFollowing_NoFollowingData_ShouldReturnEmptyList() {
    // 准备：空分页
    Page<FollowEntity> emptyPage = new Page<>(TEST_PAGE, TEST_SIZE);
    emptyPage.setRecords(Collections.emptyList());
    emptyPage.setTotal(0L);
    when(followMapper.selectPage(any(Page.class), any())).thenReturn(emptyPage);

    // 执行
    UserGetFansOrFollowingResponseDTO result = userService.getFollowing(TEST_PAGE, TEST_SIZE, TEST_USER_ID);

    // 验证
    assertTrue(result.getUserList().isEmpty());
    assertEquals(0L, result.getTotal());
  }

  /**
   * 测试场景4：getFollowing - 有关注数据，验证返回数据正确
   */
  @Test
  void getFollowing_HasFollowingData_ShouldReturnCorrectData() {
    // 准备：构建关注数据
    List<FollowEntity> followList = Collections.singletonList(mockFollowEntity);
    Page<FollowEntity> dataPage = new Page<>(TEST_PAGE, TEST_SIZE);
    dataPage.setRecords(followList);
    dataPage.setTotal(1L);

    // 模拟
    when(followMapper.selectPage(any(Page.class), any())).thenReturn(dataPage);
    List<UserEntity> userList = Collections.singletonList(mockUserEntity);
    when(userMapper.selectBatchIds(anySet())).thenReturn(userList);

    // 执行
    UserGetFansOrFollowingResponseDTO result = userService.getFollowing(TEST_PAGE, TEST_SIZE, TEST_USER_ID);

    // 验证
    assertEquals(1, result.getUserList().size());
    AuthorInfoDTO author = result.getUserList().get(0);
    assertEquals(mockFollowEntity.getFollowingId(), author.getUserId()); // 关注列表取followingId
    assertEquals(mockUserEntity.getNickname(), author.getNickname());
    verify(followMapper, times(1)).selectPage(any(Page.class), any());
    verify(userMapper, times(1)).selectBatchIds(anySet());
  }
}
