package cn.szu.app.service.blog.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.BlogMediaMapper;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.MediaMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.dto.blog.BlogUpdateRequestDTO;
import cn.szu.app.model.dto.blog.BlogUpdateResponeseDTO;
import cn.szu.app.model.entity.BlogEntity;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 博客更新接口单元测试：标注每个用例的输入与预期输出/异常。
 */
@ExtendWith(MockitoExtension.class)
class UpdateBlogV2ServiceTest {

  @Mock BlogMapper blogMapper;
  @Mock CommentMapper commentMapper;
  @Mock UserMapper userMapper;
  @Mock MediaMapper mediaMapper;
  @Mock BlogMediaMapper blogMediaMapper;

  @InjectMocks BlogServiceImpl blogService;

  /**
   * 输入：请求更新不存在的博客；预期：抛 PARAM_INVALID，未更新。
   */
  @Test
  void updatePost_blogNotFound_shouldThrowParamInvalid() {
    when(blogMapper.selectOne(any())).thenReturn(null);

    BlogUpdateRequestDTO req = new BlogUpdateRequestDTO();
    req.setContent("new");

    BusinessException ex =
      assertThrows(BusinessException.class, () -> blogService.updatePost(1L, 1001L, req));
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), ex.getCode());
    verify(blogMapper, never()).updateById(any(BlogEntity.class));
  }

  /**
   * 输入：请求人不是作者；预期：抛 UNAUTHORIZED，未更新。
   */
  @Test
  void updatePost_notOwner_shouldThrowUnauthorized() {
    BlogEntity existing = new BlogEntity();
    existing.setBlogId(1001L);
    existing.setUserId(2L);
    when(blogMapper.selectOne(any())).thenReturn(existing);

    BlogUpdateRequestDTO req = new BlogUpdateRequestDTO();
    req.setContent("new");

    BusinessException ex =
      assertThrows(BusinessException.class, () -> blogService.updatePost(1L, 1001L, req));
    assertEquals(ErrorCode.UNAUTHORIZED.getCode(), ex.getCode());
    verify(blogMapper, never()).updateById(any(BlogEntity.class));
  }

  /**
   * 输入：作者更新但 mapper 返回 0（更新失败）；预期：抛 SERVER_ERROR。
   */
  @Test
  void updatePost_updateFailed_shouldThrowServerError() {
    BlogEntity existing = new BlogEntity();
    existing.setBlogId(1001L);
    existing.setUserId(1L);
    existing.setCreateTime(LocalDateTime.now());
    when(blogMapper.selectOne(any())).thenReturn(existing);
    when(blogMapper.update(any(), any())).thenReturn(0);

    BlogUpdateRequestDTO req = new BlogUpdateRequestDTO();
    req.setContent("new");

    BusinessException ex =
      assertThrows(BusinessException.class, () -> blogService.updatePost(1L, 1001L, req));
    assertEquals(ErrorCode.SERVER_ERROR.getCode(), ex.getCode());
  }

  /**
   * 输入：距离创建超过 24h；预期：抛 BLOG_EDIT_EXPIRED，未更新。
   */
  @Test
  void updatePost_expired_shouldThrowBlogEditExpired() {
    BlogEntity existing = new BlogEntity();
    existing.setBlogId(1001L);
    existing.setUserId(1L);
    existing.setCreateTime(LocalDateTime.now().minusHours(25));
    when(blogMapper.selectOne(any())).thenReturn(existing);

    BlogUpdateRequestDTO req = new BlogUpdateRequestDTO();
    req.setContent("new");

    BusinessException ex =
      assertThrows(BusinessException.class, () -> blogService.updatePost(1L, 1001L, req));
    assertEquals(ErrorCode.BLOG_EDIT_EXPIRED.getCode(), ex.getCode());
    verify(blogMapper, never()).update(any(), any());
  }

  /**
   * 输入：作者在有效期内更新内容；预期：内容更新成功，返回 DTO 含新内容且 isEdited 为 true。
   */
  @Test
  void updatePost_success_shouldUpdateContent_andReturnEditedTrue() {
    LocalDateTime t0 = LocalDateTime.now().minusHours(1);

    BlogEntity existing = new BlogEntity();
    existing.setBlogId(1001L);
    existing.setUserId(1L);
    existing.setContent("old");
    existing.setCreateTime(t0);
    existing.setUpdateTime(t0);
    when(blogMapper.selectOne(any())).thenReturn(existing);
    when(blogMapper.update(any(), any())).thenReturn(1);

    BlogUpdateRequestDTO req = new BlogUpdateRequestDTO();
    req.setContent("new");

    BlogUpdateResponeseDTO resp = blogService.updatePost(1L, 1001L, req);
    assertNotNull(resp);
    assertEquals(1001L, resp.getBlogId());
    assertEquals("new", resp.getContent());
    assertNotNull(resp.getUpdatedTime());
    assertIsEditedBooleanTrue(resp);
  }

  private static void assertIsEditedBooleanTrue(BlogUpdateResponeseDTO resp) {
    try {
      Field f = BlogUpdateResponeseDTO.class.getDeclaredField("isEdited");
      f.setAccessible(true);
      Object v = f.get(resp);
      Class<?> type = f.getType();

      if (type == boolean.class || type == Boolean.class) {
        assertEquals(true, v);
        return;
      }

      fail("BlogUpdateResponeseDTO.isEdited should be boolean/Boolean, but was: " + type.getName());
    } catch (ReflectiveOperationException e) {
      throw new RuntimeException(e);
    }
  }
}
