package cn.szu.app.service.user.impl;

import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.model.dto.user.UserStatisticsResponseDTO;
import cn.szu.app.model.entity.UserStatsEntity;
import cn.szu.app.mapper.UserStatsMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class GetUserStatisticsTest {

  // 模拟 Mapper 依赖（MyBatis-Plus Mapper）
  @Mock
  private UserStatsMapper userStatsMapper;

  // 将模拟的 Mapper 注入到待测试的 Service 实例
  @InjectMocks
  private UserServiceImpl userService;

  /**
   * 测试场景1：传入 NULL 的 userId
   * 预期结果：抛出 BusinessException，错误码为 ACCOUNT_NOT_FOUND
   */
  @Test
  void getUserStatistics_WithNullUserId_ThrowsAccountNotFound() {
    // 执行方法并捕获异常
    BusinessException exception = Assertions.assertThrows(
      BusinessException.class,
      () -> userService.getUserStatistics(null)
    );

    // 断言异常信息
    Assertions.assertEquals(ErrorCode.ACCOUNT_NOT_FOUND.getCode(), exception.getCode());
  }

  /**
   * 测试场景2：传入有效 userId，但数据库无对应统计数据
   * 预期结果：抛出 BusinessException，错误码为 ACCOUNT_NOT_FOUND
   */
  @Test
  void getUserStatistics_WithNonExistentUserId_ThrowsAccountNotFound() {
    // 准备测试数据
    Long nonExistentUserId = 9999L;

    // Mock Mapper 行为：查询不存在的用户返回 null
    when(userStatsMapper.selectById(nonExistentUserId)).thenReturn(null);

    // 执行方法并捕获异常
    BusinessException exception = Assertions.assertThrows(
      BusinessException.class,
      () -> userService.getUserStatistics(nonExistentUserId)
    );

    // 断言异常信息
    Assertions.assertEquals(ErrorCode.ACCOUNT_NOT_FOUND.getCode(), exception.getCode());
  }

  /**
   * 测试场景3：传入有效 userId，且数据库有对应统计数据
   * 预期结果：返回正确的 UserStatisticsResponseDTO，字段值与数据库实体一致
   */
  @Test
  void getUserStatistics_WithValidUserId_ReturnsCorrectDTO() {
    // 1. 准备测试数据
    Long validUserId = 1001L;
    UserStatsEntity mockStatsEntity = new UserStatsEntity();
    mockStatsEntity.setBlogCount(10);    // 博客数量
    mockStatsEntity.setLikeReceivedCount(200);  // 获赞数量
    mockStatsEntity.setFollowingCount(50); // 关注数量
    mockStatsEntity.setFansCount(150);  // 粉丝数量

    // 2. Mock Mapper 行为：查询存在的用户返回模拟实体
    when(userStatsMapper.selectById(validUserId)).thenReturn(mockStatsEntity);

    // 3. 执行测试方法
    UserStatisticsResponseDTO result = userService.getUserStatistics(validUserId);

    // 4. 断言结果正确性
    Assertions.assertNotNull(result);
    Assertions.assertEquals(mockStatsEntity.getBlogCount(), result.getBlogCount());
    Assertions.assertEquals(mockStatsEntity.getLikeReceivedCount(), result.getLikeCount());
    Assertions.assertEquals(mockStatsEntity.getFollowingCount(), result.getFollowCount());
    Assertions.assertEquals(mockStatsEntity.getFansCount(), result.getFansCount());
  }
}
