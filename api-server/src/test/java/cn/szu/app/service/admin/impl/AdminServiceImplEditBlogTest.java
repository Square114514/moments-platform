package cn.szu.app.service.admin.impl;

import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.model.dto.admin.AdminBlogEditRequestDTO;
import cn.szu.app.model.dto.admin.AdminBlogEditResponseDTO;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.service.admin.impl.AdminServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AdminServiceImplEditBlogTest {

  @InjectMocks
  private AdminServiceImpl adminService;

  @Mock
  private BlogMapper blogMapper;

  // 测试常量
  private static final Long VALID_BLOG_ID = 1001L;
  private static final Long INVALID_BLOG_ID_NULL = null;
  private static final Long INVALID_BLOG_ID_NEGATIVE = -1L;
  private static final Long INVALID_BLOG_ID_ZERO = 0L;
  private static final Long NOT_EXIST_BLOG_ID = 9999L;

  private BlogEntity existingBlog;
  private AdminBlogEditRequestDTO validRequestDTO;

  @BeforeEach
  void setUp() {
    // 初始化存在的博客实体
    existingBlog = new BlogEntity();
    existingBlog.setBlogId(VALID_BLOG_ID);
    existingBlog.setContent("原始内容");
    existingBlog.setStatus(BlogStatus.PUBLISHED);
    existingBlog.setIsEdited(0);
    existingBlog.setUpdateTime(LocalDateTime.now().minusHours(1));

    // 初始化有效的编辑请求DTO
    validRequestDTO = new AdminBlogEditRequestDTO();
    validRequestDTO.setContent("修改后的内容");
    validRequestDTO.setStatus(BlogStatus.PUBLISHED.getCode());
  }

  /**
   * 测试场景1：正常编辑动态 - 成功流程
   */
  @Test
  void editBlog_Success() {
    // 1. Mock依赖行为
    when(blogMapper.selectOne(any(QueryWrapper.class))).thenReturn(existingBlog);
    when(blogMapper.update(isNull(), any(UpdateWrapper.class))).thenReturn(1);

    // 2. 执行测试方法
    AdminBlogEditResponseDTO result = adminService.editBlog(VALID_BLOG_ID, validRequestDTO);

    // 3. 断言结果
    assertNotNull(result);
    assertEquals(VALID_BLOG_ID, result.getBlogId());
    assertNotNull(result.getUpdatedTime());

    // 4. 验证交互
    verify(blogMapper, times(1)).selectOne(any(QueryWrapper.class));
    verify(blogMapper, times(1)).update(isNull(), any(UpdateWrapper.class));
  }

  /**
   * 测试场景2：blogId为null - 抛出参数无效异常
   */
  @Test
  void editBlog_InvalidBlogIdNull() {
    // 执行测试并断言异常
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.editBlog(INVALID_BLOG_ID_NULL, validRequestDTO));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("blogId 不合法", exception.getMessage());
    verify(blogMapper, never()).selectOne(any());
    verify(blogMapper, never()).update(any(), any());
  }

  /**
   * 测试场景3：blogId为负数 - 抛出参数无效异常
   */
  @Test
  void editBlog_InvalidBlogIdNegative() {
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.editBlog(INVALID_BLOG_ID_NEGATIVE, validRequestDTO));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("blogId 不合法", exception.getMessage());
    verify(blogMapper, never()).selectOne(any());
    verify(blogMapper, never()).update(any(), any());
  }

  /**
   * 测试场景4：blogId为0 - 抛出参数无效异常
   */
  @Test
  void editBlog_InvalidBlogIdZero() {
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.editBlog(INVALID_BLOG_ID_ZERO, validRequestDTO));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("blogId 不合法", exception.getMessage());
    verify(blogMapper, never()).selectOne(any());
    verify(blogMapper, never()).update(any(), any());
  }

  /**
   * 测试场景5：请求DTO为null - 抛出参数无效异常
   */
  @Test
  void editBlog_DtoNull() {
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.editBlog(VALID_BLOG_ID, null));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("content 不能为空", exception.getMessage());
    verify(blogMapper, never()).selectOne(any());
    verify(blogMapper, never()).update(any(), any());
  }

  /**
   * 测试场景6：content为空 - 抛出参数无效异常
   */
  @Test
  void editBlog_ContentEmpty() {
    AdminBlogEditRequestDTO invalidDto = new AdminBlogEditRequestDTO();
    invalidDto.setContent("");
    invalidDto.setStatus(1);

    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.editBlog(VALID_BLOG_ID, invalidDto));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("content 不能为空", exception.getMessage());
    verify(blogMapper, never()).selectOne(any());
    verify(blogMapper, never()).update(any(), any());
  }

  /**
   * 测试场景7：content为空白字符 - 抛出参数无效异常
   */
  @Test
  void editBlog_ContentBlank() {
    AdminBlogEditRequestDTO invalidDto = new AdminBlogEditRequestDTO();
    invalidDto.setContent("   ");
    invalidDto.setStatus(1);

    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.editBlog(VALID_BLOG_ID, invalidDto));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("content 不能为空", exception.getMessage());
    verify(blogMapper, never()).selectOne(any());
    verify(blogMapper, never()).update(any(), any());
  }

  /**
   * 测试场景8：status不合法（小于0）- 抛出参数无效异常
   */
  @Test
  void editBlog_InvalidStatusNegative() {
    AdminBlogEditRequestDTO invalidDto = new AdminBlogEditRequestDTO();
    invalidDto.setContent("测试内容");
    invalidDto.setStatus(-1);

    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.editBlog(VALID_BLOG_ID, invalidDto));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("status 不合法", exception.getMessage());
    verify(blogMapper, never()).selectOne(any());
    verify(blogMapper, never()).update(any(), any());
  }

  /**
   * 测试场景9：status不合法（大于3）- 抛出参数无效异常
   */
  @Test
  void editBlog_InvalidStatusExceed() {
    AdminBlogEditRequestDTO invalidDto = new AdminBlogEditRequestDTO();
    invalidDto.setContent("测试内容");
    invalidDto.setStatus(4);

    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.editBlog(VALID_BLOG_ID, invalidDto));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("status 不合法", exception.getMessage());
    verify(blogMapper, never()).selectOne(any());
    verify(blogMapper, never()).update(any(), any());
  }

  /**
   * 测试场景10：动态不存在 - 抛出参数无效异常
   */
  @Test
  void editBlog_BlogNotExist() {
    when(blogMapper.selectOne(any(QueryWrapper.class))).thenReturn(null);

    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.editBlog(NOT_EXIST_BLOG_ID, validRequestDTO));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("动态不存在", exception.getMessage());
    verify(blogMapper, times(1)).selectOne(any());
    verify(blogMapper, never()).update(any(), any());
  }

  /**
   * 测试场景11：数据库更新失败（影响行数0）- 抛出服务器异常
   */
  @Test
  void editBlog_UpdateFailed() {
    when(blogMapper.selectOne(any(QueryWrapper.class))).thenReturn(existingBlog);
    when(blogMapper.update(isNull(), any(UpdateWrapper.class))).thenReturn(0);

    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.editBlog(VALID_BLOG_ID, validRequestDTO));

    assertEquals(ErrorCode.SERVER_ERROR.getCode(), exception.getCode());
    verify(blogMapper, times(1)).selectOne(any());
    verify(blogMapper, times(1)).update(isNull(), any());
  }
}
