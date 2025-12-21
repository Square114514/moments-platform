package cn.szu.app.service.admin.impl;

import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.model.dto.blog.BlogDeleteRespDTO;
import cn.szu.app.model.entity.BlogEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * BlogService 删除动态方法测试
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class BlogServiceDeleteBlogTest {

  private static final Logger log = LoggerFactory.getLogger(BlogServiceDeleteBlogTest.class);

  // 待测试的服务类
  @InjectMocks
  private AdminServiceImpl adminService;

  // Mock Mapper依赖
  @Mock
  private BlogMapper blogMapper;

  @Mock
  private CommentMapper commentMapper;

  // 测试常量
  private static final Long VALID_BLOG_ID = 1001L;          // 有效且未删除的动态ID
  private static final Long INVALID_BLOG_ID = -1L;          // 非法ID（负数）
  private static final Long NULL_BLOG_ID = null;            // 空ID
  private static final Long NOT_EXIST_BLOG_ID = 9999L;      // 不存在的动态ID
  private static final Long DELETED_BLOG_ID = 1002L;        // 已逻辑删除的动态ID

  /**
   * 测试场景1：删除有效且未删除的动态 - 正常流程
   */
  @Test
  void deleteBlog_Success() {
    // 1. 构建测试数据：未删除的动态
    BlogEntity existBlog = new BlogEntity();
    existBlog.setBlogId(VALID_BLOG_ID);
    existBlog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode()); // isDeleted=0

    // 2. Mock MP的selectById（自动过滤已删除数据，返回未删除的动态）
    when(blogMapper.selectById(VALID_BLOG_ID)).thenReturn(existBlog);

    // 3. Mock MP的deleteById（逻辑删除，返回影响行数1）
    when(blogMapper.deleteById(VALID_BLOG_ID)).thenReturn(1);

    // 4. Mock 评论级联删除（返回影响行数5）
    when(commentMapper.delete(any())).thenReturn(5);

    // 5. 执行测试方法
    BlogDeleteRespDTO result = adminService.deleteBlog(VALID_BLOG_ID);

    // 6. 断言结果正确性
    assertNotNull(result);
    assertTrue(result.isDeleted());

    // 7. 验证Mapper方法调用次数
    verify(blogMapper, times(1)).selectById(VALID_BLOG_ID);
    verify(blogMapper, times(1)).deleteById(VALID_BLOG_ID);
    verify(commentMapper, times(1)).delete(any());

    log.info("测试场景1（正常删除）执行成功");
  }

  /**
   * 测试场景2：删除非法ID（负数）- 抛出参数非法异常
   */
  @Test
  void deleteBlog_InvalidId_Negative() {
    // 1. 执行测试方法并断言异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.deleteBlog(INVALID_BLOG_ID));

    // 2. 断言异常信息（匹配你的错误码和提示）
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("动态ID不合法", exception.getMessage());

    // 3. 验证未调用任何数据库操作
    verify(blogMapper, never()).selectById(any());
    verify(blogMapper, never()).deleteById((BlogEntity) any());
    verify(commentMapper, never()).delete(any());

    log.info("测试场景2（删除负数ID）执行成功");
  }

  /**
   * 测试场景3：删除空ID - 抛出参数非法异常
   */
  @Test
  void deleteBlog_InvalidId_Null() {
    // 1. 执行测试方法并断言异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.deleteBlog(NULL_BLOG_ID));

    // 2. 断言异常信息
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("动态ID不合法", exception.getMessage());

    // 3. 验证未调用数据库操作
    verify(blogMapper, never()).selectById(any());
    verify(blogMapper, never()).deleteById((BlogEntity) any());
    verify(commentMapper, never()).delete(any());

    log.info("测试场景3（删除空ID）执行成功");
  }

  /**
   * 测试场景4：删除不存在的动态 - 抛出不存在异常
   */
  @Test
  void deleteBlog_NotExist() {
    // 1. Mock MP的selectById（返回null，表示动态不存在）
    when(blogMapper.selectById(NOT_EXIST_BLOG_ID)).thenReturn(null);

    // 2. 执行测试方法并断言异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.deleteBlog(NOT_EXIST_BLOG_ID));

    // 3. 断言异常信息
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("动态不存在或已被删除", exception.getMessage());

    // 4. 验证删除方法未被调用
    verify(blogMapper, never()).deleteById((BlogEntity) any());
    verify(commentMapper, never()).delete(any());

    log.info("测试场景4（删除不存在的动态）执行成功");
  }

  /**
   * 测试场景5：删除已逻辑删除的动态 - 抛出不存在/已删除异常
   */
  @Test
  void deleteBlog_AlreadyDeleted() {
    // 1. Mock MP的selectById（返回null，因为MP自动过滤已删除数据）
    when(blogMapper.selectById(DELETED_BLOG_ID)).thenReturn(null);

    // 2. 执行测试方法并断言异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.deleteBlog(DELETED_BLOG_ID));

    // 3. 断言异常信息
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("动态不存在或已被删除", exception.getMessage());

    // 4. 验证删除方法未被调用
    verify(blogMapper, never()).deleteById((BlogEntity) any());
    verify(commentMapper, never()).delete(any());

    log.info("测试场景5（删除已逻辑删除的动态）执行成功");
  }

  /**
   * 测试场景6：动态删除失败（影响行数≠1）- 抛出服务器异常
   */
  @Test
  void deleteBlog_BlogDeleteFailed() {
    // 1. 构建未删除的动态
    BlogEntity existBlog = new BlogEntity();
    existBlog.setBlogId(VALID_BLOG_ID);
    existBlog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    // 2. Mock查询和删除（deleteById返回0，表示删除失败）
    when(blogMapper.selectById(VALID_BLOG_ID)).thenReturn(existBlog);
    when(blogMapper.deleteById(VALID_BLOG_ID)).thenReturn(0);

    // 3. 执行测试方法并断言异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.deleteBlog(VALID_BLOG_ID));

    // 4. 断言异常信息
    assertEquals(ErrorCode.SERVER_ERROR.getCode(), exception.getCode());
    assertEquals("动态删除失败", exception.getMessage());

    // 5. 验证评论删除未被调用
    verify(commentMapper, never()).delete(any());

    log.info("测试场景6（动态删除失败）执行成功");
  }

  /**
   * 测试场景7：删除时发生系统异常（如数据库异常）- 抛出系统异常
   */
  @Test
  void deleteBlog_SystemException() {
    // 1. 构建未删除的动态
    BlogEntity existBlog = new BlogEntity();
    existBlog.setBlogId(VALID_BLOG_ID);
    existBlog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    // 2. Mock查询成功，但deleteById抛出运行时异常（模拟数据库连接超时）
    when(blogMapper.selectById(VALID_BLOG_ID)).thenReturn(existBlog);
    when(blogMapper.deleteById(VALID_BLOG_ID)).thenThrow(new RuntimeException("数据库连接超时"));

    // 3. 执行测试方法并断言异常
    BusinessException exception = assertThrows(BusinessException.class, () -> adminService.deleteBlog(VALID_BLOG_ID));

    // 4. 断言异常信息
    assertEquals(ErrorCode.SERVER_ERROR.getCode(), exception.getCode());
    assertEquals("删除动态过程中发生错误，请稍后重试", exception.getMessage());

    // 5. 验证评论删除未被调用
    verify(commentMapper, never()).delete(any());

    log.info("测试场景7（系统异常）执行成功");
  }
}
