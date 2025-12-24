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

  /** 按当前服务实现的拼接习惯构造期望 URL：baseUrl 需要以 / 结尾 */
  private String buildPublicUrl(String path) {
    if (path == null || path.isBlank()) return null;

    String base = uploadProperties.getBaseUrl();      // e.g. http://localhost:8080/
    String prefix = uploadProperties.getPublicPrefix(); // e.g. uploads

    // 让 path 不以 / 开头，避免出现 //（不影响你现在的问题，但更稳）
    if (path.startsWith("/")) path = path.substring(1);

    // 按你当前服务的拼接方式：base + prefix + "/" + path
    return base + prefix + "/" + path;
  }

  @Test
  void getBlogDetailV2_shouldReturnDetailWithAuthorCommentCountAndMediaList() {
    // ⭐关键：baseUrl 带尾部 /，否则会拼成 http://localhost:8080uploads/...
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
    // img.setPreviewPath(null); // 默认就是 null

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

    // 不依赖顺序，按 mediaType 找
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
    when(blogMapper.selectById(999L)).thenReturn(null);

    BlogDetailResponseV2DTO dto = blogService.getBlogDetailV2(999L, 1L);

    assertNull(dto);
    verify(blogMapper).selectById(999L);
    verifyNoInteractions(userMapper, commentMapper, blogMediaMapper, mediaMapper);
  }
}
