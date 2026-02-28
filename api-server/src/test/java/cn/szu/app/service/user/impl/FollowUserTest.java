package cn.szu.app.service.user.impl;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.model.dto.user.UserFollowRequestDTO;
import cn.szu.app.model.entity.FollowEntity;
import cn.szu.app.model.entity.UserStatsEntity;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.FollowMapper;
import cn.szu.app.mapper.UserStatsMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * UserService 关注/取消关注方法单元测试
 */
@ExtendWith(MockitoExtension.class)
public class FollowUserTest {

  // 模拟Mapper层（不操作真实数据库）
  @Mock
  private FollowMapper followMapper;

  @Mock
  private UserStatsMapper userStatsMapper;

  // 注入待测试的Service实现类
  @InjectMocks
  private UserServiceImpl userService;

  // 测试常量
  private static final Long USER_ID = 1001L; // 操作人ID
  private static final Long TARGET_USER_ID = 1002L; // 目标用户ID
  private static final Long SELF_USER_ID = 1001L; // 自己的ID（用于测试关注自己）

  // 初始化请求DTO
  private UserFollowRequestDTO followDto;
  private UserFollowRequestDTO unfollowDto;

  @BeforeEach
  void setUp() {
    // 初始化关注请求
    followDto = new UserFollowRequestDTO();
    followDto.setTargetUserId(TARGET_USER_ID);
    followDto.setAction("follow");

    // 初始化取消关注请求
    unfollowDto = new UserFollowRequestDTO();
    unfollowDto.setTargetUserId(TARGET_USER_ID);
    unfollowDto.setAction("unfollow");
  }

  /**
   * 测试场景1：正常关注（首次关注，统计数初始化）
   */
  @Test
  void testFollowUser_Success_FirstFollow() {
    // 1. 模拟前置条件：未关注过目标用户
    when(followMapper.selectByFollowerAndFollowing(USER_ID, TARGET_USER_ID)).thenReturn(null);

    // 2. 模拟用户统计数为空（首次关注）
    when(userStatsMapper.selectById(USER_ID)).thenReturn(null);
    when(userStatsMapper.selectById(TARGET_USER_ID)).thenReturn(null);

    // 3. 执行关注方法
    assertDoesNotThrow(() -> userService.followUser(USER_ID, followDto));

    // 4. 验证逻辑：
    // 4.1 验证插入关注关系
    verify(followMapper, times(1)).insert(any(FollowEntity.class));
    // 4.2 验证初始化关注者的统计数（插入）
    verify(userStatsMapper, times(1)).insert(argThat((UserStatsEntity stats) ->
      stats.getUserId().equals(USER_ID) && stats.getFollowingCount() == 1 && stats.getFansCount() == 0
    ));
    // 4.3 验证初始化被关注者的统计数（插入）
    verify(userStatsMapper, times(1)).insert(argThat((UserStatsEntity stats) ->
      stats.getUserId().equals(TARGET_USER_ID) && stats.getFansCount() == 1 && stats.getFollowingCount() == 0
    ));
  }

  /**
   * 测试场景2：正常关注（非首次关注，统计数+1）
   */
  @Test
  void testFollowUser_Success_NotFirstFollow() {
    // 1. 模拟前置条件：未关注过目标用户
    when(followMapper.selectByFollowerAndFollowing(USER_ID, TARGET_USER_ID)).thenReturn(null);

    // 2. 模拟用户已有统计数
    UserStatsEntity followerStats = new UserStatsEntity();
    followerStats.setUserId(USER_ID);
    followerStats.setFollowingCount(5); // 原有关注数5
    followerStats.setFansCount(10);
    when(userStatsMapper.selectById(USER_ID)).thenReturn(followerStats);

    UserStatsEntity followingStats = new UserStatsEntity();
    followingStats.setUserId(TARGET_USER_ID);
    followingStats.setFansCount(20); // 原有粉丝数20
    followingStats.setFollowingCount(3);
    when(userStatsMapper.selectById(TARGET_USER_ID)).thenReturn(followingStats);

    // 3. 执行关注方法
    assertDoesNotThrow(() -> userService.followUser(USER_ID, followDto));

    // 4. 验证逻辑：
    verify(followMapper, times(1)).insert(any(FollowEntity.class));
    // 关注数从5→6
    verify(userStatsMapper, times(1)).updateById(argThat((UserStatsEntity stats) ->
      stats.getUserId().equals(USER_ID) && stats.getFollowingCount() == 6
    ));
    // 粉丝数从20→21
    verify(userStatsMapper, times(1)).updateById(argThat((UserStatsEntity stats) ->
      stats.getUserId().equals(TARGET_USER_ID) && stats.getFansCount() == 21
    ));
  }

