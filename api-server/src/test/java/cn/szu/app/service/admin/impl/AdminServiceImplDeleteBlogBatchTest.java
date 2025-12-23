package cn.szu.app.service.admin.impl;

import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.model.dto.admin.AdminBlogBatchDeleteResponseDTO;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.common.enums.ErrorCode;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AdminServiceImplDeleteBlogBatchTest {

  @Mock
  private BlogMapper blogMapper;

  @Mock
  private CommentMapper commentMapper;

  @InjectMocks
  private AdminServiceImpl adminService;

  // 测试常量
  private static final Long VALID_BLOG_ID_1 = 1001L;
  private static final Long VALID_BLOG_ID_2 = 1002L;
  private static final Long INVALID_BLOG_ID = -1L;
  private static final Long DELETED_BLOG_ID = 1003L;
  private static final Long NOT_EXIST_BLOG_ID = 9999L;

  // 全局测试数据（确保isDeleted值与业务代码完全一致）
  private BlogEntity validBlog1;
  private BlogEntity validBlog2;
  private BlogEntity deletedBlog;

  @BeforeEach
  void setUp() {
    // 初始化测试数据：重点确认isDeleted的取值（必须和业务代码的DeleteFlag枚举值完全一致）
    // 例如：DeleteFlag.NOT_DELETED.getCode() 是 0，DeleteFlag.DELETED.getCode() 是 1
    validBlog1 = new BlogEntity();
    validBlog1.setBlogId(VALID_BLOG_ID_1);
    validBlog1.setIsDeleted(DeleteFlag.NOT_DELETED.getCode()); // 未删除

    validBlog2 = new BlogEntity();
    validBlog2.setBlogId(VALID_BLOG_ID_2);
    validBlog2.setIsDeleted(DeleteFlag.NOT_DELETED.getCode()); // 未删除

    deletedBlog = new BlogEntity();
    deletedBlog.setBlogId(DELETED_BLOG_ID);
    deletedBlog.setIsDeleted(DeleteFlag.DELETED.getCode()); // 已删除

    // 清空所有Mock规则（避免跨测试方法干扰）
    reset(blogMapper, commentMapper);
  }

  /**
   * 测试场景1：批量删除有效且未删除的动态 - 正常流程
   */
  @Test
  void deleteBlogBatch_Success() {
    // 1. 准备参数
    List<Long> blogIds = Arrays.asList(VALID_BLOG_ID_1, VALID_BLOG_ID_2);

    // 2. 强制设置查询结果：返回2条有效未删除动态（绕过QueryWrapper匹配）
    when(blogMapper.selectList(any(QueryWrapper.class))).thenReturn(Arrays.asList(validBlog1, validBlog2));

    // 3. 模拟删除行为
    when(commentMapper.delete(any(QueryWrapper.class))).thenReturn(3); // 删3条评论
    when(blogMapper.delete(any(QueryWrapper.class))).thenReturn(2); // 删2条动态

    // 4. 执行测试
    AdminBlogBatchDeleteResponseDTO result = adminService.deleteBlogBatch(blogIds);

    // 5. 验证结果
    assertNotNull(result);
    assertEquals(2, result.getDeletedCount());

    // 6. 验证交互
    verify(blogMapper, times(1)).selectList(any());
    verify(commentMapper, times(1)).delete(any());
    verify(blogMapper, times(1)).delete(any());
  }

  /**
   * 测试场景2：动态ID列表为空 - 抛出参数异常
   */
  @Test
  void deleteBlogBatch_EmptyIdList_ThrowException() {
    // 执行测试并断言异常
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.deleteBlogBatch(Collections.emptyList()));

    // 验证异常
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("动态ID列表不能为空", exception.getMessage());

    // 验证无数据库操作
    verify(blogMapper, never()).selectList(any());
    verify(commentMapper, never()).delete(any());
    verify(blogMapper, never()).delete(any());
  }

  /**
   * 测试场景3：包含非法ID（负数）- 抛出参数异常
   */
  @Test
  void deleteBlogBatch_WithInvalidId_ThrowException() {
    // 准备参数
    List<Long> blogIds = Arrays.asList(VALID_BLOG_ID_1, INVALID_BLOG_ID);

    // 执行测试并断言异常
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.deleteBlogBatch(blogIds));

    // 验证异常
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertTrue(exception.getMessage().contains("动态ID不合法: " + INVALID_BLOG_ID));

    // 验证无数据库操作
    verify(blogMapper, never()).selectList(any());
    verify(commentMapper, never()).delete(any());
    verify(blogMapper, never()).delete(any());
  }

  /**
   * 测试场景4：包含空ID - 抛出参数异常
   */
  @Test
  void deleteBlogBatch_WithNullId_ThrowException() {
    // 准备参数
    List<Long> blogIds = new ArrayList<>();
    blogIds.add(VALID_BLOG_ID_1);
    blogIds.add(null);

    // 执行测试并断言异常
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.deleteBlogBatch(blogIds));

    // 验证异常
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertTrue(exception.getMessage().contains("动态ID不合法: null"));
  }

  /**
   * 测试场景5：所有动态均已删除或不存在 - 返回删除0条
   */
  @Test
  void deleteBlogBatch_AllInvalid_ReturnZero() {
    // 1. 准备参数：已删除ID + 不存在ID
    List<Long> blogIds = Arrays.asList(DELETED_BLOG_ID, NOT_EXIST_BLOG_ID);

    // 2. Mock查询：返回空列表（因为deletedBlog的is_deleted不匹配查询条件）
    // 业务代码会提前返回，不执行删除，不抛出异常
    when(blogMapper.selectList(any(QueryWrapper.class))).thenReturn(Collections.emptyList());

    // 3. 执行测试（预期无异常，返回删除数0）
    AdminBlogBatchDeleteResponseDTO result = adminService.deleteBlogBatch(blogIds);

    // 4. 验证结果
    assertNotNull(result);
    assertEquals(0, result.getDeletedCount());
    verify(blogMapper, times(1)).selectList(any());
    verify(commentMapper, never()).delete(any()); // 未执行删除
    verify(blogMapper, never()).delete(any());    // 未执行删除
  }

  /**
   * 测试场景6：部分动态有效，部分无效 - 只删除有效动态
   */
  @Test
  void deleteBlogBatch_PartialValid_Success() {
    // 1. 准备参数：有效ID + 已删除ID + 不存在ID
    List<Long> blogIds = Arrays.asList(VALID_BLOG_ID_1, DELETED_BLOG_ID, NOT_EXIST_BLOG_ID);

    // 2. 强制设置查询结果：返回1条有效 + 1条已删除（不存在的无数据）
    List<BlogEntity> queryResult = new ArrayList<>();
    queryResult.add(validBlog1); // 有效未删除
    queryResult.add(deletedBlog); // 已删除
    when(blogMapper.selectList(any(QueryWrapper.class))).thenReturn(queryResult);

    // 3. 模拟删除行为：仅删除1条有效动态
    when(commentMapper.delete(any(QueryWrapper.class))).thenReturn(2); // 删2条评论
    when(blogMapper.delete(any(QueryWrapper.class))).thenReturn(1); // 删1条动态

    // 4. 执行测试
    AdminBlogBatchDeleteResponseDTO result = adminService.deleteBlogBatch(blogIds);

    // 5. 验证结果：必须返回1
    assertNotNull(result);
    assertEquals(1, result.getDeletedCount());

    // 6. 验证交互
    verify(blogMapper, times(1)).selectList(any());
    verify(commentMapper, times(1)).delete(any());
    verify(blogMapper, times(1)).delete(any());
  }

  /**
   * 测试场景7：动态删除失败（影响行数0）- 抛出服务器异常
   */
  @Test
  void deleteBlogBatch_DeleteFailed_ThrowException() {
    // 1. 准备参数
    List<Long> blogIds = Arrays.asList(VALID_BLOG_ID_1);

    // 2. 强制返回有效未删除动态
    when(blogMapper.selectList(any(QueryWrapper.class))).thenReturn(Collections.singletonList(validBlog1));

    // 3. 模拟删除：评论删成功，动态删失败（返回0）
    when(commentMapper.delete(any(QueryWrapper.class))).thenReturn(1);
    when(blogMapper.delete(any(QueryWrapper.class))).thenReturn(0);

    // 4. 执行测试并断言异常
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.deleteBlogBatch(blogIds));

    // 5. 验证异常
    assertEquals(ErrorCode.SERVER_ERROR.getCode(), exception.getCode());
    assertEquals("批量删除动态失败", exception.getMessage());

    // 6. 验证交互
    verify(blogMapper, times(1)).selectList(any());
    verify(commentMapper, times(1)).delete(any());
    verify(blogMapper, times(1)).delete(any());
  }

  /**
   * 测试场景8：数据库操作异常 - 抛出服务器异常
   */
  @Test
  void deleteBlogBatch_DbException_ThrowException() {
    // 1. 准备参数
    List<Long> blogIds = Arrays.asList(VALID_BLOG_ID_1);

    // 2. 模拟数据库异常
    when(blogMapper.selectList(any(QueryWrapper.class))).thenThrow(new RuntimeException("数据库连接超时"));

    // 3. 执行测试并断言异常
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.deleteBlogBatch(blogIds));

    // 4. 验证异常
    assertEquals(ErrorCode.SERVER_ERROR.getCode(), exception.getCode());
    assertEquals("删除动态过程中发生错误，请稍后重试", exception.getMessage());
  }
}


