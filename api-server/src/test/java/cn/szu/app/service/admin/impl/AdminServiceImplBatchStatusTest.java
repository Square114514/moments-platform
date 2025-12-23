package cn.szu.app.service.admin.impl;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.model.dto.admin.AdminUserBatchStatusResponseDTO;
import cn.szu.app.model.entity.UserEntity;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceImplBatchStatusTest {

  @Mock
  private UserMapper userMapper;

  @InjectMocks
  private AdminServiceImpl adminService;

  private List<Long> validUserIds;
  private List<UserEntity> existUsers;

  @BeforeEach
  void setUp() {
    // 初始化测试数据
    validUserIds = Arrays.asList(1L, 2L);

    UserEntity user1 = new UserEntity();
    user1.setUserId(1L);
    user1.setUserState(1); // 正常状态
    user1.setUpdateTime(LocalDateTime.now());

    UserEntity user2 = new UserEntity();
    user2.setUserId(2L);
    user2.setUserState(0); // 禁用状态
    user2.setUpdateTime(LocalDateTime.now());

    existUsers = Arrays.asList(user1, user2);
  }

  @Test
  @DisplayName("批量更新用户状态 - 成功路径")
  void testSetUserBatchStatus_Success() {
    // 1. 测试数据
    List<Long> userIds = List.of(1L, 2L); // 测试用用户ID列表
    Boolean isDisabled = true; // 目标状态：禁用

    // 2. Mock 核心依赖
    // 模拟查询用户存在
    UserEntity user1 = new UserEntity();
    user1.setUserId(1L);
    UserEntity user2 = new UserEntity();
    user2.setUserId(2L);
    when(userMapper.selectBatchIds(userIds)).thenReturn(List.of(user1, user2));

    // 模拟更新成功（返回受影响行数）
    when(userMapper.update(isNull(), any(UpdateWrapper.class))).thenReturn(2);

    // 3. 执行测试方法
    AdminUserBatchStatusResponseDTO result = adminService.setUserBatchStatus(userIds, isDisabled);

    // 4. 断言
    assertThat(result).isNotNull(); // 结果非空
    assertThat(result.getUserList()).hasSize(2); // 返回的用户列表数量正确
    // 验证返回的状态与入参一致
    result.getUserList().forEach(status -> assertThat(status.getIsDisabled()).isEqualTo(isDisabled));

    // 5. 交互验证
    verify(userMapper).selectBatchIds(userIds); // 验证查询用户
    verify(userMapper).update(isNull(), any(UpdateWrapper.class)); // 验证更新操作
  }

  @Test
  @DisplayName("批量更新用户状态 - 部分用户不存在")
  void testSetUserBatchStatus_PartialExist() {
    // 模拟数据
    List<Long> userIds = Arrays.asList(1L, 3L); // 3L不存在
    when(userMapper.selectBatchIds(userIds)).thenReturn(Collections.singletonList(existUsers.get(0)));
    when(userMapper.update(any(), any(UpdateWrapper.class))).thenReturn(1);

    // 执行方法
    AdminUserBatchStatusResponseDTO result = adminService.setUserBatchStatus(userIds, false);

    // 验证结果
    assertThat(result.getUserList()).hasSize(1);
    assertThat(result.getUserList().get(0).getUserId()).isEqualTo(1L);
    assertThat(result.getUserList().get(0).getIsDisabled()).isFalse();
  }

  @Test
  @DisplayName("批量更新用户状态 - 用户ID列表为空")
  void testSetUserBatchStatus_EmptyIds() {
    // 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.setUserBatchStatus(Collections.emptyList(), true));

    assertThat(exception.getCode()).isEqualTo(ErrorCode.PARAM_INVALID.getCode());
    verify(userMapper, never()).selectBatchIds(any());
  }

  @Test
  @DisplayName("批量更新用户状态 - 所有用户不存在")
  void testSetUserBatchStatus_AllNotExist() {
    // 模拟数据
    List<Long> invalidIds = Arrays.asList(99L, 100L);
    when(userMapper.selectBatchIds(invalidIds)).thenReturn(Collections.emptyList());

    // 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.setUserBatchStatus(invalidIds, true));

    assertThat(exception.getCode()).isEqualTo(ErrorCode.ACCOUNT_NOT_FOUND.getCode());
    verify(userMapper, never()).update(any(), any());
  }

  @Test
  @DisplayName("批量更新用户状态 - 更新操作失败")
  void testSetUserBatchStatus_UpdateFailed() {
    // 模拟数据
    when(userMapper.selectBatchIds(validUserIds)).thenReturn(existUsers);
    when(userMapper.update(any(), any(UpdateWrapper.class))).thenReturn(0);

    // 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.setUserBatchStatus(validUserIds, true));

    assertThat(exception.getCode()).isEqualTo(ErrorCode.SERVER_ERROR.getCode());
  }
}