  /**
   * 测试场景3：正常取消关注（统计数-1）
   */
  @Test
  void testUnfollowUser_Success() {
    // 1. 模拟前置条件：已关注目标用户
    FollowEntity existFollow = new FollowEntity();
    existFollow.setFollowerId(USER_ID);
    existFollow.setFollowingId(TARGET_USER_ID);
    existFollow.setCreateTime(LocalDateTime.now());
    when(followMapper.selectByFollowerAndFollowing(USER_ID, TARGET_USER_ID)).thenReturn(existFollow);

    // 2. 模拟用户已有统计数
    UserStatsEntity followerStats = new UserStatsEntity();
    followerStats.setUserId(USER_ID);
    followerStats.setFollowingCount(6); // 原有关注数6
    when(userStatsMapper.selectById(USER_ID)).thenReturn(followerStats);

    UserStatsEntity followingStats = new UserStatsEntity();
    followingStats.setUserId(TARGET_USER_ID);
    followingStats.setFansCount(21); // 原有粉丝数21
    when(userStatsMapper.selectById(TARGET_USER_ID)).thenReturn(followingStats);

    // 3. 执行取消关注方法
    assertDoesNotThrow(() -> userService.followUser(USER_ID, unfollowDto));

    // 4. 验证逻辑：
    // 4.1 验证删除关注关系
    verify(followMapper, times(1)).deleteByFollowerAndFollowing(USER_ID, TARGET_USER_ID);
    // 4.2 关注数从6→5
    verify(userStatsMapper, times(1)).updateById(argThat((UserStatsEntity stats) ->
      stats.getUserId().equals(USER_ID) && stats.getFollowingCount() == 5
    ));
    // 4.3 粉丝数从21→20
    verify(userStatsMapper, times(1)).updateById(argThat((UserStatsEntity stats) ->
      stats.getUserId().equals(TARGET_USER_ID) && stats.getFansCount() == 20
    ));
  }

  /**
   * 测试场景4：参数异常 - 目标ID为空
   */
  @Test
  void testFollowUser_ParamError_TargetIdNull() {
    // 1. 构造错误请求：目标ID为空
    UserFollowRequestDTO errorDto = new UserFollowRequestDTO();
    errorDto.setTargetUserId(null);
    errorDto.setAction("follow");

    // 2. 执行方法，验证抛出异常
    BusinessException exception = assertThrows(BusinessException.class, () ->
      userService.followUser(USER_ID, errorDto)
    );

    // 3. 验证异常信息
    assertEquals("目标id不能为空", exception.getMessage());
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
  }

  /**
   * 测试场景5：参数异常 - 操作类型非法
   */
  @Test
  void testFollowUser_ParamError_InvalidAction() {
    // 1. 构造错误请求：操作类型为"invalid"
    UserFollowRequestDTO errorDto = new UserFollowRequestDTO();
    errorDto.setTargetUserId(TARGET_USER_ID);
    errorDto.setAction("invalid");

    // 2. 执行方法，验证抛出异常
    BusinessException exception = assertThrows(BusinessException.class, () ->
      userService.followUser(USER_ID, errorDto)
    );

    // 3. 验证异常信息
    assertEquals("操作类型非法", exception.getMessage());
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
  }

  /**
   * 测试场景6：参数异常 - 关注自己
   */
  @Test
  void testFollowUser_ParamError_FollowSelf() {
    // 1. 构造错误请求：目标ID=操作人ID
    UserFollowRequestDTO errorDto = new UserFollowRequestDTO();
    errorDto.setTargetUserId(SELF_USER_ID);
    errorDto.setAction("follow");

    // 2. 执行方法，验证抛出异常
    BusinessException exception = assertThrows(BusinessException.class, () ->
      userService.followUser(USER_ID, errorDto)
    );

    // 3. 验证异常信息
    assertEquals("禁止关注/取消关注自己", exception.getMessage());
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
  }

  /**
   * 测试场景7：业务异常 - 重复关注
   */
  @Test
  void testFollowUser_BusinessError_DuplicateFollow() {
    // 1. 模拟前置条件：已关注目标用户
    FollowEntity existFollow = new FollowEntity();
    existFollow.setFollowerId(USER_ID);
    existFollow.setFollowingId(TARGET_USER_ID);
    when(followMapper.selectByFollowerAndFollowing(USER_ID, TARGET_USER_ID)).thenReturn(existFollow);

    // 2. 执行方法，验证抛出异常
    BusinessException exception = assertThrows(BusinessException.class, () ->
      userService.followUser(USER_ID, followDto)
    );

    // 3. 验证异常信息
    assertEquals("已关注该用户，无需重复操作", exception.getMessage());
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    // 额外验证：未执行插入和更新操作
    verify(followMapper, never()).insert((FollowEntity) any());
    verify(userStatsMapper, never()).insert((UserStatsEntity) any());
    verify(userStatsMapper, never()).updateById((UserStatsEntity) any());
  }

  /**
   * 测试场景8：业务异常 - 取消未关注的用户
   */
  @Test
  void testUnfollowUser_BusinessError_UnfollowNotFollowed() {
    // 1. 模拟前置条件：未关注目标用户
    when(followMapper.selectByFollowerAndFollowing(USER_ID, TARGET_USER_ID)).thenReturn(null);

    // 2. 执行方法，验证抛出异常
    BusinessException exception = assertThrows(BusinessException.class, () ->
      userService.followUser(USER_ID, unfollowDto)
    );

    // 3. 验证异常信息
    assertEquals("未关注该用户，无需取消", exception.getMessage());
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    // 额外验证：未执行删除和更新操作
    verify(followMapper, never()).deleteByFollowerAndFollowing(anyLong(), anyLong());
    verify(userStatsMapper, never()).updateById((UserStatsEntity) any());
  }
}
