package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.enums.MediaTypeEnum;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.BlogMediaMapper;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.MediaMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.dto.blog.BlogPostRequestV2DTO;
import cn.szu.app.model.dto.blog.BlogPostResponeseV2DTO;
import cn.szu.app.model.dto.blog.MediaObject;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.BlogMediaEntity;
import cn.szu.app.model.entity.MediaEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostBlogV2Test {

  @Mock BlogMapper blogMapper;
  @Mock CommentMapper commentMapper;
  @Mock UserMapper userMapper;
  @Mock MediaMapper mediaMapper;
  @Mock BlogMediaMapper blogMediaMapper;

  @InjectMocks BlogServiceImpl blogService;

  @Test
  /**
   * 场景：仅发布文本内容，`mediaList` 为空。
   * 期望：返回的博客类型为 "text"，状态为 PUBLISHED；未产生任何媒体关联记录。
   * 验证：`mediaMapper.selectById` 与 `blogMediaMapper.insert` 均不被调用。
   */
  void postBlogV2_emptyMediaList_shouldReturnTextAndNoRelations() {
    doAnswer(invocation -> {
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(100L);
      return 1;
    }).when(blogMapper).insert(any(BlogEntity.class));

    BlogPostRequestV2DTO req = new BlogPostRequestV2DTO();
    req.setContent("hello");
    req.setMediaList(List.of());

    BlogPostResponeseV2DTO resp = blogService.postBlogV2(1L, req);

    assertNotNull(resp);
    assertEquals(100L, resp.getBlogId());
    assertEquals(BlogStatus.PUBLISHED, resp.getStatus());
    assertEquals("text", resp.getBlogType());
    assertNotNull(resp.getPublishTime());

    verify(mediaMapper, never()).selectById(any());
    verify(blogMediaMapper, never()).insert(any(BlogMediaEntity.class));
  }

  @Test
  /**
   * 场景：媒体列表包含视频在前、图片在后。
   * 期望：整条博客类型保持为 "video"；同时写入两条 `BlogMedia` 记录，
   *       并且排序字段 `sortOrder` 按输入顺序递增（视频为 1，图片为 2）。
   * 验证：捕获 `blogMediaMapper.insert` 的入参，核对 `blogId`、`mediaId` 与 `sortOrder`。
   */
  void postBlogV2_videoThenImage_shouldStayVideoAndSortOrderCorrect() {
    doAnswer(invocation -> {
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(200L);
      return 1;
    }).when(blogMapper).insert(any(BlogEntity.class));

    long videoId = 10L;
    long imageId = 11L;

    MediaEntity video = new MediaEntity();
    video.setMediaId(videoId);
    video.setUploaderId(1L);
    video.setMediaType(MediaTypeEnum.VIDEO);
    when(mediaMapper.selectById(videoId)).thenReturn(video);

    MediaEntity image = new MediaEntity();
    image.setMediaId(imageId);
    image.setUploaderId(1L);
    image.setMediaType(MediaTypeEnum.IMAGE);
    when(mediaMapper.selectById(imageId)).thenReturn(image);

    when(blogMediaMapper.insert(any(BlogMediaEntity.class))).thenReturn(1);

    BlogPostRequestV2DTO req = new BlogPostRequestV2DTO();
    req.setContent("hello");
    req.setMediaList(List.of(mediaObj(videoId, "video"), mediaObj(imageId, "image")));

    BlogPostResponeseV2DTO resp = blogService.postBlogV2(1L, req);

    assertEquals("video", resp.getBlogType());

    ArgumentCaptor<BlogMediaEntity> captor = ArgumentCaptor.forClass(BlogMediaEntity.class);
    verify(blogMediaMapper, times(2)).insert(captor.capture());
    List<BlogMediaEntity> inserted = captor.getAllValues();
    assertEquals(2, inserted.size());

    assertEquals(200L, inserted.get(0).getBlogId());
    assertEquals(videoId, inserted.get(0).getMediaId());
    assertEquals(1, inserted.get(0).getSortOrder());

    assertEquals(200L, inserted.get(1).getBlogId());
    assertEquals(imageId, inserted.get(1).getMediaId());
    assertEquals(2, inserted.get(1).getSortOrder());
  }

  @Test
  /**
   * 场景：媒体数量超过 9 张（业务上限制最多 9）。
   * 期望：抛出 `BusinessException`，错误码为 `PARAM_INVALID`。
   * 验证：不会查库或写入媒体关联（`mediaMapper.selectById` 和 `blogMediaMapper.insert` 均不调用）。
   */
  void postBlogV2_moreThanNine_shouldThrow() {
    doAnswer(invocation -> {
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(300L);
      return 1;
    }).when(blogMapper).insert(any(BlogEntity.class));

    List<MediaObject> list = new ArrayList<>();
    for (int i = 0; i < 10; i++) {
      list.add(mediaObj(1000L + i, "image"));
    }

    BlogPostRequestV2DTO req = new BlogPostRequestV2DTO();
    req.setContent("hello");
    req.setMediaList(list);

    BusinessException ex = assertThrows(BusinessException.class, () -> blogService.postBlogV2(1L, req));
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), ex.getCode());

    verify(mediaMapper, never()).selectById(any());
    verify(blogMediaMapper, never()).insert(any(BlogMediaEntity.class));
  }

  @Test
  /**
   * 场景：提交的媒体 ID 非法（例如为 0）。
   * 期望：抛出 `BusinessException`，错误码为 `PARAM_INVALID`。
   * 验证：不会进行媒体查询或写入媒体关联记录。
   */
  void postBlogV2_invalidMediaId_shouldThrow() {
    doAnswer(invocation -> {
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(400L);
      return 1;
    }).when(blogMapper).insert(any(BlogEntity.class));

    BlogPostRequestV2DTO req = new BlogPostRequestV2DTO();
    req.setContent("hello");
    req.setMediaList(List.of(mediaObj(0L, "image")));

    BusinessException ex = assertThrows(BusinessException.class, () -> blogService.postBlogV2(1L, req));
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), ex.getCode());

    verify(mediaMapper, never()).selectById(any());
    verify(blogMediaMapper, never()).insert(any(BlogMediaEntity.class));
  }

  @Test
  /**
   * 场景：媒体记录不存在（`mediaMapper.selectById` 返回 null）。
   * 期望：抛出 `BusinessException`，错误码为 `PARAM_INVALID`。
   * 验证：不产生任何 `BlogMedia` 关联写入。
   */
  void postBlogV2_mediaNotFound_shouldThrow() {
    doAnswer(invocation -> {
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(500L);
      return 1;
    }).when(blogMapper).insert(any(BlogEntity.class));

    when(mediaMapper.selectById(99L)).thenReturn(null);

    BlogPostRequestV2DTO req = new BlogPostRequestV2DTO();
    req.setContent("hello");
    req.setMediaList(List.of(mediaObj(99L, "image")));

    BusinessException ex = assertThrows(BusinessException.class, () -> blogService.postBlogV2(1L, req));
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), ex.getCode());

    verify(blogMediaMapper, never()).insert(any(BlogMediaEntity.class));
  }

  @Test
  /**
   * 场景：媒体存在但不属于当前发布用户（上传者 ID 不匹配）。
   * 期望：抛出 `BusinessException`，错误码为 `PARAM_INVALID`。
   * 验证：不写入任何 `BlogMedia` 关联记录。
   */
  void postBlogV2_mediaNotOwned_shouldThrow() {
    doAnswer(invocation -> {
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(600L);
      return 1;
    }).when(blogMapper).insert(any(BlogEntity.class));

    MediaEntity media = new MediaEntity();
    media.setMediaId(88L);
    media.setUploaderId(2L);
    media.setMediaType(MediaTypeEnum.IMAGE);
    when(mediaMapper.selectById(88L)).thenReturn(media);

    BlogPostRequestV2DTO req = new BlogPostRequestV2DTO();
    req.setContent("hello");
    req.setMediaList(List.of(mediaObj(88L, "image")));

    BusinessException ex = assertThrows(BusinessException.class, () -> blogService.postBlogV2(1L, req));
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), ex.getCode());

    verify(blogMediaMapper, never()).insert(any(BlogMediaEntity.class));
  }

  @Test
  /**
   * 场景：在写入 `BlogMedia` 关联时发生异常（模拟数据库异常）。
   * 期望：抛出 `BusinessException`，错误码为 `SERVER_ERROR`。
   */
  void postBlogV2_blogMediaInsertThrows_shouldReturnServerError() {
    doAnswer(invocation -> {
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(700L);
      return 1;
    }).when(blogMapper).insert(any(BlogEntity.class));

    MediaEntity media = new MediaEntity();
    media.setMediaId(77L);
    media.setUploaderId(1L);
    media.setMediaType(MediaTypeEnum.IMAGE);
    when(mediaMapper.selectById(77L)).thenReturn(media);

    when(blogMediaMapper.insert(any(BlogMediaEntity.class))).thenThrow(new RuntimeException("db down"));

    BlogPostRequestV2DTO req = new BlogPostRequestV2DTO();
    req.setContent("hello");
    req.setMediaList(List.of(mediaObj(77L, "image")));

    BusinessException ex = assertThrows(BusinessException.class, () -> blogService.postBlogV2(1L, req));
    assertEquals(ErrorCode.SERVER_ERROR.getCode(), ex.getCode());
  }

  @Test
  /**
   * 场景：博客主体插入失败（`blogMapper.insert` 返回 0）。
   * 期望：抛出 `BusinessException`，错误码为 `SERVER_ERROR`。
   * 验证：后续不会查询媒体或写入媒体关联。
   */
  void postBlogV2_blogInsertFailed_shouldReturnServerError() {
    when(blogMapper.insert(any(BlogEntity.class))).thenReturn(0);

    BlogPostRequestV2DTO req = new BlogPostRequestV2DTO();
    req.setContent("hello");
    req.setMediaList(List.of());

    BusinessException ex = assertThrows(BusinessException.class, () -> blogService.postBlogV2(1L, req));
    assertEquals(ErrorCode.SERVER_ERROR.getCode(), ex.getCode());

    verify(mediaMapper, never()).selectById(any());
    verify(blogMediaMapper, never()).insert(any(BlogMediaEntity.class));
  }

  @Test
  /**
   * 场景：用户未登录（`userId` 为空）。
   * 期望：抛出 `BusinessException`，错误码为 `PARAM_INVALID`。
   */
  void postBlogV2_userNotLogin_shouldThrow() {
    BlogPostRequestV2DTO req = new BlogPostRequestV2DTO();
    req.setContent("hello");
    req.setMediaList(List.of());

    BusinessException ex = assertThrows(BusinessException.class, () -> blogService.postBlogV2(null, req));
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), ex.getCode());
  }

  private static MediaObject mediaObj(long mediaId, String type) {
    MediaObject mo = new MediaObject();
    mo.setMediaId(mediaId);
    mo.setMediaType(type);
    return mo;
  }
}

