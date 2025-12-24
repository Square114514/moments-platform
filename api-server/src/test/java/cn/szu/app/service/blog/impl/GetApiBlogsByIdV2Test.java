package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.common.enums.MediaTypeEnum;
import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.*;
import cn.szu.app.model.dto.blog.BlogDetailResponseV2DTO;
import cn.szu.app.model.entity.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetApiBlogsByIdV2Test {

  @Mock BlogMapper blogMapper;
  @Mock CommentMapper commentMapper;
  @Mock UserMapper userMapper;
  @Mock MediaMapper mediaMapper;
  @Mock BlogMediaMapper blogMediaMapper;
  @Mock UploadProperties uploadProperties;

  @InjectMocks
  BlogServiceImpl blogService;

  private String buildPublicUrl(String path) {
    if (path == null || path.isBlank()) return null;

    String base = uploadProperties.getBaseUrl();
    String prefix = uploadProperties.getPublicPrefix();

    if (path.startsWith("/")) path = path.substring(1);

    return base + prefix + "/" + path;
  }

  @Test
  void getBlogDetailV2_shouldReturnDetailWithAuthorCommentCountAndMediaList() {
    // 测试目标
    // 博客存在且未删除
    // 作者存在
    // 评论数统计返回正常
    // 关联媒体包含图片和视频
    // 最终返回 DTO 含作者 评论数 时间格式 媒体列表 和可编辑标记

    when(uploadProperties.getBaseUrl()).thenReturn("http://localhost:8080/");
    when(uploadProperties.getPublicPrefix()).thenReturn("uploads");

    LocalDateTime publishTime = LocalDateTime.now().minusHours(1);
    LocalDateTime updateTime = LocalDateTime.now().minusMinutes(10);

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(101L);
    blog.setUserId(1L);
    blog.setContent("hello detail v2");
    blog.setPublishTime(publishTime);
    blog.setUpdateTime(updateTime);
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    blog.setIsEdited(1);
    when(blogMapper.selectById(101L)).thenReturn(blog);

    UserEntity user = new UserEntity();
    user.setUserId(1L);
    user.setNickname("nick1");
    user.setAvatar("av1");
    when(userMapper.selectById(1L)).thenReturn(user);

    when(commentMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(3L);

    BlogMediaEntity bm1 = new BlogMediaEntity();
    bm1.setBlogId(101L);
    bm1.setMediaId(501L);
    bm1.setSortOrder(1);

    BlogMediaEntity bm2 = new BlogMediaEntity();
    bm2.setBlogId(101L);
    bm2.setMediaId(502L);
    bm2.setSortOrder(2);

    when(blogMediaMapper.selectList(any())).thenReturn(List.of(bm1, bm2));

    MediaEntity img = new MediaEntity();
    img.setMediaId(501L);
    img.setMediaType(MediaTypeEnum.IMAGE);
    img.setMediaPath("images/a.png");
    img.setWidth(100);
    img.setHeight(200);

    MediaEntity video = new MediaEntity();
    video.setMediaId(502L);
    video.setMediaType(MediaTypeEnum.VIDEO);
    video.setMediaPath("videos/v.mp4");
    video.setPreviewPath("videos/cover_v.png");
    video.setDuration(12);

    when(mediaMapper.selectBatchIds(anyCollection())).thenReturn(List.of(img, video));

    BlogDetailResponseV2DTO dto = blogService.getBlogDetailV2(101L, 1L);

    assertNotNull(dto);
    assertEquals(101L, dto.getBlogId());
    assertEquals("hello detail v2", dto.getContent());

    assertNotNull(dto.getAuthor());
    assertEquals(1L, dto.getAuthor().getUserId());
    assertEquals("nick1", dto.getAuthor().getNickname());
    assertEquals("av1", dto.getAuthor().getAvatar());

    assertEquals(3, dto.getCommentCount());
    assertEquals(DateFormatUtils.formatLocalDateTime(publishTime), dto.getPublishTime());
    assertEquals(DateFormatUtils.formatLocalDateTime(updateTime), dto.getUpdateTime());
    assertTrue(dto.getIsEdited());
    assertTrue(dto.getCanEdit());

    assertNotNull(dto.getMediaList());
    assertEquals(2, dto.getMediaList().size());

    var image = dto.getMediaList().stream().filter(m -> "image".equals(m.getMediaType())).findFirst().orElseThrow();
    var vid = dto.getMediaList().stream().filter(m -> "video".equals(m.getMediaType())).findFirst().orElseThrow();

    assertEquals(buildPublicUrl("images/a.png"), image.getUrl());
    assertEquals(100, image.getWidth());
    assertEquals(200, image.getHeight());
    assertEquals(buildPublicUrl("null"), image.getPreviewUrl());

    assertEquals(buildPublicUrl("videos/v.mp4"), vid.getUrl());
    assertEquals(12, vid.getDuration());
    assertEquals(buildPublicUrl("videos/cover_v.png"), vid.getPreviewUrl());
  }

  @Test
  void getBlogDetailV2_shouldReturnNull_whenBlogNotFound() {
    // 测试目标
    // blogMapper 查不到博客时直接返回 null
    // 不应该继续查询作者 评论 媒体相关表

    when(blogMapper.selectById(999L)).thenReturn(null);

    BlogDetailResponseV2DTO dto = blogService.getBlogDetailV2(999L, 1L);

    assertNull(dto);
    verify(blogMapper).selectById(999L);
    verifyNoInteractions(userMapper, commentMapper, blogMediaMapper, mediaMapper);
  }

  @Test
  void getBlogDetailV2_shouldReturnNull_whenBlogIsDeleted() {
    // 测试目标
    // 博客存在但标记为已删除时返回 null
    // 不应该继续查询作者 评论 媒体相关表

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(888L);
    blog.setIsDeleted(DeleteFlag.DELETED.getCode());

    when(blogMapper.selectById(888L)).thenReturn(blog);

    BlogDetailResponseV2DTO dto = blogService.getBlogDetailV2(888L, 1L);

    assertNull(dto);
    verify(blogMapper).selectById(888L);
    verifyNoInteractions(userMapper, commentMapper, blogMediaMapper, mediaMapper);
  }


  @Test
  void getBlogDetailV2_shouldReturnEmptyMediaList_whenNoBlogMedia() {
    // 测试目标
    // blogMediaMapper 返回空列表时 mediaList 返回空列表
    // 不应为 null
    // 这个用例不需要 stub uploadProperties 和 mediaMapper

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(103L);
    blog.setUserId(3L);
    blog.setContent("no media");
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    when(blogMapper.selectById(103L)).thenReturn(blog);

    UserEntity user = new UserEntity();
    user.setUserId(3L);
    user.setNickname("u3");
    user.setAvatar("a3");
    when(userMapper.selectById(3L)).thenReturn(user);

    when(commentMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());

    BlogDetailResponseV2DTO dto = blogService.getBlogDetailV2(103L, 3L);

    assertNotNull(dto);
    assertNotNull(dto.getMediaList());
    assertEquals(0, dto.getMediaList().size());
  }

  @Test
  void getBlogDetailV2_shouldFilterOutNonImageVideoMedia() {
    // 测试目标
    // 关联媒体同时包含图片 视频 和其他类型
    // mediaList 只保留 image 和 video
    // 其他类型不应出现在 mediaList 中

    when(uploadProperties.getBaseUrl()).thenReturn("http://localhost:8080/");
    when(uploadProperties.getPublicPrefix()).thenReturn("uploads");

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(104L);
    blog.setUserId(4L);
    blog.setContent("filter media");
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    blog.setIsEdited(1);
    when(blogMapper.selectById(104L)).thenReturn(blog);

    UserEntity user = new UserEntity();
    user.setUserId(4L);
    user.setNickname("u4");
    user.setAvatar("a4");
    when(userMapper.selectById(4L)).thenReturn(user);

    when(commentMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

    BlogMediaEntity bmImg = new BlogMediaEntity();
    bmImg.setBlogId(104L);
    bmImg.setMediaId(601L);
    bmImg.setSortOrder(1);

    BlogMediaEntity bmVideo = new BlogMediaEntity();
    bmVideo.setBlogId(104L);
    bmVideo.setMediaId(602L);
    bmVideo.setSortOrder(2);

    BlogMediaEntity bmOther = new BlogMediaEntity();
    bmOther.setBlogId(104L);
    bmOther.setMediaId(603L);
    bmOther.setSortOrder(3);

    when(blogMediaMapper.selectList(any())).thenReturn(List.of(bmImg, bmVideo, bmOther));

    MediaEntity img = new MediaEntity();
    img.setMediaId(601L);
    img.setMediaType(MediaTypeEnum.IMAGE);
    img.setMediaPath("images/x.png");

    MediaEntity video = new MediaEntity();
    video.setMediaId(602L);
    video.setMediaType(MediaTypeEnum.VIDEO);
    video.setMediaPath("videos/y.mp4");

    MediaEntity other = new MediaEntity();
    other.setMediaId(603L);
    other.setMediaType(MediaTypeEnum.AUDIO);
    other.setMediaPath("audios/z.mp3");

    when(mediaMapper.selectBatchIds(anyCollection())).thenReturn(List.of(img, video, other));

    BlogDetailResponseV2DTO dto = blogService.getBlogDetailV2(104L, 4L);

    assertNotNull(dto);
    assertNotNull(dto.getMediaList());
    assertEquals(2, dto.getMediaList().size());
    assertTrue(dto.getMediaList().stream().anyMatch(m -> "image".equals(m.getMediaType())));
    assertTrue(dto.getMediaList().stream().anyMatch(m -> "video".equals(m.getMediaType())));
    assertFalse(dto.getMediaList().stream().anyMatch(m -> "audio".equals(m.getMediaType())));
  }

  @Test
  void getBlogDetailV2_shouldSetCanEditFalse_whenCurrUserNotAuthor() {
    // 测试目标
    // currUserId 与 blog.userId 不一致时 canEdit 为 false
    // 这个用例不需要 stub uploadProperties 和 mediaMapper

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(105L);
    blog.setUserId(5L);
    blog.setContent("permission test");
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    blog.setIsEdited(1);
    when(blogMapper.selectById(105L)).thenReturn(blog);

    UserEntity user = new UserEntity();
    user.setUserId(5L);
    user.setNickname("u5");
    user.setAvatar("a5");
    when(userMapper.selectById(5L)).thenReturn(user);

    when(commentMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());

    BlogDetailResponseV2DTO dto = blogService.getBlogDetailV2(105L, 999L);

    assertNotNull(dto);
    assertFalse(dto.getCanEdit());
  }
}
