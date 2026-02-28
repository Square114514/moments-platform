package cn.szu.app.service.user.impl;

import cn.szu.app.model.dto.user.UserSearchRequestDTO;
import cn.szu.app.model.dto.user.UserSearchResponseDTO;
import cn.szu.app.model.entity.UserEntity;
import cn.szu.app.model.entity.UserStatsEntity;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.mapper.UserStatsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserSearchTest {

  // 模拟日志（如需验证日志可扩展）
  private static final Logger log = LoggerFactory.getLogger(UserServiceImplTest.class);

  @Mock
  private UserMapper userMapper;

  @Mock
  private UserStatsMapper userStatsMapper;

  @InjectMocks
  private UserServiceImpl userService; // 替换为实际的Service类名

  // 测试基础数据
  private UserSearchRequestDTO baseRequest;
  private UserEntity testUser1;
  private UserEntity testUser2;
  private UserStatsEntity testStats1;
  private UserStatsEntity testStats2;
  private Page<UserEntity> mockUserPage;

  @BeforeEach
  void setUp() {
    // 初始化基础请求参数
    baseRequest = new UserSearchRequestDTO();
    baseRequest.setPage(1);
    baseRequest.setSize(10);
    baseRequest.setKeyword("测试");
    baseRequest.setSort("default");

    // 初始化测试用户1
    testUser1 = new UserEntity();
    testUser1.setUserId(1001L);
    testUser1.setNickname("测试用户1");
    testUser1.setAvatar("http://test/avatar1.jpg");
    testUser1.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    // 初始化测试用户2
    testUser2 = new UserEntity();
    testUser2.setUserId(1002L);
    testUser2.setNickname("测试用户2");
    testUser2.setAvatar("http://test/avatar2.jpg");
    testUser2.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    // 初始化用户统计1（粉丝数100，动态数20）
    testStats1 = new UserStatsEntity();
    testStats1.setUserId(1001L);
    testStats1.setFansCount(100);
    testStats1.setBlogCount(20);

    // 初始化用户统计2（粉丝数50，动态数30）
    testStats2 = new UserStatsEntity();
    testStats2.setUserId(1002L);
    testStats2.setFansCount(50);
    testStats2.setBlogCount(30);

    // 初始化分页对象（包含2个用户）
    mockUserPage = new Page<>(1, 10);
    mockUserPage.setRecords(Arrays.asList(testUser1, testUser2));
    mockUserPage.setTotal(2);
  }

  /**
   * 测试正常搜索场景：有数据、分页参数合法、关联统计数据完整
   */
  @Test
  void searchUsers_WithValidParams_HasData() {
    // 1. Mock 依赖方法返回值
    when(userMapper.selectPage(any(Page.class), any())).thenReturn(mockUserPage);
    when(userStatsMapper.selectList(any())).thenReturn(Arrays.asList(testStats1, testStats2));

    // 2. 执行测试方法
    UserSearchResponseDTO response = userService.searchUsers(baseRequest);

    // 3. 验证业务结果
    assertNotNull(response);
    assertEquals(1, response.getPage());
    assertEquals(10, response.getSize());
    assertEquals(2, response.getTotal());
    assertEquals(2, response.getUserList().size());

    // 断言用户1的信息
    UserSearchResponseDTO.UserInfoDTO user1DTO = response.getUserList().get(0);
    assertEquals(1001L, user1DTO.getUserId());
    assertEquals("测试用户1", user1DTO.getNickname());
    assertEquals("http://test/avatar1.jpg", user1DTO.getAvatar());
    assertEquals(100, user1DTO.getFansCount());
    assertEquals(20, user1DTO.getBlogCount());

    // 断言用户2的信息
    UserSearchResponseDTO.UserInfoDTO user2DTO = response.getUserList().get(1);
    assertEquals(1002L, user2DTO.getUserId());
    assertEquals("测试用户2", user2DTO.getNickname());
    assertEquals("http://test/avatar2.jpg", user2DTO.getAvatar());
    assertEquals(50, user2DTO.getFansCount());
    assertEquals(30, user2DTO.getBlogCount());

    // 4. 只验证方法调用次数
    verify(userMapper, times(1)).selectPage(any(Page.class), any());
    verify(userStatsMapper, times(1)).selectList(any());
  }

  /**
   * 测试分页参数修正：page<1 修正为1，size<1/＞100 修正为10
   */
  @Test
  void searchUsers_WithInvalidPageSize_AdjustParams() {
    //  定义参数捕获器
    ArgumentCaptor<Page> pageCaptor = ArgumentCaptor.forClass(Page.class);

    // Mock 空分页结果（匹配所有Page参数）
    Page<UserEntity> emptyPage = new Page<>(1, 10);
    emptyPage.setRecords(Collections.emptyList());
    emptyPage.setTotal(0);
    when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(emptyPage);

    //  场景1：page=0（<1）、size=0（<1）
    UserSearchRequestDTO invalidRequest = new UserSearchRequestDTO();
    invalidRequest.setPage(0);
    invalidRequest.setSize(0);
    invalidRequest.setKeyword("测试");
    UserSearchResponseDTO response1 = userService.searchUsers(invalidRequest);

    // 断言第一次分页参数修正
    assertEquals(1, response1.getPage());
    assertEquals(10, response1.getSize());
    assertEquals(0, response1.getTotal());
    assertTrue(response1.getUserList().isEmpty());

    // 场景2：page=3、size=200（>100）
    invalidRequest.setPage(3);
    invalidRequest.setSize(200);
    UserSearchResponseDTO response2 = userService.searchUsers(invalidRequest);

    // 断言第二次分页参数修正
    assertEquals(3, response2.getPage());
    assertEquals(10, response2.getSize());
    assertEquals(0, response2.getTotal());
    assertTrue(response2.getUserList().isEmpty());

    verify(userMapper, times(2)).selectPage(pageCaptor.capture(), any(LambdaQueryWrapper.class));
    List<Page> capturedPages = pageCaptor.getAllValues();

    // 验证第一次调用的分页参数（page=1, size=10）
    assertEquals(1, capturedPages.get(0).getCurrent());
    assertEquals(10, capturedPages.get(0).getSize());

    // 验证第二次调用的分页参数（page=3, size=10）
    assertEquals(3, capturedPages.get(1).getCurrent());
    assertEquals(10, capturedPages.get(1).getSize());
  }

  /**
   * 测试无搜索结果场景
   */
  @Test
  void searchUsers_WithNoData_ReturnEmpty() {
    // 1. Mock 空结果
    Page<UserEntity> emptyPage = new Page<>(1, 10);
    emptyPage.setRecords(Collections.emptyList());
    emptyPage.setTotal(0);
    when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(emptyPage);

    // 2. 执行方法
    UserSearchResponseDTO response = userService.searchUsers(baseRequest);

    // 3. 断言空结果
    assertNotNull(response);
    assertEquals(1, response.getPage());
    assertEquals(10, response.getSize());
    assertEquals(0, response.getTotal());
    assertTrue(response.getUserList().isEmpty());

    // 验证无统计数据查询（无用户数据时不查统计）
    verify(userStatsMapper, never()).selectList(any());
  }

  /**
   * 测试按粉丝数排序场景：粉丝数降序，粉丝数相同则按动态数降序
   */
  @Test
  void searchUsers_WithSortFans_SortByFansDesc() {
    // 1. 构造请求（按粉丝数排序）
    baseRequest.setSort("fans");

    // 2. Mock 依赖返回值
    when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockUserPage);
    when(userStatsMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testStats1, testStats2));

    // 3. 执行方法
    UserSearchResponseDTO response = userService.searchUsers(baseRequest);

    // 4. 断言排序结果（用户1粉丝数100 > 用户2粉丝数50，所以用户1排在前）
    List<UserSearchResponseDTO.UserInfoDTO> userList = response.getUserList();
    assertEquals(1001L, userList.get(0).getUserId()); // 粉丝数高的在前
    assertEquals(1002L, userList.get(1).getUserId());

    // 扩展测试：粉丝数相同，按动态数降序
    // 重置统计数据，让两个用户粉丝数相同
    testStats1.setFansCount(80);
    testStats2.setFansCount(80);
    testStats1.setBlogCount(15);
    testStats2.setBlogCount(25);

    when(userStatsMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testStats1, testStats2));
    UserSearchResponseDTO response2 = userService.searchUsers(baseRequest);
    List<UserSearchResponseDTO.UserInfoDTO> userList2 = response2.getUserList();
    assertEquals(1002L, userList2.get(0).getUserId()); // 动态数高的在前
    assertEquals(1001L, userList2.get(1).getUserId());
  }

  /**
   * 测试统计数据缺失场景：部分用户无统计数据（粉丝数/动态数默认0）
   */
  @Test
  void searchUsers_WithMissingStats_HandleGracefully() {
    // 1. Mock 仅返回用户1的统计数据，用户2无统计
    when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockUserPage);
    when(userStatsMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(testStats1));

    // 2. 执行方法
    UserSearchResponseDTO response = userService.searchUsers(baseRequest);

    // 3. 断言缺失统计的用户默认值
    UserSearchResponseDTO.UserInfoDTO user1DTO = response.getUserList().get(0);
    UserSearchResponseDTO.UserInfoDTO user2DTO = response.getUserList().get(1);

    assertEquals(100, user1DTO.getFansCount()); // 有统计数据
    assertEquals(20, user1DTO.getBlogCount());

    assertEquals(0, user2DTO.getFansCount()); // 无统计数据，默认0
    assertEquals(0, user2DTO.getBlogCount());
  }

}
