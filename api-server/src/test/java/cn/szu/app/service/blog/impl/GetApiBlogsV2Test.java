package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.MediaTypeEnum;
import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.*;
import cn.szu.app.model.dto.blog.BlogBoardResponseV2DTO;
import cn.szu.app.model.entity.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetApiBlogsV2Test {

  @Mock BlogMapper blogMapper;
  @Mock CommentMapper commentMapper;
  @Mock UserMapper userMapper;
  @Mock MediaMapper mediaMapper;
  @Mock BlogMediaMapper blogMediaMapper;
  @Mock UploadProperties uploadProperties;

  @InjectMocks
  BlogServiceImpl blogService;

  @Test
  void getBlogBoardV2_shouldReturnPageWithItems() {
    // 固定 URL 生成前缀（和 V1 一样）
    when(uploadProperties.getBaseUrl()).thenReturn("http://localhost:8080/");
    when(uploadProperties.getPublicPrefix()).thenReturn("uploads");

    LocalDateTime t = LocalDateTime.of(2025, 12, 2, 11, 0);

    // 1) blog page
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(101L);
    blog.setUserId(1L);
    blog.setContent("hello");
    blog.setPublishTime(t);
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(0);

    Page<BlogEntity> page = new Page<>(1, 10);
    page.setRecords(List.of(blog));
    page.setTotal(1);
    page.setCurrent(1);
    page.setSize(10);

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(page);

    // 2) blog_media -> media（V2：mediaList）
    BlogMediaEntity bm = new BlogMediaEntity();
    bm.setBlogId(101L);
    bm.setMediaId(501L);
    bm.setSortOrder(1);
    when(blogMediaMapper.selectList(any())).thenReturn(List.of(bm));

    MediaEntity media = new MediaEntity();
    media.setMediaId(501L);
    media.setMediaPath("img-url");
    media.setPreviewPath("img-preview-url");
    media.setMediaType(MediaTypeEnum.IMAGE);
    media.setWidth(100);
    media.setHeight(200);
    // duration 对 IMAGE 一般为空
    when(mediaMapper.selectBatchIds(anyCollection())).thenReturn(List.of(media));

    // 3) author
    UserEntity user = new UserEntity();
    user.setUserId(1L);
    user.setNickname("nick1");
    user.setAvatar("av1");
    when(userMapper.selectBatchIds(anyCollection())).thenReturn(List.of(user));

    // 4) comment count group by
    when(commentMapper.selectMaps(any())).thenReturn(List.of(Map.of("blogId", 101L, "cnt", 3)));

    // 5) call
    BlogBoardResponseV2DTO dto = blogService.getBlogBoardV2(1, 10, "time");

    // 6) assert page
    assertEquals(1L, dto.getTotal());
    assertEquals(1, dto.getBlogList().size());

    BlogBoardResponseV2DTO.BlogItem item = dto.getBlogList().get(0);
    assertEquals(101L, item.getBlogId());
    assertEquals("hello", item.getContent());
    assertEquals(DateFormatUtils.formatLocalDateTime(t), item.getPublishTime());
    assertEquals(3, item.getCommentCount());

    // 7) assert author
    assertNotNull(item.getAuthor());
    assertEquals("nick1", item.getAuthor().getNickname());

    // 8) assert mediaList（V2 核心）
    assertNotNull(item.getMediaList());
    assertEquals(1, item.getMediaList().size());

    BlogBoardResponseV2DTO.MediaItem m0 = item.getMediaList().get(0);
    assertEquals("image", m0.getMediaType()); // 只允许 image/video
    assertEquals("http://localhost:8080/uploads/img-url", m0.getUrl());
    assertEquals("http://localhost:8080/uploads/img-preview-url", m0.getPreviewUrl());
    assertEquals(100, m0.getWidth());
    assertEquals(200, m0.getHeight());
    assertNull(m0.getDuration());
  }

  @Test
  void getBlogBoardV2_shouldFilterNonImageVideoMedia() {
    when(uploadProperties.getBaseUrl()).thenReturn("http://localhost:8080/");
    when(uploadProperties.getPublicPrefix()).thenReturn("uploads");

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(201L);
    blog.setUserId(2L);
    blog.setContent("post");
    blog.setPublishTime(LocalDateTime.of(2025, 12, 2, 12, 0));
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(0);

    Page<BlogEntity> page = new Page<>(1, 10);
    page.setRecords(List.of(blog));
    page.setTotal(1);
    page.setCurrent(1);
    page.setSize(10);

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(page);

    BlogMediaEntity bm1 = new BlogMediaEntity();
    bm1.setBlogId(201L);
    bm1.setMediaId(601L);
    bm1.setSortOrder(1);

    BlogMediaEntity bm2 = new BlogMediaEntity();
    bm2.setBlogId(201L);
    bm2.setMediaId(602L);
    bm2.setSortOrder(2);

    when(blogMediaMapper.selectList(any())).thenReturn(List.of(bm1, bm2));

    // 一个 AUDIO（应被过滤） + 一个 VIDEO（保留）
    MediaEntity audio = new MediaEntity();
    audio.setMediaId(601L);
    audio.setMediaType(MediaTypeEnum.AUDIO);
    audio.setMediaPath("a.mp3");

    MediaEntity video = new MediaEntity();
    video.setMediaId(602L);
    video.setMediaType(MediaTypeEnum.VIDEO);
    video.setMediaPath("v.mp4");
    video.setPreviewPath("v.jpg");
    video.setDuration(12);

    when(mediaMapper.selectBatchIds(anyCollection())).thenReturn(List.of(audio, video));

    UserEntity user = new UserEntity();
    user.setUserId(2L);
    user.setNickname("nick2");
    user.setAvatar("av2");
    when(userMapper.selectBatchIds(anyCollection())).thenReturn(List.of(user));

    when(commentMapper.selectMaps(any())).thenReturn(Collections.emptyList());

    BlogBoardResponseV2DTO dto = blogService.getBlogBoardV2(1, 10, "time");

    assertEquals(1, dto.getBlogList().size());
    BlogBoardResponseV2DTO.BlogItem item = dto.getBlogList().get(0);

    // AUDIO 被过滤，只剩 VIDEO
    assertNotNull(item.getMediaList());
    assertEquals(1, item.getMediaList().size());
    assertEquals("video", item.getMediaList().get(0).getMediaType());
    assertEquals("http://localhost:8080/uploads/v.mp4", item.getMediaList().get(0).getUrl());
    assertEquals("http://localhost:8080/uploads/v.jpg", item.getMediaList().get(0).getPreviewUrl());
    assertEquals(12, item.getMediaList().get(0).getDuration());
  }
}
